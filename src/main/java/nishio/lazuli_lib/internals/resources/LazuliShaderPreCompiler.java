package nishio.lazuli_lib.internals.resources;

import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import net.minecraft.resources.Identifier;
import nishio.lazuli_lib.core.shaders.LazuliUniformType;
import nishio.lazuli_lib.internals.LazuliLog;
import nishio.lazuli_lib.internals.LazuliShaderCompileError;
import nishio.lazuli_lib.internals.LazuliShaderException;
import nishio.lazuli_lib.internals.LazuliShaderTop;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.lwjgl.util.shaderc.Shaderc.*;


public class LazuliShaderPreCompiler {
    private final LazuliShaderTop shader;
    List<String> vertexOutputLocations = new ArrayList<>();
    List<String> vertexInputLocations = new ArrayList<>();
    Map<String, LazuliUniformType> uniforms = new HashMap<>();
    boolean useDynamicUniforms = false;
    boolean useProjectionUniform = false;
    boolean useSamplerInfo = false;
    static String dynamicTransforms = """
            \n
            layout(std140) uniform DynamicTransforms {
                mat4 ModelViewMat;
                mat4 TextureMat;
                vec4 ColorModulator;
                vec3 ModelOffset;
            };
            \n
            """;
    static String projection = """
            \n
            layout(std140) uniform Projection {
                mat4 ProjMat;
            };
            \n
            """;

    static String samplerInfo = """
            layout(std140) uniform SamplerInfo {
                vec2 OutSize;
                vec2 InSize;
            };
            """;

    public LazuliShaderPreCompiler(LazuliShaderTop shader){
        this.shader = shader;
        for (VertexFormatElement element : shader.vertexFormat.getElements()){
            vertexInputLocations.add(element.name());
        }

    }

    public static String validateGlsl(String source, boolean isVertex) {
        long compiler = shaderc_compiler_initialize();
        long options = shaderc_compile_options_initialize();

        shaderc_compile_options_set_target_env(
                options,
                shaderc_target_env_opengl,
                shaderc_env_version_opengl_4_5
        );

        shaderc_compile_options_set_auto_bind_uniforms(options, true);
        shaderc_compile_options_set_auto_map_locations(options, true);

        long result = shaderc_compile_into_spv(
                compiler, source,
                isVertex ? shaderc_glsl_vertex_shader : shaderc_glsl_fragment_shader,
                "shader", "main", options
        );

        String errors = shaderc_result_get_error_message(result);

        shaderc_result_release(result);
        shaderc_compile_options_release(options);
        shaderc_compiler_release(compiler);

        return errors;
    }

    public  String precompile(String source, String extension, Identifier id, Path absolutePath) throws LazuliShaderCompileError {
        boolean isVertex = extension.equals(".vsh");
        List<String> inputLocations = isVertex? vertexInputLocations : vertexOutputLocations;

        String shaderLog = "";
        if (!source.contains("skipCompileCheck")) {
             shaderLog = validateGlsl(source, isVertex);
        }
        if (!shaderLog.isEmpty()) throw new LazuliShaderCompileError(shaderLog, absolutePath, id.withSuffix(extension));


        StringBuilder builder = new StringBuilder(source);

        //#version 330
        //#extension GL_ARB_separate_shader_objects : require
        //
        //uniform vec4 ColorModulator;
        //uniform float test;
        //
        //layout(location = 0) in vec4 vertexColor;
        //layout(location = 0) out vec4 fragColor;


        // Add layout locations to inputs
        var matcher = Pattern.compile("[;\\n][\\n|\\s]*(in)\\s+(\\w+)\\s+(\\w+)[\\n|\\s]*;", Pattern.MULTILINE)
                .matcher(builder);

        while (matcher.find()){
            String inputName = matcher.group(3);
            if (!inputLocations.contains(inputName)){
                String log = "Input %s does not exist in %s! The existing inputs are ".formatted(inputName, id.toString().concat(extension));
                for (String input : inputLocations){
                    log = log.concat(input).concat(", ");
                }
                throw new LazuliShaderException(log.substring(0, log.length() - 2).concat("."));
            } else {
                builder.insert(matcher.start(1), "layout(location = %s) ".formatted(inputLocations.indexOf(inputName)));
            }
        }
        vertexOutputLocations.clear();

        // Collect output locations
        matcher = Pattern.compile("[;\\n][\\n|\\s]*(out)\\s+(\\w+)\\s+(\\w+)[\\n|\\s]*;", Pattern.MULTILINE)
                .matcher(builder);


        while (matcher.find()){
            String inputName = matcher.group(3);

            builder.insert(matcher.start(1), "layout(location = %s) ".formatted(vertexOutputLocations.size()));
            vertexOutputLocations.add(inputName);
        }

        //LazuliLog.Shaders.info("Pre-compiling uniforms");
        // Find uniforms
        matcher = Pattern.compile("[;\\n][\\n|\\s]*(uniform)\\s+(\\w+)\\s+(\\w+)[\\n|\\s]*;", Pattern.MULTILINE)
                .matcher(builder);

        List<String> uniforms = new ArrayList<>();
        while (matcher.find()){
            String uniformName = matcher.group(3);
            String typeName = matcher.group(2);
            //LazuliLog.Shaders.info("doing stuff to %s".formatted(uniformName));

            if (" sampler2D ".contains(typeName)){
                if (!shader.isRegistered() && !shader.hasSampler(uniformName)) {
                    shader.addSampler(uniformName);
                }
                continue;
            }

            if (dynamicTransforms.contains(uniformName.concat(";"))){
                useDynamicUniforms = true;
            } else if (projection.contains(uniformName.concat(";"))){
                useProjectionUniform = true;
            } else if (samplerInfo.contains(uniformName.concat(";"))){
                useSamplerInfo = true;
            } else {
                if (!shader.isRegistered() && !shader.uniformExists(uniformName)) {
                    //LazuliLog.Shaders.info("adding %s".formatted(uniformName));

                    shader.addUniform(uniformName, LazuliUniformType.fromGlslString(typeName));
                    uniforms.add(uniformName);
                }
            }

            builder.insert(matcher.start(1), "/*");
            builder.insert(matcher.end() + 2, "*/");
        }
        //LazuliLog.Shaders.info("Adding uniform blocks");

        if (useDynamicUniforms){
            builder.insert(builder.indexOf("\n") + 1, dynamicTransforms);
        }

        if (useProjectionUniform){
            builder.insert(builder.indexOf("\n") + 1, projection);
        }

        if (useSamplerInfo){
            builder.insert(builder.indexOf("\n") + 1, projection);
        }

        if (!isVertex || !uniforms.isEmpty()) {
            if (!shader.getUniforms().isEmpty()) {
                String customUniformsString = "";
                for (var o : shader.getUniforms()) {
                    String name = (String) o;
                    if (isVertex && !uniforms.contains(name)) continue;
                    LazuliUniformType type = shader.getUniformType(name);
                    customUniformsString = customUniformsString.concat("\n\t%s %s;".formatted(type.name().toLowerCase(), name));
                }

                builder.insert(builder.indexOf("\n") + 1, """
                        \n
                        layout(std140) uniform LazuliCustomUniforms {%s
                        };
                        \n
                        """.formatted(customUniformsString));
            }
        }

        // Insert GL_ARB_separate_shader_objects extension if missing
        if (!source.contains("#extension GL_ARB_separate_shader_objects : require")){
            builder.insert(builder.indexOf("\n") + 1, "#extension GL_ARB_separate_shader_objects : require \n");
        }



        return builder.toString();
    }
}
