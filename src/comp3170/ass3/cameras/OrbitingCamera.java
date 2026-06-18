package comp3170.ass3.cameras;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_UP;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_O;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_L;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import static comp3170.Math.TAU;
import comp3170.InputManager;
import comp3170.SceneObject;

public class OrbitingCamera extends SceneObject implements Camera {
	private float near = 1.0f;
	private float far = 2000.0f;
	private float fovy = TAU/6;
	private float aspect = 1.0f;
	private float distance = 10.0f;
	private Matrix4f modelMatrix;
	private Vector3f angle;
	
	public OrbitingCamera() {
		modelMatrix = new Matrix4f();
		angle = new Vector3f(0,0,0);
	}

	@Override
	public Matrix4f getViewMatrix(Matrix4f dest) {
		this.getModelToWorldMatrix(modelMatrix);
		return modelMatrix.invert(dest).normalize3x3();
	}

	@Override
	public Matrix4f getProjectionMatrix(Matrix4f dest) {
		return dest.setPerspective(fovy, aspect, near, far);
	}
	
	final static float ROTATION_SPEED = TAU / 4;
	final static float MOVEMENT_SPEED = 1;
	final static float ZOOM_SPEED = TAU/12;
	
	@Override
	public void update(float deltaTime, InputManager input) {
		//Control Camera Rotation
		if (input.isKeyDown(GLFW_KEY_UP)) {
			angle.x -= ROTATION_SPEED * deltaTime;
		}
		if (input.isKeyDown(GLFW_KEY_DOWN)) {
			angle.x += ROTATION_SPEED * deltaTime;
		}
		if (input.isKeyDown(GLFW_KEY_LEFT)) {
			angle.y -= ROTATION_SPEED * deltaTime;
		}
		if (input.isKeyDown(GLFW_KEY_RIGHT)) {
			angle.y += ROTATION_SPEED * deltaTime;
		}
		//Control Camera fovy
		if (input.isKeyDown(GLFW_KEY_L)) {
			fovy += ZOOM_SPEED * deltaTime;
		}
		if (input.isKeyDown(GLFW_KEY_O)) {
			fovy -= ZOOM_SPEED * deltaTime;
		}
		getMatrix().identity();
		getMatrix().rotateY(angle.y);	// heading
		getMatrix().rotateX(angle.x);	// pitch
		getMatrix().translate(0,0,distance);
		
	}

}
