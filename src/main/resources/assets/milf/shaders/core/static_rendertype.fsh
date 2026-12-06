#version 150

uniform sampler2D Sampler0;
uniform vec2 ScreenSize;
uniform float GameTime;
uniform float AlphaMultiplier;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

float noise(vec2 p) {
	return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
	vec4 base = texture(Sampler0, texCoord0);

	if (base.a < 0.1) discard;


	float blockPx = max(1.0, ScreenSize.y * (6.0 / 2160.0));
	vec2 block = floor(gl_FragCoord.xy / blockPx);



	float n = noise(block + vec2(1.23, 4.56) + GameTime * 50.0);

	vec3 rgb = mix(base.rgb, vec3(n), 0.48);
	fragColor = vec4(rgb, base.a * 0.35 * AlphaMultiplier);
}