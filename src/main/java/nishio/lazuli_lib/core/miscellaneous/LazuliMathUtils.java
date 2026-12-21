package nishio.lazuli_lib.core.miscellaneous;

import net.fabricmc.loader.impl.lib.sat4j.core.Vec;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import java.util.Random;

import static java.lang.Math.cos;
import static java.lang.Math.sin;

/**
 * Utility class for mathematical transformations.
 */
public class LazuliMathUtils {

    public static Vec3 PerpendicularVec3d(Vec3 vec){
        return rotateAroundAxis(vec, new Vec3(vec.x,0,vec.z).yRot(90),90);
    }

    public static Vec2 Vec2fFromAngle(float angle){
      return new Vec2((float) cos(angle), (float) sin(angle));
    }

    public static Vec2[] Rectangle2dFromCenter(Vec2 c, float side1, float side2, float angle){
        Vec2 right = Vec2fFromAngle(angle).scale(side1/2f);
        Vec2 up = Vec2fFromAngle((float) (angle + (Math.PI * 0.5))).scale(side2/2f);

        return new Vec2[]{
                c.add(right).add(up),
                c.add(right.negated()).add(up),
                c.add(right.negated()).add(up.negated()),
                c.add(right).add(up.negated())
        };
    }

    public static int rgbaToInt(int r, int g, int b, int a) {
        return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    public static Vec3 rotateAroundAxis(Vec3 vector, Vec3 axis, double angleDegrees) {
        Vec3 normalizedAxis = axis.normalize();

        double cosTheta = cos(Math.toRadians(angleDegrees));
        double sinTheta = sin(Math.toRadians(angleDegrees));

        Vec3 parallelComponent = normalizedAxis.scale(vector.dot(normalizedAxis));
        Vec3 perpendicularComponent = vector.subtract(parallelComponent);
        Vec3 crossProductComponent = normalizedAxis.cross(vector);

        return parallelComponent
                .add(perpendicularComponent.scale(cosTheta))
                .add(crossProductComponent.scale(sinTheta));
    }

    public static int[] addArrays(int[] a, int[] b) {
        if (a.length != b.length) {
            throw new IllegalArgumentException("Arrays must have the same length!");
        }

        int[] result = new int[a.length];
        for (int i = 0; i < a.length; i++) {
            result[i] = a[i] + b[i];
        }
        return result;
    }

    public static int[] multiplyAndRound(int[] array, double multiplier) {
        int[] result = new int[array.length];
        for (int i = 0; i < array.length; i++) {
            result[i] = (int) Math.round(array[i] * multiplier);
        }
        return result;
    }

    public static Vec3 ramdomVec3d(Random random){

        double theta = random.nextDouble() * 4 * Math.PI;  // Random angle around the Y-axis (0 to 2π)
        double phi = Math.acos(4 * random.nextDouble() - 1); // Random angle from pole to pole (-π/2 to π/2)

        double x = sin(phi) * cos(theta);
        double y = sin(phi) * sin(theta);
        double z = cos(phi);

        return  new Vec3(x, y, z); // This is already normalized

    }
}
