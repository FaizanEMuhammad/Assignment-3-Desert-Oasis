package comp3170.ass3.sceneobjects;

import static org.lwjgl.opengl.GL11.GL_FILL;
import static org.lwjgl.opengl.GL11.GL_LINE;
import static org.lwjgl.opengl.GL11.GL_FRONT_AND_BACK;
import static org.lwjgl.opengl.GL11.GL_TRIANGLES;
import static org.lwjgl.opengl.GL11.GL_UNSIGNED_INT;
import static org.lwjgl.opengl.GL11.glDrawElements;
import static org.lwjgl.opengl.GL11.glPolygonMode;
import static org.lwjgl.opengl.GL15.GL_ELEMENT_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.glBindBuffer;

import static org.lwjgl.opengl.GL11.GL_LINEAR;
import static org.lwjgl.opengl.GL11.GL_LINEAR_MIPMAP_LINEAR;
import static org.lwjgl.opengl.GL11.GL_REPEAT;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_2D;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_S;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_T;
import static org.lwjgl.opengl.GL11.glBindTexture;
import static org.lwjgl.opengl.GL11.glTexParameteri;
import static org.lwjgl.opengl.GL13.GL_TEXTURE0;
import static org.lwjgl.opengl.GL13.GL_TEXTURE1;
import static org.lwjgl.opengl.GL13.glActiveTexture;
import static org.lwjgl.opengl.GL30.glGenerateMipmap;
import static org.lwjgl.opengl.GL11.GL_BLEND;
import static org.lwjgl.opengl.GL11.glEnable;
import static org.lwjgl.opengl.GL11.glDisable;
import static org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA;
import static org.lwjgl.opengl.GL11.GL_SRC_ALPHA;
import static org.lwjgl.opengl.GL11.glBlendFunc;
import static org.lwjgl.opengl.GL11.GL_DEPTH_TEST;
import static org.lwjgl.opengl.GL11.GL_LESS;
import static org.lwjgl.opengl.GL11.glDepthFunc;
import static org.lwjgl.opengl.GL11.GL_LEQUAL;

import java.io.IOException;
import java.util.Vector;

import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import comp3170.GLBuffers;
import comp3170.OpenGLException;
import comp3170.SceneObject;
import comp3170.Shader;
import comp3170.ShaderLibrary;
import comp3170.TextureLibrary;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_A;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_S;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_D;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_W;

import java.io.FileNotFoundException;

import comp3170.InputManager;
import comp3170.ass3.models.Model;
import comp3170.ass3.models.Model.Mesh;

public class Car extends SceneObject {

	private static final String OBJ_FILE = "src/comp3170/ass3/models/car.obj";
	static final private String VERTEX_SHADER = "carVertex.glsl";
	static final private String FRAGMENT_SHADER = "carFragment.glsl";
	static final private String TEXTURE = "car.png";

	private static final String WHEEL_OBJ_FILE = "src/comp3170/ass3/models/wheel.obj";

	private int textureID;

	private int vertexBufferBody;
	private int indexBufferBody;
	private int uvBufferBody;
	private int nIndicesBody;

	private int vertexBufferInterior;
	private int indexBufferInterior;
	private int uvBufferInterior;
	private int nIndicesInterior;

	private int vertexBufferWidnows;
	private int indexBufferWindows;
	private int uvBufferWindows;
	private int nIndicesWindows;

	private int[] vertexBufferWheels;
	private int[] indexBufferWheels;
	private int[] uvBufferWheels;
	private int[] nIndicesWheels;
	private Vector3f[] wheelPositions;
	private float rotationAngleWheels;
	private float turnAngleWheels;

	private boolean wireFrameMode;

	private Shader shader;
	
	private float moveSpeed;
	private enum MoveGear{
		reverse,
		park,
		forwards1,
		forwards2,
		forwards3,
		forwards4
	};
	private MoveGear currentGear;

	public Car() {
		shader = ShaderLibrary.instance.compileShader(VERTEX_SHADER, FRAGMENT_SHADER);
		shader.setStrict(false); 	// disable error checking for setAttribute and setUniform;
		
		// Load the car model from the OBJ file

		Model model = null;

		try {
			model = new Model(OBJ_FILE);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}

		// Get the Body submesh

		Mesh meshBody = model.getMesh("Body");
		vertexBufferBody = GLBuffers.createBuffer(meshBody.vertices);
		indexBufferBody = GLBuffers.createIndexBuffer(meshBody.indices);
		uvBufferBody = GLBuffers.createBuffer(meshBody.uvs);
		nIndicesBody = meshBody.indices.length;

		Mesh meshInterior = model.getMesh("Interior");
		vertexBufferInterior = GLBuffers.createBuffer(meshInterior.vertices);
		indexBufferInterior = GLBuffers.createIndexBuffer(meshInterior.indices);
		uvBufferInterior = GLBuffers.createBuffer(meshInterior.uvs);
		nIndicesInterior = meshInterior.indices.length;

		Mesh meshWindows = model.getMesh("Windows");
		vertexBufferWidnows = GLBuffers.createBuffer(meshWindows.vertices);
		indexBufferWindows = GLBuffers.createIndexBuffer(meshWindows.indices);
		uvBufferWindows = GLBuffers.createBuffer(meshWindows.uvs);
		nIndicesWindows = meshWindows.indices.length;

		vertexBufferWheels = new int[4];
		indexBufferWheels = new int[4];
		uvBufferWheels = new int[4];
		nIndicesWheels = new int[4];
		rotationAngleWheels = 0;
		turnAngleWheels = 0;


		wheelPositions = new Vector3f[]{
			new Vector3f(0.62f, 0.35f, 1.3f),
			new Vector3f(-0.62f, 0.35f, 1.3f),
			new Vector3f(0.62f, 0.35f, -1.15f),
			new Vector3f(-0.62f, 0.35f, -1.15f),
		};

		Model wheelModel = null;

		try {
			wheelModel = new Model(WHEEL_OBJ_FILE);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}

		for (int i = 0; i < 4; i++) {
			Mesh wheelMesh = wheelModel.getMesh("Wheel");
			vertexBufferWheels[i] = GLBuffers.createBuffer(wheelMesh.vertices);
			indexBufferWheels[i] = GLBuffers.createIndexBuffer(wheelMesh.indices);
			uvBufferWheels[i] = GLBuffers.createBuffer(wheelMesh.uvs);
			nIndicesWheels[i] = wheelMesh.indices.length;
		}

		//Set car current moveGear to be parked
		currentGear = MoveGear.park;

		// Load the texture
		try {
			textureID = TextureLibrary.instance.loadTexture(TEXTURE);
		}
		catch (IOException e) {
 			e.printStackTrace();
 			System.exit(1);
 		} catch (OpenGLException e) {
 			// TODO Auto-generated catch block
 			e.printStackTrace();
 		}
		 glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT); 
		 glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
 
		 // Filtering
		 glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
		 glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
 
		 // MipMaps
		 glGenerateMipmap(GL_TEXTURE_2D);
		 wireFrameMode = false;
	}

	@Override
	protected void drawSelf(Matrix4f mvpMatrix, int pass) {
		shader.enable();
		shader.setUniform("u_mvpMatrix", mvpMatrix);
		
		glActiveTexture(GL_TEXTURE0); 
        glBindTexture(GL_TEXTURE_2D, textureID);
        shader.setUniform("u_Texture", 0);
		
		glEnable(GL_DEPTH_TEST);
		glDepthFunc(GL_LEQUAL);
		
		shader.setAttribute("a_position", vertexBufferBody);
		shader.setAttribute("a_texcoord", uvBufferBody);
		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, indexBufferBody);

		if(wireFrameMode) {
			glPolygonMode(GL_FRONT_AND_BACK, GL_LINE);
		}
		else {
			glPolygonMode(GL_FRONT_AND_BACK, GL_FILL);
		}
		glDrawElements(GL_TRIANGLES, nIndicesBody, GL_UNSIGNED_INT, 0);
		
		shader.setAttribute("a_position", vertexBufferInterior);
		shader.setAttribute("a_texcoord", uvBufferInterior);
		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, indexBufferInterior);
		
		glDrawElements(GL_TRIANGLES, nIndicesInterior, GL_UNSIGNED_INT, 0);
		
		glEnable(GL_BLEND);
		glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
		shader.setAttribute("a_position", vertexBufferWidnows);
		shader.setAttribute("a_texcoord", uvBufferWindows);
		shader.setUniform("u_alpha", 0.5f);
		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, indexBufferWindows);
		
		glDrawElements(GL_TRIANGLES, nIndicesWindows, GL_UNSIGNED_INT, 0);
		glDisable(GL_BLEND);
		for (int i = 0; i < 4; i++) {
			Matrix4f wheelMatrix = new Matrix4f().translate(wheelPositions[i]);

			if(i % 2 == 0) {
				wheelMatrix.rotateY((float) Math.toRadians(180));
			}
			if(i == 0 || i == 1) {
				wheelMatrix.rotateY((float) Math.toRadians(turnAngleWheels));
			}

			Matrix4f wheelRotationMatrix = new Matrix4f().rotateX((float) Math.toRadians(rotationAngleWheels));
			Matrix4f wheelMvpMatrix = new Matrix4f(mvpMatrix).mul(wheelMatrix).mul(wheelRotationMatrix);
			shader.setUniform("u_mvpMatrix", wheelMvpMatrix);
			drawWheel(i);
		}
		glDisable(GL_DEPTH_TEST);
		
		//set the position of the wheels
	}

	private void drawWheel(int i){
		shader.setAttribute("a_position", vertexBufferWheels[i]);
		shader.setAttribute("a_texcoord", uvBufferWheels[i]);
		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, indexBufferWheels[i]);
		shader.setUniform("u_alpha", 1.0f);
		if(wireFrameMode) {
			glPolygonMode(GL_FRONT_AND_BACK, GL_LINE);
		}
		else {
			glPolygonMode(GL_FRONT_AND_BACK, GL_FILL);
		}
		glDrawElements(GL_TRIANGLES, nIndicesWheels[i], GL_UNSIGNED_INT, 0);
	}
	
	public void toggleWireFrameMode() {
		wireFrameMode = !wireFrameMode;
	}

	final static float ROTATION_SPEED = 2.0f;
	final static float REVERSE_SPEED = -2.5f;
	final static float FOWARD_SPEED_1 = 2.5f;
	final static float FOWARD_SPEED_2 = 5.0f;
	final static float FOWARD_SPEED_3 = 7.5f;
	final static float FOWARD_SPEED_4 = 10.0f;
	
	public void update(float deltaTime,InputManager input) {
		//Finite state machine for car speed level 
		switch(currentGear) {
			case reverse:
				if(input.wasKeyPressed(GLFW_KEY_W)) {
					currentGear = MoveGear.park;
				}
				moveSpeed = REVERSE_SPEED;
			break;
			case park: //staionary
				if(input.wasKeyPressed(GLFW_KEY_W)) {
					currentGear = MoveGear.forwards1;
				}
				if(input.wasKeyPressed(GLFW_KEY_S)) {
					currentGear = MoveGear.reverse;
				}
				moveSpeed = 0;
			break;
			case forwards1: //speed level 1
				if(input.wasKeyPressed(GLFW_KEY_W)) {
					currentGear = MoveGear.forwards2;
				}
				if(input.wasKeyPressed(GLFW_KEY_S)) {
					currentGear = MoveGear.park;
				}
				moveSpeed = FOWARD_SPEED_1;
			break;
			case forwards2: //speed level 2
				if(input.wasKeyPressed(GLFW_KEY_W)) {
					currentGear = MoveGear.forwards3;
				}
				if(input.wasKeyPressed(GLFW_KEY_S)) {
					currentGear = MoveGear.forwards1;
				}
				moveSpeed = FOWARD_SPEED_2;
			break;
			case forwards3: //speed level 3
				if(input.wasKeyPressed(GLFW_KEY_W)) {
					currentGear = MoveGear.forwards4;
				}
				if(input.wasKeyPressed(GLFW_KEY_S)) {
					currentGear = MoveGear.forwards2;
				}
				moveSpeed = FOWARD_SPEED_3;
			break;
			case forwards4: //speed level 4
				if(input.wasKeyPressed(GLFW_KEY_S)) {
					currentGear = MoveGear.forwards3;
				}
				moveSpeed = FOWARD_SPEED_4;
			break;
			default:
				currentGear = MoveGear.park;
			break;
		}
		//Car Steering
		if (input.isKeyDown(GLFW_KEY_A)) {
			this.getMatrix().rotateY(ROTATION_SPEED*deltaTime);
			turnAngleWheels = 45f;
		}
		else if (input.isKeyDown(GLFW_KEY_D)) {
			this.getMatrix().rotateY(-ROTATION_SPEED*deltaTime);
			turnAngleWheels = -45f;
		}
		else {
			turnAngleWheels = 0;
		}
		float distance = moveSpeed * deltaTime;
		this.getMatrix().translate(0,0,distance);
		float rotationWheels= moveSpeed * deltaTime * 40.0f;
		rotationAngleWheels += rotationWheels;
		
	}

}
