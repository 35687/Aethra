#version 300 es
precision highp float;

in vec2 vUv;
out vec4 fragColor;

// Builds the picture of what is BEHIND the subject: a blur that only counts pixels that are not subject. Two passes
// (horizontal, then vertical) at low resolution. Both passes write colour*weight and weight, divided by the same
// constant, so the composite shader recovers the weighted average as rgb / a.
uniform sampler2D uSrc;     // pass 0: the finished frame (rgb); pass 1: the output of pass 0 (rgb = sum, a = weight)
uniform sampler2D uMask;    // subject mask, in photo coordinates
uniform vec2 uStep;         // distance between taps, in screen uv: (dx, 0) then (0, dy)
uniform float uPass;        // 0.0 or 1.0
uniform float uWindowX;     // visible fraction of the photo's width
uniform float uOffsetX;     // launcher page offset
uniform float uMaskReady;

float subject(vec2 uv) {
    if (uMaskReady < 0.5) return 0.0;
    vec2 photo = vec2(uOffsetX * (1.0 - uWindowX) + uv.x * uWindowX, 1.0 - uv.y);
    return texture(uMask, clamp(photo, 0.0, 1.0)).r;
}

void main() {
    vec4 sum = vec4(0.0);
    float total = 0.0;
    for (int i = -7; i <= 7; i++) {
        float weight = exp(-float(i * i) / 18.0);
        vec2 uv = clamp(vUv + uStep * float(i), 0.0, 1.0);
        if (uPass < 0.5) {
            float keep = 1.0 - smoothstep(0.1, 0.6, subject(uv));
            sum += vec4(texture(uSrc, uv).rgb * keep, keep) * weight;
        } else {
            sum += texture(uSrc, uv) * weight;
        }
        total += weight;
    }
    fragColor = sum / total;
}
