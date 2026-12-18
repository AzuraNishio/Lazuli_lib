package nishio.lazuli_lib.internals.native_renderer_bridge;

import org.lwjgl.opengl.GL20;

import java.io.IOException;

public class GLShaderProgram implements NativeShaderProgram{
    boolean ready = false;
    String fragment_code;
    String vertex_code;

    int programId;

    public GLShaderProgram() { }

    public void load(String fragment_code, String vertex_code) throws LazuliShaderError {

        // If shader is loaded and equal, them ignore load
        if (this.isReady() && fragment_code.equals(this.fragment_code) && vertex_code.equals(this.vertex_code)) { return; }

        // If anything is loaded at all, them clear
        this.close();

        this.fragment_code = fragment_code;
        this.vertex_code   = vertex_code;

        int vertexShader=0, fragmentShader=0;
        try {
            vertexShader   = compile(GL20.GL_VERTEX_SHADER  , vertex_code);
            fragmentShader = compile(GL20.GL_FRAGMENT_SHADER, fragment_code);

            programId = GL20.glCreateProgram();
            GL20.glAttachShader(programId,vertexShader); GL20.glAttachShader(programId,fragmentShader); GL20.glLinkProgram(programId);

            if(GL20.glGetProgrami(programId,GL20.GL_LINK_STATUS) == 0) throw new LazuliShaderError(GL20.glGetProgramInfoLog(programId));

            this.ready = true;

        } catch (IOException | LazuliShaderError e) {
            this.close();
            throw new LazuliShaderError(e);
        } finally { // Cleanup
            if(vertexShader != 0) GL20.glDeleteShader(vertexShader);
            if(fragmentShader != 0) GL20.glDeleteShader(fragmentShader);
        }
    }

    private static int compile(int type,String text) throws IOException {
        int s= GL20.glCreateShader(type);
        GL20.glShaderSource(s,text); GL20.glCompileShader(s);
        if(GL20.glGetShaderi(s,GL20.GL_COMPILE_STATUS)!=0) return s;
        String log=GL20.glGetShaderInfoLog(s); GL20.glDeleteShader(s); throw new IOException(log);
    }

    public boolean isReady(){
        return ready;
    }

    public void close(){
        if(programId !=0) GL20.glDeleteProgram(programId);
        this.ready = false;
        this.fragment_code = null;
        this.vertex_code   = null;
    }



}
