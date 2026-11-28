#!/usr/bin/env python3
"""Validate the actual packaged OpenGL ES shaders with glslang."""
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[1]
SHADERS = ROOT / 'app/src/main/assets/shaders'
files = sorted(p for p in SHADERS.rglob('*') if p.suffix in ('.vert', '.frag') and 'vulkan' not in p.parts)
if not files:
    raise SystemExit('No GLES shader sources found')
for path in files:
    result = subprocess.run(['glslangValidator', str(path)], capture_output=True, text=True)
    if result.returncode:
        raise SystemExit(str(path) + '\n' + result.stdout + result.stderr)
print('GLSL syntax validated:', len(files))
