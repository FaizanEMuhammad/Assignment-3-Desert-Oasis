package comp3170.ass3.sceneobjects;

import static org.lwjgl.opengl.GL11.GL_FRONT_AND_BACK;
import static org.lwjgl.opengl.GL11.GL_LINE;
import static org.lwjgl.opengl.GL11.GL_POINTS;
import static comp3170.Math.TAU;
import static org.lwjgl.opengl.GL11.GL_FILL;
import static org.lwjgl.opengl.GL11.GL_LINES;
import static org.lwjgl.opengl.GL11.GL_TRIANGLES;
import static org.lwjgl.opengl.GL11.GL_UNSIGNED_INT;
import static org.lwjgl.opengl.GL11.glDrawElements;
import static org.lwjgl.opengl.GL11.glDrawArrays;
import static org.lwjgl.opengl.GL11.glPolygonMode;
import static org.lwjgl.opengl.GL15.GL_ELEMENT_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.glBindBuffer;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import comp3170.GLBuffers;
import comp3170.SceneObject;
import comp3170.Shader;
import comp3170.ShaderLibrary;

public class TreeTrunk extends SceneObject {
	final private String VERTEX_SHADER = "simpleVertex.glsl";
	final private String FRAGMENT_SHADER = "simpleFragment.glsl";
	private static final int NSIDES = 30;
	private float height;
	
	private Shader shader;

	private Vector4f[] vertices;
	private int vertexBuffer;
	private int[] indices;
	private int indexBuffer;
	
	private List<Integer> topIndices;
	private List<Integer> bottomIndices;
	private List<Integer> sideIndices;
	
	public TreeTrunk(float height) {
			shader = ShaderLibrary.instance.compileShader(VERTEX_SHADER, FRAGMENT_SHADER);
			this.height = height;
			createVertex();
			createIndices();
	}
	
	private void createVertex(){
		//creates a truncated cone by drawing a cylinder then scaling the top and bottom faces
		vertices = new Vector4f[NSIDES * 4 + 2];
		int vertexIndex = 0;
		
		vertices[vertexIndex++] = new Vector4f(0,0,0,1);
		vertices[vertexIndex++] = new Vector4f(0,1,0,1);
		
		Vector4f origin = new Vector4f(1,0,0,1); //Start Point of circle 
		Matrix4f rotate = new Matrix4f();
		Matrix4f translate = new Matrix4f().translation(0,height,0);
		Matrix4f scaleTop = new Matrix4f().scale(0.5f,1,0.5f);
		Matrix4f scaleBase = new Matrix4f().scale(1.5f,1,1.5f);
		
		topIndices = new ArrayList<>();
		bottomIndices = new ArrayList<>();
		sideIndices = new ArrayList<>();
		
		for (int i = 0; i < NSIDES; i++) {
			//Rotates the origin around Y-axis to draw the circle faces of the top and bottom
			float angle = i * TAU / NSIDES;
			rotate.rotationY(angle);
			Vector4f vectorBase = origin.mul(rotate, new Vector4f()).mul(scaleBase);  
			Vector4f vectorTop = origin.mul(rotate, new Vector4f()).mul(translate).mul(scaleTop);  

			// bottom
			bottomIndices.add(vertexIndex);
			vertices[vertexIndex++] = vectorBase;

			// top
			topIndices.add(vertexIndex);
			vertices[vertexIndex++] = vectorTop;

			// side, joins bottom to top
			sideIndices.add(vertexIndex);
			vertices[vertexIndex++] = vectorBase;
			sideIndices.add(vertexIndex);
			vertices[vertexIndex++] = vectorTop;
		}
		vertexBuffer = GLBuffers.createBuffer(vertices);
	}
	
	private void createIndices(){
		indices = new int[NSIDES * 3 * 4];
		int k = 0;
		for (int i = 0; i < NSIDES; i++) {
			int j = (i+1) % NSIDES;

			// bottom
			indices[k++] = 0;
			indices[k++] = bottomIndices.get(j);
			indices[k++] = bottomIndices.get(i);

			// top
			indices[k++] = 1;
			indices[k++] = topIndices.get(i);
			indices[k++] = topIndices.get(j);

			// side
			indices[k++] = sideIndices.get(2 * i);
			indices[k++] = sideIndices.get(2 * j);
			indices[k++] = sideIndices.get(2 * i + 1);

			// side
			indices[k++] = sideIndices.get(2 * i + 1);
			indices[k++] = sideIndices.get(2 * j);
			indices[k++] = sideIndices.get(2 * j + 1);
		}
		indexBuffer = GLBuffers.createIndexBuffer(indices);
	}
	
	protected void drawSelf(Matrix4f mvpMatrix) {
		shader.enable();
		shader.setUniform("u_mvpMatrix", mvpMatrix);
		shader.setAttribute("a_position", vertexBuffer);
		Vector4f colour = new Vector4f (1f,0.0f,0.0f,1f);
		shader.setUniform("u_colour", colour);
		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, indexBuffer);
		glPolygonMode(GL_FRONT_AND_BACK, GL_LINES);
		glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);
	}
}
