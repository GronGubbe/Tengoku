#version 330 core

in vec3 vWorldPosition;

uniform vec3 uLightPosition;
uniform float uShadowFarPlane;

void main() {
    gl_FragDepth = length(vWorldPosition - uLightPosition) / uShadowFarPlane;
}