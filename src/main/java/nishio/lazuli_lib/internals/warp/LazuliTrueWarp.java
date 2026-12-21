package nishio.lazuli_lib.internals.warp;

import net.minecraft.resources.Identifier;
import nishio.lazuli_lib.internals.LazuliLog;
import nishio.lazuli_lib.internals.compat.LazuliSodiumResourcePackCompat;

import java.util.*;

public class LazuliTrueWarp {
    static class Injection{
        String content;
        String target;
        String type;

        public Injection(String content, String target, String type){
            this.content = content;
            this.target = target;
            this.type = type;
        }
    }

    List<Injection> injections;
    List<Identifier> targets;
    List<String> samplers;

    Map<String, String> fragments = new HashMap<>();
    Map<String, String> vertexes = new HashMap<>();
    Identifier id;

    public LazuliTrueWarp(Identifier warpId){
        id = warpId;
        this.injections = new ArrayList<>();
        this.samplers = new ArrayList<>();

        this.targets = new ArrayList<>();
    }

    public LazuliTrueWarp register(){
        LazuliWarpManager.registerWarp(this);
        return this;
    }

    public LazuliTrueWarp addTarget(Identifier target){
        this.targets.add(target);
        return this;
    }

    LazuliTrueWarp addInjection(String content, String target, String type){
        this.injections.add(new Injection(content, target, type));
        return this;
    }

    LazuliTrueWarp addSampler(String sampler){
        this.samplers.add(sampler);
        return this;
    }

    LazuliTrueWarp addUniform(String uniform, String type){





        return this;
    }

    public void print() {
        String message = ".\n==============================================[ Lazuli Warp Dump ]==============================================";


        if (!this.samplers.isEmpty()) {
            message = message.concat("\n-----------------[ Samplers ]-----------------");
            for (String sampler : this.samplers) {
                message = message.concat("\nName: %s".formatted(sampler));
            }
        }

        message = message.concat("\n-----------------[ Injections ]-----------------\n");
        for (Injection i : injections) {
            message = message.concat("""
                     - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - 
                     Injection type: %s Target: %s
                     %s
                    """.formatted(i.type, i.target, i.content));
        }
        message = message.concat("\n=================================================================================================================");

        LazuliLog.Warp.info(message);
    }


    private String addUniforms(String oContent){
        String content = oContent;
        String uTarget = content.substring(0, content.indexOf('\n'));

        return content;
    }

    private String processContent(String content, Injection inj){
        String target = inj.target;
        String replacement;

        boolean REPLACE = target.contains("<REPLACE>");
        boolean NOT_WRAP = target.contains("<NOT_WRAP>");
        boolean SODIUM = target.contains("<SODIUM>");

        target = target.replace("<REPLACE>", "");
        target = target.replace("<NOT_WRAP>", "");
        target = target.replace("<SODIUM>", "");



        if(!SODIUM ^ LazuliSodiumResourcePackCompat.isIsSodiumLoaded()) {
            if (NOT_WRAP) {
                if (REPLACE) {
                    replacement = content;
                } else {
                    replacement = target.replace("X", inj.content);
                }
            } else {
                if (REPLACE) {
                    replacement = "\n".concat(inj.content).concat("\n");
                } else {
                    replacement = target.replace("X", "\n".concat(inj.content).concat("\n"));
                }
            }


            return content.replace(target.replace("X", ""), replacement);
        }
        return content;
    }

    public Map<String, String> generateFiles(){
        Map<String, String> files = new HashMap<>();
        for (String id : fragments.keySet()){
            String content = fragments.get(id);
            String name = Identifier.withDefaultNamespace(id).getPath();
            LazuliLog.Shaders.info(id);

            content = addUniforms(content);
            for (Injection inj : injections) {
                if(Objects.equals(inj.type, "FRAGMENT")) {
                    content = processContent(content, inj);
                }
            }

            files.put(id, content);
        }
        //GlProgram<ChunkShaderInterface> activeProgram;

        for (String id : vertexes.keySet()){
            String content = vertexes.get(id);
            String name = Identifier.withDefaultNamespace(id).getPath();

            content = addUniforms(content);
            for (Injection inj : injections) {
                if(Objects.equals(inj.type, "VERTEX")) {
                    content = processContent(content, inj);
                }
            }
            files.put(id, content);
        }

        return files;
    }
}
