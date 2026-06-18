package comp3170.ass3;

import static org.lwjgl.opengl.GL41.*;
import static org.lwjgl.opengl.GL11.GL_BACK;
import static org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_CULL_FACE;
import static org.lwjgl.opengl.GL11.glClear;
import static org.lwjgl.opengl.GL11.glClearColor;
import static org.lwjgl.opengl.GL11.glCullFace;
import static org.lwjgl.opengl.GL11.glEnable;

import java.io.File;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import comp3170.IWindowListener;
import comp3170.InputManager;
import comp3170.OpenGLException;
import comp3170.ShaderLibrary;
import comp3170.TextureLibrary;
import comp3170.Window;
import comp3170.ass3.cameras.Camera;
import comp3170.ass3.sceneobjects.Scene;

public class Assignment3 implements IWindowListener {

	private static final File SHADER_DIRS = new File("src/comp3170/ass3/shaders");
	private static final File TEXTURE_DIR = new File("src/comp3170/ass3/textures");
	private Window window;
	private int screenWidth = 1000;
	private int screenHeight = 1000;
	private Scene scene;
	private InputManager input;
	private long oldTime;
	private static final Vector4f DAY_COLOR = new Vector4f(0.529f,0.808f,0.922f,1.0f); //skyblue
	private static final Vector4f NIGHT_COLOR = new Vector4f(0.0f,0.0f,0.0f,1.0f);
	private Vector4f skyColor;
	private Boolean isDay;
	public Assignment3() throws OpenGLException {
		window = new Window("Assignment 3", screenWidth, screenHeight, this);
		window.setSamples(4);
		window.run();
	}
	
	@Override
	public void init() {
		glEnable(GL_MULTISAMPLE);
		glEnable(GL_CULL_FACE);
		new ShaderLibrary(SHADER_DIRS);
		new TextureLibrary(TEXTURE_DIR);

		// set up scene
		scene = new Scene();

		// initialise oldTime
		input = new InputManager(window);
		oldTime = System.currentTimeMillis();
		skyColor = DAY_COLOR;
	}

	private void update() {
		long time = System.currentTimeMillis();
		float deltaTime = (time - oldTime) / 1000f;
		oldTime = time;
		scene.update(deltaTime, input);
		isDay = scene.getDayCycle();
		if(isDay) {
			skyColor = DAY_COLOR;
		}
		else {
			skyColor = NIGHT_COLOR;
		}
		// Clear keysPressed flags at end of frame
		input.clear();
	}

	private Matrix4f viewMatrix = new Matrix4f();
	private Matrix4f projectionMatrix = new Matrix4f();
	private Matrix4f mvpMatrix = new Matrix4f();

	@Override
	public void draw() {
		update();
		glClearColor(skyColor.x,skyColor.y,skyColor.z,skyColor.w);
		glClear(GL_COLOR_BUFFER_BIT);
		glCullFace(GL_BACK);
		
		glClearDepth(1);
		glClear(GL_DEPTH_BUFFER_BIT);

		Camera camera = scene.getCamera();
		camera.getViewMatrix(viewMatrix);
		camera.getProjectionMatrix(projectionMatrix);

		mvpMatrix.set(projectionMatrix).mul(viewMatrix);
		scene.draw(mvpMatrix);	// Opaque
	}

	@Override
	public void resize(int width, int height) {
		// TODO Auto-generated method stub
		screenWidth = width;
		screenHeight = height;
		glViewport(0,0,screenWidth,screenHeight);
	}

	@Override
	public void close() {
		// TODO Auto-generated method stub		
	}
	
	public static void main(String[] args) throws OpenGLException {
		new Assignment3();
	}
}
