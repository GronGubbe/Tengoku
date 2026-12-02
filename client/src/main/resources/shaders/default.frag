#version 330 core

in vec3 vNormal;
in vec2 vTexCoord;
in vec3 vWorldPosition;

out vec4 oColor;

uniform vec3 uLightPosition;
uniform vec3 uLightColor;
uniform float uLightIntensity;
uniform float uAmbientIntensity;

uniform vec4 uBaseColorFactor;
uniform sampler2D uBaseColorTexture;

void main() {
    vec3 normal = normalize(vNormal);

    vec3 lightOffset = uLightPosition - vWorldPosition;

    float lightDistance = length(lightOffset);
    float safeDistance = max(lightDistance, 0.001);

    float attenuation = 1.0 / (safeDistance * safeDistance);
    vec3 lightDirection = lightOffset / safeDistance;
    float diffuseIntensity = max(dot(normal, lightDirection), 0.0);

    vec4 baseColor = texture(uBaseColorTexture, vTexCoord) * uBaseColorFactor;

    vec3 ambient = vec3(uAmbientIntensity);
    vec3 diffuse = uLightColor * uLightIntensity * diffuseIntensity * attenuation;

    vec3 litColor = baseColor.rgb * (ambient + diffuse);

    oColor = vec4(litColor, baseColor.a);
}