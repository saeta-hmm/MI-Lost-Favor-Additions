#version 150

uniform sampler2D Sampler0;
uniform vec2 ScreenSize;
uniform float GameTime;
uniform float AlphaMultiplier;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;


void main() {
	vec4 color = texture(Sampler0, texCoord0);
	if (color.a < 0.00109) {
		discard;
	}
	fragColor = vertexColor;
}