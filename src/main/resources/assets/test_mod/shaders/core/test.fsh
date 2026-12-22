#version 330
#extension GL_ARB_separate_shader_objects : require

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    mat4 TextureMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
};

layout(std140) uniform LazuliCustomUniforms {
    float test;
};


layout(location = 0) in vec4 vertexColor;
layout(location = 0) out vec4 fragColor;

void main() {
    vec4 color = vertexColor;
    if (color.a == 0.0) {
    discard;
    }

    color *= ColorModulator;
    //color.rgb = 0.03 / abs(sin(color.rgb * 50.0));
    //color.b = 0.0;
    color.a;

    fragColor = color * (0.5 + test); //sin(color * 5.0);

}
