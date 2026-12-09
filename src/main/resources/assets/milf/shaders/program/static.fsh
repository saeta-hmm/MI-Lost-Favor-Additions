#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 ScreenSize;
uniform float Time;

in vec2 texCoord;
in vec2 sampleStep;
in vec2 ScreenPosition;

out vec4 fragColor;

float noise(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec4 base = texture(DiffuseSampler, texCoord);

    if (base.a < 0.1) discard;


    float blockPx = max(1.0, ScreenSize.y * (6.0 / 2160.0));
    vec2 block = floor(gl_FragCoord.xy / blockPx);



    float n = noise(block + vec2(1.23, 4.56) + Time * 50.0);

    fragColor = vec4(vec3(n), base.a);
}