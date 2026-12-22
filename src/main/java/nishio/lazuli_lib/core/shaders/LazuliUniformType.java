package nishio.lazuli_lib.core.shaders;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import org.joml.*;

import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.UnaryOperator;

public enum LazuliUniformType {
    FLOAT(Std140SizeCalculator::putFloat,
            (builder, value) -> builder.putFloat((float) value),
            0f),

    INT(Std140SizeCalculator::putInt,
            (builder, value) -> builder.putInt((int) value),
            0),

    VEC2(Std140SizeCalculator::putVec2,
            (builder, value) -> builder.putVec2((Vector2fc) value),
            new Vector2f()),

    VEC3(Std140SizeCalculator::putVec3,
            (builder, value) -> builder.putVec3((Vector3fc) value),
            new Vector3f()),

    VEC4(Std140SizeCalculator::putVec4,
            (builder, value) -> builder.putVec4((Vector4fc) value),
            new Vector4f()),

    MAT4(Std140SizeCalculator::putMat4f,
            (builder, value) -> builder.putMat4f((Matrix4fc) value),
            new Matrix4f());

    private final UnaryOperator<Std140SizeCalculator> calculator;
    private final BiFunction<Std140Builder, Object, Std140Builder> writer;
    private final Object defaultValue;

    LazuliUniformType(
            UnaryOperator<Std140SizeCalculator> calculator,
            BiFunction<Std140Builder, Object, Std140Builder> writer,
            Object defaultValue
    ) {
        this.calculator = calculator;
        this.writer = writer;
        this.defaultValue = defaultValue;
    }

    public Std140SizeCalculator calculate(Std140SizeCalculator builder) {
        return calculator.apply(builder);
    }

    public Std140Builder write(Std140Builder builder, Object value) {
        return writer.apply(builder, value == null ? defaultValue : value);
    }

    public Object defaultValue() {
        return defaultValue;
    }
}