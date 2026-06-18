package comp3170.ass3.sceneobjects;

import static org.lwjgl.glfw.GLFW.*;

import org.joml.Random;
import comp3170.SceneObject;
import comp3170.ass3.cameras.Camera;
import comp3170.ass3.cameras.OrbitingCamera;
import comp3170.ass3.cameras.OverheadCamera;
import static comp3170.Math.TAU;
import comp3170.InputManager;

public class Scene extends SceneObject {
	public static Scene instance;
	Random generator = new Random(System.currentTimeMillis());
	private OverheadCamera mapCam;
	private OrbitingCamera thirdPersonCam;
	private Camera camera;
	private enum DayCycle{
		day,
		night
	}
	private DayCycle currentDayCycle;
	private Boolean isDay;
	
	private Car car;
	private Desert desert;
	
	private enum CurrentCamera{
		map,
		thirdPerson
	};
	private CurrentCamera currentCam;

	private Tree[] trees;
	private static final float TREE_TRUNK_MIN_HEIGHT = 4.0f; // min height for tree trunk
	private static final float TREE_TRUNK_MAX_HEIGHT = 6.0f; // max height for tree trunk
	private static final int NTREES = 100;
	private static final float MIN_X_BOUNDARY = -498.5f; // min left bound for trees
	private static final float MAX_X_BOUNDARY = 498.5f; // max right bound for tress
	private static final float MIN_Z_BOUNDARY = -498.5f; // bottom bound for trees
	private static final float MAX_Z_BOUNDARY = 498.5f;// top bound for trees
	private static final float ROAD_WIDTH_OFFSET = 50.0f; 
	public Scene() {		
		instance = this;
		currentCam = CurrentCamera.thirdPerson;
		currentDayCycle = DayCycle.day;
		isDay = true;
		
		desert = new Desert();
		desert.setParent(this);
		
		createTrees();
		
		Axes3D axes = new Axes3D();
		axes.setParent(this);
		
		car = new Car();
		car.setParent(this);
		
		
		thirdPersonCam = new OrbitingCamera();
		thirdPersonCam.setParent(car);
		
		mapCam = new OverheadCamera();
		mapCam.setParent(this);
	}
	
	private void createTrees() {
		trees = new Tree[NTREES];
		for(int i = 0; i<trees.length; i++) {
			float xCoord = (float) Math.random()* 2 * MAX_X_BOUNDARY + MIN_X_BOUNDARY;
			float zCoord = (float) Math.random()* 2 * MAX_Z_BOUNDARY + MIN_Z_BOUNDARY;
			float height = (float) Math.random()* (TREE_TRUNK_MIN_HEIGHT  - TREE_TRUNK_MAX_HEIGHT) 
			+ TREE_TRUNK_MIN_HEIGHT;
			
			float xZDiffence = Math.abs(xCoord - zCoord);
			if(xZDiffence < ROAD_WIDTH_OFFSET) {
				xCoord += 2 * ROAD_WIDTH_OFFSET;
				zCoord += 2 * ROAD_WIDTH_OFFSET;
			}
			
			trees[i] = new Tree(height);
			trees[i].setParent(this);
			trees[i].getMatrix().translate(xCoord,0.0f,zCoord);
		}
	}
	public Camera getCamera() {
		return camera ;
	}
	
	public Boolean getDayCycle() {
		return isDay;
	}
	
	public void update(float deltaTime, InputManager input) {
		switch(currentCam) {
			case map:
				if(input.wasKeyPressed(GLFW_KEY_2)){
					currentCam = CurrentCamera.thirdPerson;
				}
				camera = mapCam;
			break;
			case thirdPerson: {
				if(input.wasKeyPressed(GLFW_KEY_1)){
					currentCam = CurrentCamera.map;
				}
				camera = thirdPersonCam;
			}
			break;
			default:
				currentCam = CurrentCamera.thirdPerson;
			break;
		}
		
		switch(currentDayCycle) {
			case day:
				if(input.wasKeyPressed(GLFW_KEY_M)){
					currentDayCycle = DayCycle.night;
				}
				isDay = true;
			break;
			case night:
				if(input.wasKeyPressed(GLFW_KEY_M)){
					currentDayCycle = DayCycle.day;
				}
				isDay = false;
			break;
			default:
				currentDayCycle = DayCycle.day;
			break;
		}

		if (input.wasKeyPressed(GLFW_KEY_B)) {
			System.out.println("Toggle wireframe mode");
			car.toggleWireFrameMode();
			desert.toggleWireFrameMode();
		}
		camera.update(deltaTime, input);
		car.update(deltaTime, input);
	}
}
