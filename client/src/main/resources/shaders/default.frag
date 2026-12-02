#version 330 core

in vec3 vNormal;
in vec2 vTexCoord;
in vec3 vWorldPosition;

out vec4 oColor;

uniform vec3 uLightPosition;

uniform vec4 uBaseColorFactor;
uniform sampler2D uBaseColorTexture;

void main() {
    vec3 normal = normalize(vNormal);

    vec3 lightDirection = normalize(uLightPosition - vWorldPosition);
    float diffuseIntensity = max(dot(normal, lightDirection), 0.0);

    vec4 baseColor = texture(uBaseColorTexture, vTexCoord) * uBaseColorFactor;

    vec3 litColor = baseColor.rgb * diffuseIntensity;

    oColor = vec4(litColor, baseColor.a);
}