#version 330 core

in vec2 vTexCoord;

uniform sampler2D uSceneColor;

out vec4 oColor;

vec3 linearToSRGB(vec3 color) {
    vec3 low = color * 12.92;
    vec3 high = 1.055 * pow(color, vec3(1.0 / 2.4)) - 0.055;

    return mix(high, low, lessThanEqual(color, vec3(0.0031308)));
}

void main() {
    vec3 sceneColor = texture(uSceneColor, vTexCoord).rgb;
    vec3 encodedColor = clamp(linearToSRGB(max(sceneColor, vec3(0.0))), 0.0, 1.0);

    oColor = vec4(encodedColor, 1.0);
}