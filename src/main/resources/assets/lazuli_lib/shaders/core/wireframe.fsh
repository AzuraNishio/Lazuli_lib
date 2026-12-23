#version 330

uniform vec4 ColorModulator;

in vec2 texCoord0;
out vec4 fragColor;

void main() {
    vec4 color = vec4(1.0);

    color.a = smoothstep(0.95, 0.954, fract(max(2.0 * abs(texCoord0.x - 0.5), 2.0 * abs(texCoord0.y - 0.5))));
    color.a += smoothstep(0.975, 0.977, 1.0 - abs(abs(texCoord0.x - texCoord0.y))) * 0.5;
    color.a += smoothstep(0.975, 0.977, 1.0 - abs(abs((1.0 - texCoord0.x) - texCoord0.y))) * 0.5;
    color.a += 0.1;
    if (color.a == 0.0) {
        discard;
    }

    fragColor = color * ColorModulator;
}
