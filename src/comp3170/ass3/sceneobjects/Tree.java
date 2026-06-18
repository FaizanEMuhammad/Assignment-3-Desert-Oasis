package comp3170.ass3.sceneobjects;
import comp3170.SceneObject;

public class Tree extends SceneObject{
	private TreeTrunk trunk;
	
	public Tree(float height) {
		trunk = new TreeTrunk(height);
		trunk.setParent(this);
		//branches would go here too
	}
}
