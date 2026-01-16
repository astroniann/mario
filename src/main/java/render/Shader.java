package render;

import org.joml.*;
import org.lwjgl.BufferUtils;

import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.lwjgl.opengl.GL11C.GL_FALSE;
import static org.lwjgl.opengl.GL20C.*;

public class Shader {

    private int shaderProgramID;
    private boolean beingUsed = false;

    private String vertexSource;
    private String fragmentSource;
    private String filepath;

    public Shader(String filepath){
          this.filepath = filepath;
          try{
              String source = new String(Files.readAllBytes(Paths.get(filepath)));
              String[] splitString = source.split("(#type)( )+([a-zA-Z]+)");
              //Find the first pattern after #type'pattern'
              int index = source.indexOf("#type") + 6;
              int eol   = source.indexOf("\r\n", index);
              String firstPattern = source.substring(index, eol).trim();

              //FInd the second pattern after #type'pattern'
              index = source.indexOf("#type", eol) + 6;
              eol = source.indexOf("\r\n", index);
              String secondPattern = source.substring(index, eol).trim();

              if (firstPattern.equals("vertex")){
                  vertexSource = splitString[1];
              } else if (firstPattern.equals("fragment")){
                  fragmentSource = splitString[1];
              } else{
                  throw new IOException("Unexpected token '" +firstPattern + "'");
              }

              if (secondPattern.equals("vertex")){
                  vertexSource = splitString[2];
              } else if (secondPattern.equals("fragment")){
                  fragmentSource = splitString[2];
              } else{
                  throw new IOException("Unexpected token '" +secondPattern + "'");
              }
          } catch(IOException e){
              e.printStackTrace();
              assert false: "Error Could not open file for shader: '" + filepath + "'";
          }

          System.out.println(vertexSource);
          System.out.println(fragmentSource);
    }


    public void compile(){

        //Complile and link the Shader


         int vertexID, fragmentID;
        //First load and Compile the vertex shader
        vertexID = glCreateShader(GL_VERTEX_SHADER);
        //Pass the shader
        glShaderSource(vertexID, vertexSource);
        glCompileShader(vertexID);

        //Check for compilation error
        int success = glGetShaderi(vertexID, GL_COMPILE_STATUS);
        if(success == GL_FALSE){
            int len = glGetShaderi(vertexID, GL_INFO_LOG_LENGTH);
            System.out.println("Error: '" + filepath + "' \n\tVertex shader compilation failed");
            System.out.println(glGetShaderInfoLog(vertexID, len));
            assert false: "";
        }

        //First load and Compile the fragment shader
        fragmentID = glCreateShader(GL_FRAGMENT_SHADER);
        //Pass the shader
        glShaderSource(fragmentID, fragmentSource);
        glCompileShader(fragmentID);

        //Check for compilation error
        success = glGetShaderi(fragmentID, GL_COMPILE_STATUS);
        if(success == GL_FALSE){
            int len = glGetShaderi(fragmentID, GL_INFO_LOG_LENGTH);
            System.out.println("Error: '" + filepath + "' \n\tFragment shader compilation failed");
            System.out.println(glGetShaderInfoLog(fragmentID, len));
            assert false: "";
        }

        //Link shaders and check the error
        shaderProgramID = glCreateProgram();
        glAttachShader(shaderProgramID, vertexID);
        glAttachShader(shaderProgramID, fragmentID);
        glLinkProgram(shaderProgramID);

        //Check for liking errors
        success = glGetProgrami(shaderProgramID, GL_LINK_STATUS);
        if(success == GL_FALSE){
            int len = glGetShaderi(shaderProgramID, GL_INFO_LOG_LENGTH);
            System.out.println("Error: '" +filepath + "' \n\tLinking of the shaders failed.");
            System.out.println(glGetProgramInfoLog(shaderProgramID, len));
            assert false: "";
        }


    }

    public void use() {
        if (!beingUsed) {
            //Bind shader program
            glUseProgram(shaderProgramID);
            beingUsed = true;
            }
        }

        public void detcah () {
            glUseProgram(0);
            beingUsed = false;

        }

        public void uploadMAT4f (String varName, Matrix4f mat4){
            int varlocation = glGetUniformLocation(shaderProgramID, varName);
            use();
            FloatBuffer matBuffer = BufferUtils.createFloatBuffer(16);
            mat4.get(matBuffer);
            glUniformMatrix4fv(varlocation, false, matBuffer);

        }

    public void uploadMAT3f (String varName, Matrix3f mat3){
        int varlocation = glGetUniformLocation(shaderProgramID, varName);
        use();
        FloatBuffer matBuffer = BufferUtils.createFloatBuffer(9);
        mat3.get(matBuffer);
        glUniformMatrix3fv(varlocation, false, matBuffer);

    }

        public void uploadVec4f(String varName, Vector4f vec){
             int varlocation = glGetUniformLocation(shaderProgramID, varName);
             use();
             glUniform4f(varlocation, vec.x, vec.y, vec.z, vec.w);
        }

    public void uploadVec3f(String varName, Vector3f vec){
        int varlocation = glGetUniformLocation(shaderProgramID, varName);
        use();
        glUniform3f(varlocation, vec.x, vec.y, vec.z);
    }

    public void uploadVec2f(String varName, Vector2f vec){
        int varlocation = glGetUniformLocation(shaderProgramID, varName);
        use();
        glUniform2f(varlocation, vec.x, vec.y);
    }

        public void uploadFloat(String varName, float val){
         int varlocation = glGetUniformLocation(shaderProgramID, varName);
         use();
         glUniform1f(varlocation, val);
        }

        public void uploadInt(String varName, int val){
            int varlocation = glGetUniformLocation(shaderProgramID, varName);
            use();
            glUniform1i(varlocation, val);
        }

       public void uploadTexture(String varName, int slot){
           int varlocation = glGetUniformLocation(shaderProgramID, varName);
           use();
           glUniform1i(varlocation, slot);
       }



}
