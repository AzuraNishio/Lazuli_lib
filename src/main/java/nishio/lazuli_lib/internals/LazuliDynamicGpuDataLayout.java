package nishio.lazuli_lib.internals;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import net.minecraft.client.renderer.DynamicGpuDataStorage;
import nishio.lazuli_lib.core.shaders.LazuliUniformType;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record LazuliDynamicGpuDataLayout (Map<String, LazuliUniformType> uniforms, List<String> uniform_order) {
    public static LazuliDynamicGpuDataLayout empty(){
        return new LazuliDynamicGpuDataLayout(new HashMap<>(), new ArrayList<>());
    }
    public void addUniform(String name, LazuliUniformType type){
        this.uniforms.put(name, type);
        this.uniform_order.add(name);
    }

    public LazuliDynamicGpuData buildPacket(Map<String, Object> data){
        return new LazuliDynamicGpuData(uniforms, uniform_order, data);
    }

    public int size() {
        var calculator = new Std140SizeCalculator();
        for (String name : this.uniform_order){
            calculator = this.uniforms.get(name).calculate(calculator);
        }
        return calculator.get();
    }

    public record LazuliDynamicGpuData (Map<String, LazuliUniformType> uniforms, List<String> uniform_order, Map<String, Object> data) implements DynamicGpuDataStorage.DynamicGpuData {
        @Override
        public void write(ByteBuffer byteBuffer) {
            var builder = Std140Builder.intoBuffer(byteBuffer);
            for (String name : this.uniform_order) {
                LazuliUniformType u = this.uniforms.get(name);
                Object value = data.getOrDefault(name, u.defaultValue());
                u.write(builder, value);
            }
        }
    }
}
