package comp3170.ass3.cameras;

import org.joml.Matrix4f;

import comp3170.InputManager;
import comp3170.SceneObject;
import static comp3170.Math.TAU;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_UP;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_DOWN;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_UP;

public class OverheadCamera extends SceneObject implements Camera{
	
	private float width = 100.0f;
	private float height = 100.0f;
	private float nearPlane = 0.1f;
	private float farPlane = 1000.0f;
	private float distance = 2.0f;
	private float zoom = 1.0f;
	private Matrix4f modelMatrix;
	
	public OverheadCamera(){
		modelMatrix = new Matrix4f();
	}
	
	@Override
	public Matrix4f getViewMatrix(Matrix4f dest) {
		this.getModelToWorldMatrix(modelMatrix);
		return modelMatrix.invert(dest).normalize3x3();
	}

	@Override
	public Matrix4f getProjectionMatrix(Matrix4f dest) {
		return dest.setOrthoSymmetric(width * zoom, height * zoom, nearPlane, farPlane);
	}
	
	private static float ZOOM_SPEED = 2.0f;

	@Override
	public void update(float deltaTime, InputManager input) {
		if (input.isKeyDown(GLFW_KEY_UP)) {
			zoom *= Math.pow(ZOOM_SPEED, deltaTime);
		}
		if (input.isKeyDown(GLFW_KEY_DOWN)) {
			zoom /= Math.pow(ZOOM_SPEED, deltaTime);
		}
		getMatrix().identity();
		getMatrix().rotateX(-TAU/4);	// pitch
		getMatrix().translate(0,0,distance);
	}

}
