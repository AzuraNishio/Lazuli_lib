#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;
uniform float flash;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    fragColor = texture(InSampler, texCoord + sin(texCoord.x * 10.0) * flash * 0.1);
    fragColor.r *= 1.0 - flash;
    fragColor += flash * 0.5;
}
