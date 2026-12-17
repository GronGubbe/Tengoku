#version 330 core

layout (location = 0) in vec3 aPosition;

uniform mat4 uModelMatrix;
uniform mat4 uLightMatrix;

out vec3 vWorldPosition;

void main() {
    vec4 world = uModelMatrix * vec4(aPosition, 1.0);
    vWorldPosition = world.xyz;
    gl_Position = uLightMatrix * world;
}