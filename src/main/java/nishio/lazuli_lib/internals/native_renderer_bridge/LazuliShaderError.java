package nishio.lazuli_lib.internals.native_renderer_bridge;

public class LazuliShaderError extends RuntimeException {
    public LazuliShaderError(String message) {
        super(message);
    }
    public LazuliShaderError(Throwable throwable) {
        super(throwable);
    }
    public LazuliShaderError(RuntimeException exception) {
        super(exception);
    }
}
