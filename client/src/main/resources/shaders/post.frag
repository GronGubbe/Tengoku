#version 330 core

in vec2 vTexCoord;

uniform sampler2D uSceneColor;

out vec4 oColor;

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

vec3 linearToSRGB(vec3 color) {
    vec3 low = color * 12.92;
    vec3 high = 1.055 * pow(color, vec3(1.0 / 2.4)) - 0.055;

    return mix(high, low, lessThanEqual(color, vec3(0.0031308)));
}

float ditherOffset(vec2 pixel) {
    float noiseA = fract(52.9829189 * fract(dot(pixel, vec2(0.06711056, 0.00583715))));
    float noiseB = hash12(pixel);

    return (noiseA + noiseB - 1.0) / 255.0;
}

void main() {
    vec3 sceneColor = texture(uSceneColor, vTexCoord).rgb;
    vec3 encodedColor = clamp(linearToSRGB(max(sceneColor, vec3(0.0))) + vec3(ditherOffset(gl_FragCoord.xy)), 0.0, 1.0);

    oColor = vec4(encodedColor, 1.0);
}