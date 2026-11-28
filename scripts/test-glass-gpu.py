#!/usr/bin/env python3
"""Compile production clock shaders and exercise refraction on Android's real GPU.

Uses a private offscreen EGL surface. No screenshot or access to other apps.
"""
import ctypes as C
from pathlib import Path
import argparse

ROOT = Path(__file__).resolve().parents[1]
SIZE = 128
I, U, F, P = C.c_int, C.c_uint, C.c_float, C.c_void_p

def api(lib, name, result, *args):
    fn = getattr(lib, name)
    fn.restype, fn.argtypes = result, list(args)
    return fn

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--shader-root', type=Path,
                        default=ROOT/'app/src/main/assets/shaders')
    options = parser.parse_args()
    egl = C.CDLL('/system/lib64/libEGL.so')
    gl = C.CDLL('/system/lib64/libGLESv3.so')
    get_display = api(egl, 'eglGetDisplay', P, P)
    initialize = api(egl, 'eglInitialize', U, P, P, P)
    choose = api(egl, 'eglChooseConfig', U, P, P, P, I, P)
    create_surface = api(egl, 'eglCreatePbufferSurface', P, P, P, P)
    create_context = api(egl, 'eglCreateContext', P, P, P, P, P)
    make_current = api(egl, 'eglMakeCurrent', U, P, P, P, P)
    d = get_display(None)
    assert initialize(d, None, None), 'Cannot initialize private EGL display'
    # Pbuffer, ES3, 8-bit RGBA. No native window is used.
    attrs = (I * 15)(0x3033, 1, 0x3040, 0x40, 0x3024, 8, 0x3023, 8,
                         0x3022, 8, 0x3021, 8, 0x3038, 0, 0)
    config, count = P(), I()
    assert choose(d, attrs, C.byref(config), 1, C.byref(count)) and count.value
    surface = create_surface(d, config, (I * 5)(0x3057, SIZE, 0x3056, SIZE, 0x3038))
    context = create_context(d, config, None, (I * 3)(0x3098, 3, 0x3038))
    assert surface and context and make_current(d, surface, surface, context)
    try:
        get_string = api(gl, 'glGetString', C.c_char_p, U)
        print('GPU:', get_string(0x1F01).decode(), get_string(0x1F02).decode())
        new_shader = api(gl, 'glCreateShader', U, U)
        shader_source = api(gl, 'glShaderSource', None, U, I, P, P)
        compile_shader = api(gl, 'glCompileShader', None, U)
        shader_status = api(gl, 'glGetShaderiv', None, U, U, P)
        shader_log = api(gl, 'glGetShaderInfoLog', None, U, I, P, P)
        def compile_text(kind, text):
            handle = new_shader(kind)
            source = C.c_char_p(text.encode())
            shader_source(handle, 1, C.byref(source), None)
            compile_shader(handle)
            success = I()
            shader_status(handle, 0x8B81, C.byref(success))
            if not success.value:
                log = C.create_string_buffer(16384)
                shader_log(handle, len(log), None, log)
                raise AssertionError(log.value.decode())
            return handle
        vertex = compile_text(0x8B31, '''#version 300 es
        precision highp float;
        out vec2 vTexCoord; out vec2 vEffectCoord;
        void main() {
            vec2 p = vec2(float((gl_VertexID << 1) & 2), float(gl_VertexID & 2));
            vTexCoord = p; vEffectCoord = p;
            gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);
        }''')
        new_program = api(gl, 'glCreateProgram', U)
        attach = api(gl, 'glAttachShader', None, U, U)
        link = api(gl, 'glLinkProgram', None, U)
        program_status = api(gl, 'glGetProgramiv', None, U, U, P)
        program_log = api(gl, 'glGetProgramInfoLog', None, U, I, P, P)
        use = api(gl, 'glUseProgram', None, U)
        location = api(gl, 'glGetUniformLocation', I, U, C.c_char_p)
        one_f = api(gl, 'glUniform1f', None, I, F)
        one_i = api(gl, 'glUniform1i', None, I, I)
        four_f = api(gl, 'glUniform4f', None, I, F, F, F, F)
        programs = {}
        for file in options.shader_root.rglob('*.frag'):
            text = file.read_text()
            if 'uniform float uClockGlass;' not in text:
                continue
            fragment = compile_text(0x8B30, text)
            program = new_program()
            attach(program, vertex); attach(program, fragment); link(program)
            success = I()
            program_status(program, 0x8B82, C.byref(success))
            if not success.value:
                log = C.create_string_buffer(16384)
                program_log(program, len(log), None, log)
                raise AssertionError(str(file) + ': ' + log.value.decode())
            programs[file.parent.name + '/' + file.name] = program
        print('Production clock shaders compiled and linked:', len(programs))
        program = programs['zoom/zoom.frag']
        use(program)
        def uniform(name, value): one_f(location(program, name.encode()), value)
        gen_tex = api(gl, 'glGenTextures', None, I, P)
        active_tex = api(gl, 'glActiveTexture', None, U)
        bind_tex = api(gl, 'glBindTexture', None, U, U)
        param_tex = api(gl, 'glTexParameteri', None, U, U, I)
        image_tex = api(gl, 'glTexImage2D', None, U, I, I, I, I, I, U, U, P)
        def texture(unit, pixels, sampler):
            handle = U(); gen_tex(1, C.byref(handle))
            active_tex(0x84C0 + unit); bind_tex(0x0DE1, handle)
            for key, val in [(0x2801, 0x2601), (0x2800, 0x2601), (0x2802, 0x812F), (0x2803, 0x812F)]:
                param_tex(0x0DE1, key, val)
            data = (C.c_ubyte * len(pixels)).from_buffer_copy(pixels)
            image_tex(0x0DE1, 0, 0x1908, SIZE, SIZE, 0, 0x1908, 0x1401, data)
            one_i(location(program, sampler.encode()), unit)
        photo, face = bytearray(), bytearray()
        for y in range(SIZE):
            for x in range(SIZE):
                photo.extend((round(x*255/(SIZE-1)), round(y*255/(SIZE-1)), 40+160*((x//8+y//8)%2), 255))
                u, v = (x+.5)/SIZE, (y+.5)/SIZE
                field = max(0, min(1, .5 + min(u-.25, .75-u, v-.2, .8-v)/.35))
                alpha = round(field*255)
                face.extend((alpha, alpha, alpha, alpha))
        texture(0, photo, 'uTextureSharp')
        texture(1, face, 'uClockTexture')
        texture(2, bytes(SIZE*SIZE*4), 'uSubjectMask')
        viewport = api(gl, 'glViewport', None, I, I, I, I)
        viewport(0, 0, SIZE, SIZE)
        uniform('uAspectRatio', 1); uniform('uClockEnabled', 1)
        uniform('uClockOpacity', 1); uniform('uClockDepth', 0)
        four_f(location(program, b'uClockRect'), .25, .25, .5, .5)
        draw = api(gl, 'glDrawArrays', None, U, I, I)
        read = api(gl, 'glReadPixels', None, I, I, I, I, U, U, P)
        error = api(gl, 'glGetError', U)
        def render(strength):
            uniform('uClockRefraction', strength)
            draw(0x0004, 0, 3)
            pixels = (C.c_ubyte * (SIZE*SIZE*4))()
            read(0, 0, SIZE, SIZE, 0x1908, 0x1401, pixels)
            assert error() == 0, 'OpenGL error while drawing clock'
            return bytes(pixels)
        for mode in (1., 3.):
            uniform('uClockGlass', mode)
            zero, normal = render(0), render(1)
            changed = 0
            for y in range(SIZE):
                for x in range(SIZE):
                    i = (y*SIZE+x)*4
                    differs = zero[i:i+4] != normal[i:i+4]
                    if not (32 <= x < 96 and 32 <= y < 96):
                        assert not differs, 'Refraction leaked outside clock rectangle'
                    changed += differs
            assert changed > 100, f'Refraction intensity has no visible effect for mode {mode}'
            assert render(0) == zero, 'Changing intensity left stale rendering state'
            print(f'Glass mode {mode:g}: {changed} changed pixels inside clock; outside unchanged; zero restored')
        print('GPU tests passed')
    finally:
        make_current(d, None, None, None)
        api(egl, 'eglDestroyContext', U, P, P)(d, context)
        api(egl, 'eglDestroySurface', U, P, P)(d, surface)
        api(egl, 'eglTerminate', U, P)(d)

if __name__ == '__main__': main()
