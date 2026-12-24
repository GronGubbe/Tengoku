#version 330 core

in vec2 vTexCoord;

uniform sampler2D uSource;

out vec4 oColor;

void main() {
    vec3 color = texture(uSource, vTexCoord).rgb;
    vec3 tonemapped = color / (1 + color);

    oColor = vec4(tonemapped, 1);
}