#version 330 core

in vec2 vTexCoord;

uniform sampler2D uSource;
uniform sampler2D uBloom;

uniform int uLevels;

uniform float uBloomStrength;

out vec4 oColor;

void main() {
    vec3 sceneColor = texture(uSource, vTexCoord).rgb;
    vec3 bloomColor = texture(uBloom, vTexCoord).rgb;

    bloomColor = bloomColor / uLevels;

    vec3 result = mix(sceneColor, bloomColor, uBloomStrength);

    oColor = vec4(result, 1.0);
}