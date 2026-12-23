package nishio.lazuli_lib.internals;

import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;

public class LazuliShaderCompileError extends LazuliShaderException {
    public Identifier shaderId;
    public String shaderCompileLog;
    public Path shaderFileLocation;

    public LazuliShaderCompileError(String shaderCompileLog, @Nullable Path shaderFileLocation, Identifier shaderId) {
        this.shaderCompileLog = shaderCompileLog;
        this.shaderFileLocation = shaderFileLocation;
        this.shaderId = shaderId;
        super("Failed to compile shader %s! %s".formatted((shaderFileLocation != null)? shaderFileLocation.toUri().toString() : shaderId.toString(), shaderCompileLog));
    }




}
