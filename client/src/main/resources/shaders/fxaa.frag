#version 330 core

in vec2 vTexCoord;

uniform sampler2D uEncodedColor;
uniform vec2 uTexelSize;

out vec4 oColor;

const float EDGE_THRESHOLD_MIN = 0.0833;
const float EDGE_THRESHOLD = 0.166;
const float SUBPIXEL_QUALITY = 0.75;

const int SEARCH_STEPS = 12;
const float SEARCH_STEP_SIZES[SEARCH_STEPS] = float[SEARCH_STEPS](
        1.0, 1.0, 1.0, 1.0, 1.0, 1.5, 2.0, 2.0, 2.0, 2.0, 4.0, 8.0
);

float luma(vec3 color) {
    return dot(color, vec3(0.299, 0.587, 0.114));
}

float lumaAt(vec2 uv) {
    return luma(texture(uEncodedColor, uv).rgb);
}

float searchEdgeEnd(vec2 startUv, vec2 dir, float localAverage, float gradientScaled, out float endDelta) {
    float walked = 0.0;
    endDelta = 0.0;

    for (int i = 0; i < SEARCH_STEPS; i++) {
        walked += SEARCH_STEP_SIZES[i];
        endDelta = lumaAt(startUv + dir * walked) - localAverage;

        if (abs(endDelta) >= gradientScaled) {
            break;
        }
    }

    return walked;
}

void main() {
    vec2 uv = vTexCoord;
    vec3 center = texture(uEncodedColor, uv).rgb;

    float lumaC = luma(center);
    float lumaN = lumaAt(uv + vec2(0.0, uTexelSize.y));
    float lumaS = lumaAt(uv - vec2(0.0, uTexelSize.y));
    float lumaE = lumaAt(uv + vec2(uTexelSize.x, 0.0));
    float lumaW = lumaAt(uv - vec2(uTexelSize.x, 0.0));

    float lumaMin = min(lumaC, min(min(lumaN, lumaS), min(lumaE, lumaW)));
    float lumaMax = max(lumaC, max(max(lumaN, lumaS), max(lumaE, lumaW)));
    float lumaRange = lumaMax - lumaMin;

    if (lumaRange < max(EDGE_THRESHOLD_MIN, lumaMax * EDGE_THRESHOLD)) {
        oColor = vec4(center, 1.0);
        return;
    }

    float lumaNE = lumaAt(uv + uTexelSize);
    float lumaNW = lumaAt(uv + vec2(-uTexelSize.x, uTexelSize.y));
    float lumaSE = lumaAt(uv + vec2(uTexelSize.x, -uTexelSize.y));
    float lumaSW = lumaAt(uv - uTexelSize);

    float edgeHorizontal = abs(lumaNW + lumaSW - 2.0 * lumaW) + abs(lumaN + lumaS - 2.0 * lumaC) * 2.0 + abs(lumaNE + lumaSE - 2.0 * lumaE);
    float edgeVertical = abs(lumaNW + lumaNE - 2.0 * lumaN) + abs(lumaW + lumaE - 2.0 * lumaC) * 2.0 + abs(lumaSW + lumaSE - 2.0 * lumaS);

    bool isHorizontal = edgeHorizontal >= edgeVertical;

    float luma1 = isHorizontal ? lumaS : lumaW;
    float luma2 = isHorizontal ? lumaN : lumaE;

    float gradient1 = luma1 - lumaC;
    float gradient2 = luma2 - lumaC;

    bool side1Steeper = abs(gradient1) >= abs(gradient2);

    float gradientScaled = 0.25 * max(abs(gradient1), abs(gradient2));
    float localAverage = 0.5 * ((side1Steeper ? luma1 : luma2) + lumaC);

    float stepLength = isHorizontal ? uTexelSize.y : uTexelSize.x;
    stepLength = side1Steeper ? -stepLength : stepLength;

    vec2 across = isHorizontal ? vec2(0.0, stepLength) : vec2(stepLength, 0.0);
    vec2 along = isHorizontal ? vec2(uTexelSize.x, 0.0) : vec2(0.0, uTexelSize.y);

    vec2 edgeUv = uv + across * 0.5;

    float endDeltaNeg;
    float endDeltaPos;

    float distNeg = searchEdgeEnd(edgeUv, -along, localAverage, gradientScaled, endDeltaNeg);
    float distPos = searchEdgeEnd(edgeUv, along, localAverage, gradientScaled, endDeltaPos);

    bool negCloser = distNeg < distPos;
    float distNearest = negCloser ? distNeg : distPos;
    float endDelta = negCloser ? endDeltaNeg : endDeltaPos;
    float spanLength = distNeg + distPos;

    bool centerDarker = lumaC < localAverage;
    bool variationMatches = (endDelta < 0.0) != centerDarker;

    float edgeBlend = variationMatches ? 0.5 - distNearest / spanLength : 0.0;
    float lumaAverage = (2.0 * (lumaN + lumaS + lumaE + lumaW) + lumaNE + lumaNW + lumaSE + lumaSW) / 12.0;

    float subpixel = smoothstep(0.0, 1.0, clamp(abs(lumaAverage - lumaC) / lumaRange, 0.0, 1.0));
    subpixel = subpixel * subpixel * SUBPIXEL_QUALITY;

    float blend = max(edgeBlend, subpixel);

    oColor = vec4(texture(uEncodedColor, uv + across * blend).rgb, 1.0);
}