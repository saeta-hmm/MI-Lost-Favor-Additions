#version 150

uniform sampler2D DiffuseSampler;
uniform float Intensity;
uniform float Time;
uniform float BlockSize;
uniform vec2 ScreenSize;

in vec2 texCoord;
out vec4 fragColor;

//Highly inspired by DaFaqs's noise_edge shader, so ty <3
//https://github.com/DaFuqs/Spectrum/blob/1.21.1-neoforge/src/main/resources/assets/spectrum/shaders/program/noise_edge.fsh

float noise(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}


void main() {
    vec4 base = texture(DiffuseSampler, texCoord);

    vec2 center = texCoord - 0.5;
    float dist = length(center);

    vec2 pixel = texCoord * ScreenSize;

    float blockPx = max(1.0, ScreenSize.y * (BlockSize / 2160.0));
    vec2 block = floor(pixel / blockPx);

    float pull = noise(block * 7.0 + Time * 0.6 + vec2(1.2, 3.4)) * 0.5;
    float distortedDist = dist - pull;

    float t = clamp(Intensity / 1.0, 0.0, 1.0);


    float edge0 = mix(0.0, -0.5, t);
    float edge1 = mix(0.15, -0.3, t);

    float edge = smoothstep(edge0, edge1, distortedDist);

    float n = noise(block * 500.0 + Time * 5.0 + vec2(1.23, 4.56));

    float blendFactor = clamp(edge * Intensity,0.0, 1.0);

    float forceNoise = smoothstep(0.8, 1.0, Intensity);

    blendFactor = mix(blendFactor, 1.0, forceNoise);
    vec3 rgb = mix(base.rgb, vec3(n), blendFactor);

    fragColor = vec4(rgb, 1.0);
}