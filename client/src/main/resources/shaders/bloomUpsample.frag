#version 330 core

in vec2 vTexCoord;

uniform sampler2D uSource;

out vec4 oColor;

void main() {
    vec2 texel = 1.0 / vec2(textureSize(uSource, 0));

    vec3 a = texture(uSource, vTexCoord + texel * vec2(-1.0, 1.0)).rgb;
    vec3 b = texture(uSource, vTexCoord + texel * vec2( 0.0, 1.0)).rgb;
    vec3 c = texture(uSource, vTexCoord + texel * vec2( 1.0, 1.0)).rgb;

    vec3 d = texture(uSource, vTexCoord + texel * vec2(-1.0, 0.0)).rgb;
    vec3 e = texture(uSource, vTexCoord + texel * vec2( 0.0, 0.0)).rgb;
    vec3 f = texture(uSource, vTexCoord + texel * vec2( 1.0, 0.0)).rgb;

    vec3 g = texture(uSource, vTexCoord + texel * vec2(-1.0,-1.0)).rgb;
    vec3 h = texture(uSource, vTexCoord + texel * vec2( 0.0,-1.0)).rgb;
    vec3 i = texture(uSource, vTexCoord + texel * vec2( 1.0,-1.0)).rgb;

    vec3 sum = e * 4.0 + (b + d + f + h) * 2.0 + (a + c + g + i);

    oColor = vec4(sum / 16.0, 1.0);
}