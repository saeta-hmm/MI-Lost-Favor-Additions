#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D DiffuseDepthSampler;
uniform sampler2D MinecraftDepthSampler;
uniform float OutlineSize;

in vec2 texCoord;
in vec2 sampleStep;
in vec2 ScreenPosition;

out vec4 fragColor;

void main() {
	vec4 hl = texture(DiffuseSampler, texCoord);

	if (hl.a > 0.00109) {
		if (texture(DiffuseDepthSampler, texCoord).r - texture(MinecraftDepthSampler, texCoord).r > 0.0001) {

            float diagonal = mod(ScreenPosition.x + ScreenPosition.y, OutlineSize * 4);

            if(diagonal >= OutlineSize * 2){
                discard;
            } else {
                fragColor = vec4(hl.r, hl.g, hl.b, 0.6);
            }

		} else {
			fragColor = vec4(hl.r, hl.g, hl.b, 0.2);
		}
	} else {
		float a = 0.0;
		float r = 1.0;
		float g = 1.0;
		float b = 1.0;

		for (float i = -OutlineSize; i <= OutlineSize; i += 1.0) {
			for (float j = -OutlineSize; j <= OutlineSize; j += 1.0) {
				vec4 c = texture(DiffuseSampler, texCoord + vec2(i, j) * sampleStep);

				if (c.a > 0.00109) {
					a = 1.0;
					r = c.r;
					g = c.g;
					b = c.b;
				}
			}
		}

		if (a > 0.0) {
			fragColor = vec4(r, g, b, 1.0);
		} else {
			discard;
		}
	}
}