#version 330 core

layout (location = 0) in vec2 aPosition;
layout (location = 1) in vec2 aUv;

uniform vec2 uWindowSize;

out vec2 vUv;

void main() {
    vec2 clipPos = aPosition / uWindowSize;
    clipPos = clipPos * 2 - 1;
    clipPos = vec2(clipPos.x, clipPos.y * -1);

    vUv = aUv;
    gl_Position = vec4(clipPos, 0, 1);
}