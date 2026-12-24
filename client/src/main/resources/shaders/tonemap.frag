#version 330 core

in vec2 vTexCoord;

uniform sampler2D uSource;

out vec4 oColor;

void main() {
    float exposure = 0.6;

    vec3 color = texture(uSource, vTexCoord).rgb * exposure;
    vec3 mapped = color * (2.51 * color + 0.03) / (color * (2.43 * color + 0.59) + 0.14);

    oColor = vec4(mapped, 1);
}