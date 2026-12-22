package nishio.lazuli_lib.internals.resources;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.PackRepository;
import nishio.lazuli_lib.internals.LazuliLog;
import nishio.lazuli_lib.internals.LazuliShaderTop;
import nishio.lazuli_lib.internals.compat.LazuliSodiumResourcePackCompat;
import nishio.lazuli_lib.internals.stuff.LazuliFiles;
import nishio.lazuli_lib.internals.warp.LazuliWarpManager;
import org.apache.commons.io.FileUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

import static net.fabricmc.fabric.impl.resource.pack.ModPackResourcesUtil.GSON;


public class LazuliResourceGenerator {

    private static final List<LazuliShaderTop<?>> shaders = new ArrayList<>();
    private static final Map<String, String> files = new HashMap<>();

    private static void copyResourceToGenerated(Identifier id, String pathString, String extension, Path lazuliGen){
        String path = "assets/".concat(id.getNamespace()).concat(pathString).concat(id.getPath()).concat(extension);

        // Get stream to the file, either from dev env file, or from game assets
        InputStream stream = null;
        if (FabricLoader.getInstance().isDevelopmentEnvironment()){
            stream = LazuliFiles.getFromDevEnv(path).orElse(null);
        }

        if (stream == null) {
            stream = Thread.currentThread().getContextClassLoader().getResourceAsStream(path);
        }

        // Write the files to generated
        try (var reader = new BufferedReader(new InputStreamReader(stream))) {
            String content = reader.lines().collect(Collectors.joining("\n"));
            FileUtils.createParentDirectories(lazuliGen.resolve(path).toFile());

            LazuliFiles.writeString(lazuliGen.resolve(path), content);

        } catch (IOException e) {
            LazuliLog.Shaders.error("Failed to copy file %s".formatted(id.toString()));
            e.printStackTrace();
        }
    }

    public static void generateShaderFiles(Path lazuliGen){
        Set<Identifier> alreadyMovedFragment = new HashSet<>();
        Set<Identifier> alreadyMovedVertex = new HashSet<>();
        for (LazuliShaderTop<?> shader : shaders){
            if(shader.doFastReloading) {
                // Copy .fsh file
                if (!alreadyMovedFragment.contains(shader.fragmentId) && !(shader.fragmentId.getNamespace() == "minecraft" || shader.fragmentId.getNamespace() == "lazuli_lib")) {
                    copyResourceToGenerated(shader.fragmentId, shader.basePath(), ".fsh", lazuliGen);
                    alreadyMovedFragment.add(shader.fragmentId);
                }

                // Copy .vsh file
                if (!alreadyMovedVertex.contains(shader.vertexId) && !(shader.vertexId.getNamespace() == "minecraft" || shader.vertexId.getNamespace() == "lazuli_lib")) {
                    copyResourceToGenerated(shader.vertexId, shader.basePath(), ".vsh", lazuliGen);
                    alreadyMovedVertex.add(shader.vertexId);
                }
            }

            shader.minecraftRegister();

        }
    }
    public static void reload(){ //Regenerate everything if needed
        gen();
        for (LazuliShaderTop<?> s : shaders){
            s.reload(Minecraft.getInstance().getResourceManager());
        }
        Minecraft.getInstance().delayTextureReload();
        Minecraft.getInstance().gui.setOverlay(null);
//        if (RenderSystem.currentPipelineCache != null){
//            RenderSystem.currentPipelineCache.clear();
//        }
        Minecraft.getInstance().player.sendOverlayMessage(Component.nullToEmpty("§d Reloaded shaders!"));
    }
    public static void initialize(){ //Register the new resources supplier
        var loader = FabricLoader.getInstance();

        Path projectRoot = FabricLoader.getInstance().getGameDir();
        Path lazuli_gen_path = projectRoot.resolve("lazuli_gen/");
        try {
            FileUtils.delete(lazuli_gen_path.toFile());
            Files.createDirectory(lazuli_gen_path);
            createMetadataAndLogo(lazuli_gen_path);
        } catch (IOException ignored) { }

        PackRepository manager = Minecraft.getInstance().getResourcePackRepository();

        manager.sources.add(new LazuliResourcePackProvider(lazuli_gen_path));
    }

    public static void registerShader(LazuliShaderTop s){
        shaders.add(s);
    }


    public static void gen(){
        Path lazuli_gen_path = FabricLoader.getInstance().getGameDir().resolve("lazuli_gen/");
        try {
            // Clear and setup lazuli_gen folder
            FileUtils.deleteDirectory(lazuli_gen_path.toFile());
            createMetadataAndLogo(lazuli_gen_path);

            // Generate files
            LazuliWarpManager.generate();
            LazuliWarpManager.WriteWarpShaders(lazuli_gen_path);
            generateShaderFiles(lazuli_gen_path);


        } catch (IOException ignored) {}
    }

    static private void createMetadataAndLogo(Path path) throws IOException {
        Path metaPath = path.resolve("pack.mcmeta");

        JsonObject meta = new JsonObject();
        JsonObject packmetadata = new JsonObject();
        packmetadata.addProperty("pack_format", 15);
        packmetadata.addProperty("description", "Lazuli resources uwu");
        meta.add("pack", packmetadata);

        Files.createDirectories(metaPath.getParent());
        Files.writeString(metaPath, GSON.toJson(meta));

        Path logoPath = path.resolve("pack.png");

        try (var logoStream = LazuliResourceGenerator.class.getResourceAsStream("/assets/lazuli_lib/icon.png")) {
            if (logoStream != null) {
                Files.copy(logoStream, logoPath, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

}
