#version 330 core

in vec2 vTexCoord;

uniform sampler2D uSourceColor;

out vec4 oColor;

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

float ditherOffset(vec2 pixel) {
    float noiseA = fract(52.9829189 * fract(dot(pixel, vec2(0.06711056, 0.00583715))));
    float noiseB = hash12(pixel);

    return (noiseA + noiseB - 1.0) / 255.0;
}

vec4 dither(vec3 color) {
    return vec4(clamp(color + vec3(ditherOffset(gl_FragCoord.xy)), 0.0, 1.0), 1.0);
}

void main() {
    oColor = dither(texture(uSourceColor, vTexCoord).rgb);
}