#version 330 core

in vec2 vTexCoord;

out vec4 oColor;

uniform vec4 uBaseColorFactor;
uniform sampler2D uBaseColorTexture;

void main() {
    oColor = texture(uBaseColorTexture, vTexCoord) * uBaseColorFactor;
}