#version 330

uniform vec4 ColorModulator;
uniform sampler2D Texture;

in vec2 texCoord0;
out vec4 fragColor;

void main() {
    vec4 color = texture(Texture, texCoord0) * ColorModulator;
    if (color.a == 0.0) {
        discard;
    }
    fragColor = color;
}
