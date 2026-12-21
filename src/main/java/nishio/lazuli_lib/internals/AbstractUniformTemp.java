package nishio.lazuli_lib.internals;

import com.mojang.blaze3d.pipeline.RenderPipeline;

public class AbstractUniformTemp {
    public static AbstractUniformTemp getFromProgram(RenderPipeline program, String name) {
        return new AbstractUniformTemp();
    }

    public void set(float[] v) {
    }

    public void set(Float v) {
    }

    public void set(Integer v) {
    }

    public void set(float x, float y) {
    }

    public void setMat2x2(float x, float y, float z, float w) {
    }

    public void set(float x, float y, float z) {
    }
}
