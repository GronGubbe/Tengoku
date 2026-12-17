#version 330 core

layout (location = 0) in vec3 aPosition;
layout (location = 1) in vec3 aNormal;
layout (location = 2) in vec2 aTexCoord;
layout (location = 3) in vec4 aTangent;

out vec3 vNormal;
out vec2 vTexCoord;
out vec3 vWorldPosition;
out vec4 vTangent;

uniform mat4 uModelMatrix;
uniform mat4 uViewMatrix;
uniform mat4 uProjectionMatrix;
uniform mat3 uNormalMatrix;

void main() {
    vNormal = uNormalMatrix * aNormal;
    vTexCoord = aTexCoord;
    vWorldPosition = (uModelMatrix * vec4(aPosition, 1.0)).xyz;
    vTangent = vec4(mat3(uModelMatrix) * aTangent.xyz, aTangent.w);

    gl_Position = uProjectionMatrix * uViewMatrix * uModelMatrix * vec4(aPosition, 1.0);
}