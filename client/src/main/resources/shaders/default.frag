#version 330 core

#define MAX_POINT_LIGHTS 16

in vec3 vNormal;
in vec2 vTexCoord;
in vec3 vWorldPosition;

out vec4 oColor;

uniform vec3 uCameraPosition;

struct PointLight {
    vec3 position;
    vec3 color;
    float intensity;
};

uniform PointLight uPointLights[MAX_POINT_LIGHTS];
uniform int uPointLightCount;

uniform float uAmbientIntensity;

uniform vec4 uBaseColorFactor;
uniform sampler2D uBaseColorTexture;

void main() {
    vec3 normal = normalize(vNormal);
    vec3 viewDirection = normalize(uCameraPosition - vWorldPosition);

    vec4 baseColor = texture(uBaseColorTexture, vTexCoord) * uBaseColorFactor;

    vec3 ambient = vec3(uAmbientIntensity);
    vec3 diffuse = vec3(0.0);
    vec3 specular = vec3(0.0);

    for (int i = 0; i < uPointLightCount; i++) {
        PointLight light = uPointLights[i];

        vec3 lightOffset = light.position - vWorldPosition;

        float lightDistance = length(lightOffset);
        float safeDistance = max(lightDistance, 0.001);

        float attenuation = 1.0 / (safeDistance * safeDistance);
        vec3 lightDirection = lightOffset / safeDistance;

        float diffuseIntensity = max(dot(normal, lightDirection), 0.0);

        vec3 halfwayDirection = normalize(lightDirection + viewDirection);
        float specularIntensity = 0.0;

        if (diffuseIntensity > 0.0) {
            float specularAlignment = max(dot(normal, halfwayDirection), 0.0);
            specularIntensity = pow(specularAlignment, 32.0);
        }

        diffuse += light.color * light.intensity * diffuseIntensity * attenuation;
        specular += light.color * light.intensity * specularIntensity * attenuation;
    }

    vec3 litColor = baseColor.rgb * (ambient + diffuse) + specular;

    oColor = vec4(litColor, baseColor.a);
}