#version 330 core

in vec2 vTexCoord;

uniform sampler2D uSource;

out vec4 oColor;

void main() {
    vec2 texel = 1.0 / vec2(textureSize(uSource, 0));

    vec3 a = texture(uSource, vTexCoord + texel * vec2(-1.0,  1.0)).rgb;
    vec3 b = texture(uSource, vTexCoord + texel * vec2( 1.0,  1.0)).rgb;
    vec3 c = texture(uSource, vTexCoord + texel * vec2(-1.0, -1.0)).rgb;
    vec3 d = texture(uSource, vTexCoord + texel * vec2( 1.0, -1.0)).rgb;

    oColor = vec4((a + b + c + d) * 0.25, 1.0);
}