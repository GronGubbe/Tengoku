#version 330 core

in vec3 vNormal;
in vec2 vTexCoord;

out vec4 oColor;

uniform vec4 uBaseColorFactor;
uniform sampler2D uBaseColorTexture;

void main() {
    vec3 normal = normalize(vNormal);
    vec3 color = normal * 0.5 + 0.5;

    oColor = vec4(color, 1.0);
}