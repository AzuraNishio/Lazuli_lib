#version 150

uniform sampler2D InputColor;
in vec2 texCoord;

out vec4 fragColor;

void main() {
    fragColor = texture(InputColor, texCoord);
    fragColor += step(texCoord.x + texCoord.y, 0.1);
    //fragColor.g = 0.0;
    //fragColor.g = 1.0;
}
