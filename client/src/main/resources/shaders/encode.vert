#version 330 core

out vec2 vTexCoord;

const vec2 UVS[3] = vec2[3](
        vec2(0.0, 0.0),
        vec2(2.0, 0.0),
        vec2(0.0, 2.0)
);

void main() {
    vec2 uv = UVS[gl_VertexID];

    vTexCoord = uv;
    gl_Position = vec4(uv * 2.0 - 1.0, 0.0, 1.0);
}