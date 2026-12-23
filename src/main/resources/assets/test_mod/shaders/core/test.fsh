#version 330

uniform vec4 ColorModulator;
uniform float test;

in vec4 vertexColor;
out vec4 fragColor;

void main() {
    vec4 color = vertexColor;
    if (color.a == 0.0) {
        discard;
    }

    //color *= ColorModulator;

    vec3 borders = 1.0 - fract(abs(2.0 * (color.rgb - 0.5)));
    float border = min(borders.r, min(borders.g, borders.b));

    color.rgba += (color.a - 0.3) * 0.2;
    color.rgba *= vec4(0.5, 0.5, 0.5, 0.0) + 0.1 / border;
    color.rgba -= (color.a - 0.3) * 0.2;

    //color.b = 0.0;

    fragColor = color * (1.1 + test); //sin(color * 5.0);

    if (fragColor.a == 0.0) {
        discard;
    }
}
