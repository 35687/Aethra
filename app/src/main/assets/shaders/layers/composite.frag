#version 300 es
precision highp float;

in vec2 vUv;
out vec4 fragColor;

// Draws the finished frame of any effect as two layers that move against each other: the subject in front, and
// everything else behind it. Where the front layer moves away from the subject, the back layer shows the colours of
// the surroundings (uFill), not a copy of the subject.
uniform sampler2D uFrame;   // the effect's finished frame, clock included
uniform sampler2D uFill;    // what is behind the subject: rgb / a is the average background colour, a is how sure
uniform sampler2D uMask;    // subject mask, in photo coordinates
uniform vec2 uOffset;       // tilt, -1..1 (x right, y down)
uniform float uMax;         // largest shift, as a fraction of the screen
uniform float uShade;       // how much the back layer darkens, 0..1
uniform float uMaskReady;
uniform float uWindowX;
uniform float uOffsetX;

float subject(vec2 uv) {
    vec2 photo = vec2(uOffsetX * (1.0 - uWindowX) + uv.x * uWindowX, 1.0 - uv.y);
    return texture(uMask, clamp(photo, 0.0, 1.0)).r;
}

// depth > 0 moves with the tilt (near), depth < 0 against it (far). Every layer is magnified a little so the shift
// never runs off the frame.
vec2 layerUv(vec2 uv, float depth) {
    float zoom = 1.0 + 2.0 * uMax;
    vec2 shift = vec2(uOffset.x, -uOffset.y) * uMax * depth;
    return vec2(0.5) + (uv - vec2(0.5)) / zoom + shift;
}

void main() {
    if (uMaskReady < 0.5) {
        // No mask yet: the whole picture moves as one layer.
        fragColor = vec4(texture(uFrame, clamp(layerUv(vUv, 0.35), 0.0, 1.0)).rgb, 1.0);
        return;
    }
    vec2 farUv = clamp(layerUv(vUv, -0.7), 0.0, 1.0);
    vec2 nearUv = clamp(layerUv(vUv, 0.7), 0.0, 1.0);

    // Back layer: the frame itself, except where it would show the subject, which is replaced by the surroundings.
    // The subject is widened a hair so no fringe of it survives; the replacement is the local background colour,
    // so the widened ring is not visible.
    float reach = 0.006;
    float behind = subject(farUv);
    behind = max(behind, subject(clamp(farUv + vec2(reach, 0.0), 0.0, 1.0)));
    behind = max(behind, subject(clamp(farUv - vec2(reach, 0.0), 0.0, 1.0)));
    behind = max(behind, subject(clamp(farUv + vec2(0.0, reach), 0.0, 1.0)));
    behind = max(behind, subject(clamp(farUv - vec2(0.0, reach), 0.0, 1.0)));
    behind = smoothstep(0.05, 0.5, behind);
    vec4 fill = texture(uFill, farUv);
    float fillTrust = smoothstep(0.02, 0.12, fill.a);
    vec3 background = texture(uFrame, farUv).rgb;
    vec3 filled = mix(background, fill.rgb / max(fill.a, 1e-3), fillTrust);
    vec3 backLayer = mix(background, filled, behind);
    backLayer *= 1.0 - uShade * 0.35;

    // Front layer: the frame, cut out by the mask with a slightly firm edge.
    vec3 frontLayer = texture(uFrame, nearUv).rgb;
    float cut = smoothstep(0.35, 0.8, subject(nearUv));

    fragColor = vec4(mix(backLayer, frontLayer, cut), 1.0);
}
