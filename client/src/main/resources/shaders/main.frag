#version 330 core

#define PI 3.14159265359
#define MAX_POINT_LIGHTS 16
#define VOGEL_GOLDEN_ANGLE 2.39996323

in vec3 vNormal;
in vec2 vTexCoord;
in vec3 vWorldPosition;
in vec4 vTangent;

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

uniform float uMetallicFactor;
uniform float uRoughnessFactor;
uniform sampler2D uMetallicRoughnessTexture;

uniform sampler2D uNormalTexture;
uniform float uNormalScale;

uniform samplerCubeShadow uShadowMap;

uniform float uShadowFarPlane;

uniform bool uShadowsEnabled;
uniform int uShadowMapSize;
uniform int uShadowFilterRadius;
uniform float uShadowSoftness;
uniform int uShadowSampleCount;

float shadowFactor(vec3 lightPosition, vec3 surfaceNormal) {
    if (!uShadowsEnabled) {
        return 1.0;
    }

    vec3 lightToFragment = vWorldPosition - lightPosition;
    float current = length(lightToFragment);

    if (current >= uShadowFarPlane) {
        return 1.0;
    }

    vec3 toLight = -lightToFragment / max(current, 0.001);

    float texel = 2.0 * current / uShadowMapSize;
    float filterRadius = texel * max(uShadowFilterRadius, 0) * max(uShadowSoftness, 0.0);

    float cosAngle = max(dot(surfaceNormal, toLight), 0.05);
    float tanAngle = sqrt(1.0 - cosAngle * cosAngle) / cosAngle;
    float bias = texel * (1.0 + 2.0 * tanAngle);

    vec3 offsetPosition = vWorldPosition + surfaceNormal * (texel * 1.5);
    vec3 lookupDirection = offsetPosition - lightPosition;

    vec3 forward = normalize(lookupDirection);
    vec3 helper = abs(forward.y) > 0.99 ? vec3(1.0, 0.0, 0.0) : vec3(0.0, 1.0, 0.0);

    vec3 right = normalize(cross(helper, forward));
    vec3 up = cross(forward, right);

    float planeDistance = dot(surfaceNormal, lightToFragment);
    float maxDelta = filterRadius * 20.0;

    float lit = 0.0;

    for (int i = 0; i < uShadowSampleCount; i++) {
        float radius = sqrt((i + 0.5) / uShadowSampleCount);
        float theta = i * VOGEL_GOLDEN_ANGLE;

        vec2 samplePosition = radius * vec2(cos(theta), sin(theta));
        vec3 offset = (right * samplePosition.x + up * samplePosition.y) * filterRadius;

        vec3 sampleDirection = lookupDirection + offset;

        float denominator = min(dot(surfaceNormal, normalize(sampleDirection)), -0.02);
        float receiver = clamp(planeDistance / denominator, current - maxDelta, current + maxDelta);

        lit += texture(uShadowMap, vec4(sampleDirection, (receiver - bias) / uShadowFarPlane));
    }

    float grazingFade = smoothstep(0.0, 0.035, dot(surfaceNormal, toLight));
    return mix(1.0, lit / uShadowSampleCount, grazingFade);
}

float hashPixel(vec2 pixel) {
    return fract(52.9829189 * fract(dot(pixel, vec2(0.06711056, 0.00583715))));
}

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

vec3 linearToSRGB(vec3 color) {
    vec3 low = color * 12.92;
    vec3 high = 1.055 * pow(color, vec3(1.0 / 2.4)) - 0.055;

    return mix(high, low, lessThanEqual(color, vec3(0.0031308)));
}

vec3 sRGBToLinear(vec3 color) {
    vec3 low = color / 12.92;
    vec3 high = pow((color + 0.055) / 1.055, vec3(2.4));

    return mix(high, low, lessThanEqual(color, vec3(0.04045)));
}

vec3 fresnelSchlick(float cosTheta, vec3 F0) {
    float factor = pow(1.0 - clamp(cosTheta, 0.0, 1.0), 5.0);

    return F0 + (1.0 - F0) * factor;
}

float distributionGGX(vec3 normal, vec3 halfwayDirection, float roughness) {
    float a = roughness * roughness;
    float a2 = a * a;

    float NdotH = max(dot(normal, halfwayDirection), 0.0);

    float denominator = NdotH * NdotH * (a2 - 1.0) + 1.0;

    return a2 / (PI * denominator * denominator);
}

float geometrySchlickGGX(float NdotX, float roughness) {
    float r = roughness + 1.0;
    float k = (r * r) / 8.0;

    return NdotX / (NdotX * (1.0 - k) + k);
}

float geometrySmith(float NdotV, float NdotL, float roughness) {
    float geometryView = geometrySchlickGGX(NdotV, roughness);
    float geometryLight = geometrySchlickGGX(NdotL, roughness);

    return geometryView * geometryLight;
}

void main() {
    vec3 N = normalize(vNormal);
    vec3 T = normalize(vTangent.xyz - dot(vTangent.xyz, N) * N);
    vec3 B = normalize(cross(N, T)) * vTangent.w;

    mat3 TBN = mat3(T, B, N);

    vec4 baseColor = texture(uBaseColorTexture, vTexCoord) * uBaseColorFactor;

    vec4 metallicRoughness = texture(uMetallicRoughnessTexture, vTexCoord);

    float metallic = clamp(uMetallicFactor * metallicRoughness.b, 0.0, 1.0);
    float roughness = clamp(uRoughnessFactor * metallicRoughness.g, 0.04, 1.0);

    vec3 tangentNormal = texture(uNormalTexture, vTexCoord).rgb * 2.0 - 1.0;
    tangentNormal.xy *= uNormalScale;

    vec3 normal = normalize(TBN * tangentNormal);

    vec3 viewDirection = normalize(uCameraPosition - vWorldPosition);

    float NdotV = max(dot(normal, viewDirection), 0.0);

    vec3 F0 = mix(vec3(0.04), baseColor.rgb, metallic);

    vec3 totalLighting = vec3(0.0);

    int lightCount = clamp(uPointLightCount, 0, MAX_POINT_LIGHTS);

    for (int i = 0; i < lightCount; i++) {
        PointLight light = uPointLights[i];

        vec3 lightOffset = light.position - vWorldPosition;

        float lightDistance = length(lightOffset);
        float safeDistance = max(lightDistance, 0.001);

        vec3 lightDirection = lightOffset / safeDistance;

        float NdotL = max(dot(normal, lightDirection), 0.0);

        if (NdotL <= 0.0) {
            continue;
        }

        vec3 halfwayDirection = normalize(viewDirection + lightDirection);

        float cosTheta = max(dot(halfwayDirection, viewDirection), 0.0);

        vec3 F = fresnelSchlick(cosTheta, F0);
        vec3 kD = (1.0 - F) * (1.0 - metallic);

        vec3 numerator = distributionGGX(normal, halfwayDirection, roughness) * F * geometrySmith(NdotV, NdotL, roughness);
        float denominator = max(4.0 * NdotV * NdotL, 0.0001);

        vec3 specularBRDF = numerator / denominator;
        vec3 diffuseBRDF = kD * baseColor.rgb / PI;

        float attenuation = 1.0 / (safeDistance * safeDistance);
        vec3 radiance = light.color * light.intensity * attenuation;

        vec3 directLighting = (diffuseBRDF + specularBRDF) * radiance * NdotL;

        float shadow = i == 0 ? shadowFactor(light.position, N) : 1.0;

        totalLighting += directLighting * shadow;
    }

    vec3 ambientLighting = baseColor.rgb * uAmbientIntensity;
    vec3 finalColor = ambientLighting + totalLighting;

    vec3 encodedColor = linearToSRGB(max(finalColor, vec3(0.0)));

    float noiseA = hashPixel(gl_FragCoord.xy);
    float noiseB = hash12(gl_FragCoord.xy);
    float dither = (noiseA + noiseB - 1.0) / 255.0;

    encodedColor = clamp(encodedColor + vec3(dither), 0.0, 1.0);
    finalColor = sRGBToLinear(encodedColor);

    oColor = vec4(finalColor, baseColor.a);
}