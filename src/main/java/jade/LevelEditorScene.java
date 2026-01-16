package jade;

import components.FontRenderer;
import components.SpriteRenderer;
import org.joml.Vector2f;
import org.lwjgl.BufferUtils;
import render.Shader;
import render.Texture;
import util.Time;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL20C.*;
import static org.lwjgl.opengl.GL30C.*;

public class LevelEditorScene extends Scene{

    private int vertexID, fragmentID, shaderProgram;

    private float [] vertexArray = {
            //position           //color
             100.5f, 0.5f,  0.0f,       1.0f, 0.0f, 0.0f, 1.0f,    1, 1, // Bottom right 0
            0.5f,  100.5f,  0.0f,       0.0f, 1.0f, 0.0f, 1.0f,    0, 0, //top left 1
             100.5f,  100.5f,  0.0f,    0.0f, 0.0f, 1.0f, 1.0f,    1, 0, //top right 2
            0.5f, 0.5f,  0.0f,          1.0f, 1.0f, 0.0f, 1.0f,    0, 1 //bottom left 3

    };

    //IMPORTANT: MUST BE IN COUNTER-CLOCK WISE ORDER
    private int [] elementArray = {
            /*
                   *           *


                  *            *
             */
            2,1,0, // Top Right Trianngle
            0,1,3  // bottom left triangle

    };


    private int vaoID, vboID, eboID;

    private Shader defaultShader;
    private Texture testTexture;

    GameObject testObj;
    private boolean firstTime = false;

    public LevelEditorScene(){

    }

    @Override
    public void init(){
        System.out.println("Creating 'test object'");
        this.testObj = new GameObject("test object");
        this.testObj.addComponent(new SpriteRenderer());
        this.testObj.addComponent(new FontRenderer());
        this.addGameObjectToScene(this.testObj);


        this.camera = new Camera(new Vector2f());
        defaultShader = new Shader("assets/shaders/default.glsl");
        defaultShader.compile();
        this.testTexture = new Texture("assets/images/testImage.png");

        //Generate VAO, VBO, and EBO buffer objects, and send to GPU
        vaoID = glGenVertexArrays();
        glBindVertexArray(vaoID);


        //Create a float buffer of vertices
        FloatBuffer vertexBuffer = BufferUtils.createFloatBuffer(vertexArray.length);
        vertexBuffer.put(vertexArray).flip();

        //Create VBO upload the vertex buffer
        vboID = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboID);
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);

        //Create the indices and upload
        IntBuffer elementBuffer = BufferUtils.createIntBuffer(elementArray.length);
        elementBuffer.put(elementArray).flip();


        eboID = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboID);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, elementBuffer, GL_STATIC_DRAW);


        //Add the vertex attribute pointer
        int positionSize = 3;
        int colorSize = 4;
        int uvSize = 2;
        int vertexSizeBytes = (positionSize + colorSize + uvSize) * Float.BYTES;
       glVertexAttribPointer(0, positionSize, GL_FLOAT, false, vertexSizeBytes, 0);
       glEnableVertexAttribArray(0);

       glVertexAttribPointer(1, colorSize, GL_FLOAT, false, vertexSizeBytes, positionSize * Float.BYTES);
       glEnableVertexAttribArray(1);

       glVertexAttribPointer(2, uvSize, GL_FLOAT, false, vertexSizeBytes, (positionSize + colorSize) * Float.BYTES);
       glEnableVertexAttribArray(2);
    }

    @Override
    public void update(float dt) {
        camera.position.x -= dt * 50.0f;
         defaultShader.use();

         //Upload Texture to shader
          defaultShader.uploadTexture("TEX_SAMPLER", 0);
          glActiveTexture(GL_TEXTURE0);
          testTexture.bind();

         defaultShader.uploadMAT4f("uProjection", camera.getProjectoinMatrix());
         defaultShader.uploadMAT4f("uView", camera.getViewMatrix());
         defaultShader.uploadFloat("uTime", Time.getTime());

        //Bind the VAO that we're using
        glBindVertexArray(vaoID);

        //Enable the vertex attribute pointers
        glEnableVertexAttribArray(0);
        glEnableVertexAttribArray(1);

        glDrawElements(GL_TRIANGLES, elementArray.length, GL_UNSIGNED_INT, 0);

       glDisableVertexAttribArray(0);
       glDisableVertexAttribArray(1);

       glBindVertexArray(0);

       defaultShader.detcah();

       if(!firstTime){
           System.out.println("Creating gameObject");
       GameObject go = new GameObject("Game Test 2");
       go.addComponent(new SpriteRenderer());
       this.addGameObjectToScene(go);
       firstTime = true;
       }

       for (GameObject go : this.gameObjects){
           go.update(dt);
       }

    }
}
