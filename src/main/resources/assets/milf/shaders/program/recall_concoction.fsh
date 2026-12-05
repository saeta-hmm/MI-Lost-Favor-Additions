#version 150


uniform sampler2D DiffuseSampler;
uniform float Intensity;
uniform float BlockSize;


in vec2 texCoord;
out vec4 fragColor;


void main() {

    vec2 texSize = vec2(textureSize(DiffuseSampler, 0));
    float aspectRatio = texSize.x / texSize.y;

    vec2 center = vec2(0.5, 0.5);
    vec2 uv = texCoord - center;
    uv.x *= aspectRatio;

    vec2 blockStep = BlockSize * Intensity / texSize;
    blockStep.x *= aspectRatio;
    uv = floor(uv / blockStep) * blockStep + (blockStep * 0.5);

    float dist = length(uv);
    float maxRadius = length(vec2(0.5 * aspectRatio, 0.5));
    float normDist = dist / maxRadius;

    float progress = pow(Intensity, 3.0);


    float stretch = mix(1.0, 0.65, pow(progress, 1.2));
    vec2 warpedUV = uv * stretch;

    warpedUV.x /= aspectRatio;
    warpedUV += center;

    vec4 color = vec4(0.0);
    int samples = 8;
    float blurStrength = progress * 0.55 * normDist;

    for (int i = 0; i < samples; i++) {
        float t = float(i) / float(samples - 1);
        vec2 sampleUV = mix(warpedUV, center, t * blurStrength);
        color += texture(DiffuseSampler, clamp(sampleUV, 0.001, 0.999));
    }
    color /= float(samples);

    float blackout = smoothstep(0.8, 1.0, pow(Intensity, 1.5));

    color.rgb *= (1.0 - blackout);

    fragColor = vec4(color.rgb, 1.0);
}