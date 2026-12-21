#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:oit.glsl>

layout(location = 0) in vec4 vertexColor;

#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif

void main() {
    vec4 color = vertexColor;
    if (color.a == 0.0) {
    discard;
    }

    color *= ColorModulator;
    //color.rgb = 0.03 / abs(sin(color.rgb * 50.0));
    //color.b = 0.0;
    color.a;

    fragColor = color;

}
