#version 330 core

in vec2 vUv;

uniform sampler2D uTexture;
uniform vec4 uColor;

out vec4 oColor;

void main() {
    oColor = texture(uTexture, vUv) * uColor;
}