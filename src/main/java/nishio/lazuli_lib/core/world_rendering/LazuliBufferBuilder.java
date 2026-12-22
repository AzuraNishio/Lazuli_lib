package nishio.lazuli_lib.core.world_rendering;
/** High level wrapper around BufferBuilder. */

import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import nishio.lazuli_lib.core.shaders.LazuliShader;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class LazuliBufferBuilder {
    private final PrimitiveTopology drawMode;
    private final VertexFormat vertexFormat;
    final LazuliShader shader;
    private VertexConsumer buffer = null;
    private Transform3D renderSpace;
    private final boolean useCamera;
    private Camera camera = null;
    private float lastR = 1.0f, lastG = 1.0f, lastB = 1.0f, lastA = 1.0f;
    private float lastU = 0f, lastV = 0f;
    private int lastLight = 0;
    private int lastOverlay = 0;
    private float lastNormalX = 0.0f, lastNormalY = 1.0f, lastNormalZ = 0.0f;
    private final float clampDist = 500;
    private boolean isEmpty = true;
    private boolean uvSet = false;
    private int vertexCount = 0;
    private float overrideR = -1, overrideG = -1, overrideB = -1, overrideA = -1;
    private float overrideU = -1, overrideV = -1;
    private Matrix4fc matrix;

    //===========================================[Bunch of overloaded builder methods]===========================================

    public LazuliBufferBuilder(PrimitiveTopology drawMode, VertexFormat vertexFormat, Transform3D renderSpace, Camera camera, Matrix4fc matrix, LazuliShader shader) {
        this.renderSpace = renderSpace;
        this.useCamera = true;
        this.camera = camera;
        this.matrix = matrix;
        this.drawMode = drawMode;
        this.vertexFormat = vertexFormat;
        buffer = LapisRenderer.getVertexConsumer(drawMode, vertexFormat);
        this.shader = shader;
    }

    //====================================================[Done with them :D]====================================================

    public VertexConsumer getRaw() {
        return buffer;
    }

    public void drawAndReset() {
        if (!isEmpty) {
            this.isEmpty = true;
            vertexCount = 0;
            LapisRenderer.renderCurrentBuffer(this);
            this.buffer = LapisRenderer.getVertexConsumer(drawMode, vertexFormat);
        }
    }

    public void draw(){
        if (!isEmpty) {
            this.isEmpty = true;
            vertexCount = 0;
            LapisRenderer.renderCurrentBuffer(this);
            this.buffer = null;
        }
    }

    public LazuliBufferBuilder overrideColor(float r, float g, float b, float a){
        this.overrideR = r; this.overrideG = g; this.overrideB = b; this.overrideA = a;
        return this;
    }

    public LazuliBufferBuilder overrideR(float r){
        this.overrideR = r;
        return this;
    }

    public LazuliBufferBuilder overrideG(float g){
        this.overrideG = g;
        return this;
    }

    public LazuliBufferBuilder overrideB(float b){
        this.overrideB = b;
        return this;
    }

    public LazuliBufferBuilder overrideA(float a){
        this.overrideA = a;
        return this;
    }

    public LazuliBufferBuilder clearOverrideR(){
        this.overrideR = -1;
        return this;
    }

    public LazuliBufferBuilder clearOverrideG(){
        this.overrideG = -1;
        return this;
    }

    public LazuliBufferBuilder clearOverrideB(){
        this.overrideB = -1;
        return this;
    }

    public LazuliBufferBuilder clearOverrideA(){
        this.overrideA = -1;
        return this;
    }

    public LazuliBufferBuilder clearColorOverride(){
        this.overrideR = -1; this.overrideG = -1; this.overrideB = -1; this.overrideA = -1;
        return this;
    }

    public LazuliBufferBuilder overrideUv(float u, float v){
        this.overrideU = u; this.overrideV = v;
        return this;
    }

    public LazuliBufferBuilder overrideU(float u){
        this.overrideU = u;
        return this;
    }

    public LazuliBufferBuilder overrideV(float v){
        this.overrideV = v;
        return this;
    }

    public LazuliBufferBuilder clearOverrideU(){
        this.overrideU = -1;
        return this;
    }

    public LazuliBufferBuilder clearOverrideV(){
        this.overrideV = -1;
        return this;
    }


    public LazuliBufferBuilder clearUvOverride(){
        this.overrideU = -1; this.overrideV = -1;
        return this;
    }

    public LazuliBufferBuilder vertex(double x, double y, double z) {
        return vertex(new Vec3(x, y, z));
    }

    public LazuliBufferBuilder vertex(Vec3 vec) {
        // Apply transform from render space
        Vec3 transformed = renderSpace.transformPoint(vec);
        this.isEmpty = false;

        // Subtract camera position if needed
        if (useCamera && camera != null) {
            transformed = transformed.subtract(camera.position());
        }
        if (transformed.length()>clampDist) {
            transformed = transformed.normalize().scale(clampDist+(0.002*(transformed.length()-clampDist)));
        }

        vertexCount++;

        buffer.addVertex(this.matrix, (float) transformed.x, (float) transformed.y, (float) transformed.z);
        return this;
    }


    public LazuliBufferBuilder color(float r, float g, float b, float a) {
        this.buffer.setColor(
                (int) (r * 255),
                (int) (g * 255),
                (int) (b * 255),
                (int) (a * 255)
        );
        return this;
    }

    public LazuliBufferBuilder texture(float u, float v) {
        buffer.setUv(u, v);
        lastU = u;
        lastV = v;
        return this;
    }

    public LazuliBufferBuilder overlay(int overlay) {
        buffer.setOverlay(overlay);
        lastOverlay = overlay;
        return this;
    }

    public LazuliBufferBuilder light(int light) {
        buffer.setLight(light);
        lastLight = light;
        return this;
    }

    public LazuliBufferBuilder normal(float x, float y, float z) {
        Vector3f normal = new Vector3f(x, y, z);
        normal.rotate(renderSpace.rotation);
        buffer.setNormal(normal.x, normal.y, normal.z);
        return this;
    }

    public LazuliBufferBuilder normal(double x, double y, double z) {
        normal((float) x, (float) y, (float) z);
        return this;
    }

    public LazuliBufferBuilder normal(Vec3 n) {
        Vector3f normal = n.toVector3f();
        normal.rotate(renderSpace.rotation);
        buffer.setNormal(normal.x, normal.y, normal.z);
        return this;
    }


    public LazuliBufferBuilder addVertex(LazuliVertex v) {
        Vec3 pos = v.getPos();

        assert pos != null;
        vertex(pos);

        // Color
        if (v.r != null) lastR = v.r;
        if (v.g != null) lastG = v.g;
        if (v.b != null) lastB = v.b;
        if (v.a != null) lastA = v.a;

        color(
                (overrideR == -1)? lastR : overrideR,
                (overrideG == -1)? lastG : overrideG,
                (overrideB == -1)? lastB : overrideB,
                (overrideA == -1)? lastA : overrideA
        );

        // Texture coordinates
        if (v.u != null) { lastU = v.u; uvSet = true; };
        if (v.v != null) { lastV = v.v; uvSet = true; };

        if (uvSet){
            texture(lastU, lastV);
        } else {
            texture((float) Math.floor((double) (vertexCount % 4) / 2), (float) Math.floor((double) ((vertexCount + 1) % 4) / 2));
        }

        // Light
        if (v.light != null) lastLight = v.light;
        light(lastLight);

        // Overlay
        if (v.overlay != null) lastOverlay = v.overlay;
        overlay(lastOverlay);

        // Normal
        if (v.normalX != null) lastNormalX = v.normalX;
        if (v.normalY != null) lastNormalY = v.normalY;
        if (v.normalZ != null) lastNormalZ = v.normalZ;

        normal(lastNormalX, lastNormalY, lastNormalZ);


        return this;
    }

    public void setRenderSpace(Transform3D renderSpace) {
        this.renderSpace = renderSpace;
    }

    public void setRenderSpace(Vec3 displace, Quaternionf rotate) {
        this.renderSpace = new Transform3D(displace, rotate);
    }

    public void setRenderSpace(Vec3 displace) {
        this.setRenderSpace(displace, new Quaternionf());
    }
    public void setRenderSpace(Quaternionf rotate) {
        this.setRenderSpace(Vec3.ZERO, rotate);
    }


    public Transform3D getRenderSpace() {
        return this.renderSpace;
    }

    public Camera getCamera() {
        return camera;
    }

    public void setCamera(Camera camera) {
        this.camera = camera;
    }
}