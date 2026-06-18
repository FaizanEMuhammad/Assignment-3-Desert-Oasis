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

import java.io.IOException;

import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector4f;

import comp3170.GLBuffers;
import comp3170.OpenGLException;
import comp3170.SceneObject;
import comp3170.Shader;
import comp3170.ShaderLibrary;
import comp3170.TextureLibrary;

public class Desert extends SceneObject {
	static final private String VERTEX_SHADER = "simpleVertex.glsl";
	static final private String FRAGMENT_SHADER = "desertFragment.glsl";
	static final private String SAND_TEXTURE = "sand.jpg";
	static final private String ROAD_TEXTURE = "road.jpg";
	private float roadTextureRotation = 45.0f;
	private float roadTextureOffset = 5.0f;
	private float roadTextureScale = 0.1f;

	private Shader shader;
	private Vector4f[] vertices;
	private int vertexBuffer;
	private Vector2f[] uvs;
	private int uvBuffer;
	private int[] indices;
	private int indexBuffer;
	private int sandTextureID;
	private int roadTextureID;

	private boolean wireFrameMode;

	public Desert() {
		shader = ShaderLibrary.instance.compileShader(VERTEX_SHADER, FRAGMENT_SHADER);

		// @formatter:off
		
		vertices = new Vector4f[]{
			    new Vector4f(-500, 0, -500, 1),    
			    new Vector4f(-500, 0, 500, 1),   
			    new Vector4f(500, 0, -500, 1),     
			    new Vector4f(500, 0, 500, 1),    
		};
		vertexBuffer = GLBuffers.createBuffer(vertices);
		
		uvs = new Vector2f[] {
			new Vector2f(0, 1000),    
			new Vector2f(1000, 1000), 
			new Vector2f(0, 0),       
			new Vector2f(1000, 0)     
		};
		
		uvBuffer = GLBuffers.createBuffer(uvs);
		
		
		indices = new int[] {
			    0, 1, 3,
			    3, 2, 0,
		};
	    indexBuffer = GLBuffers.createIndexBuffer(indices);
	    
	    // @formatter:on

		try {
			sandTextureID = TextureLibrary.instance.loadTexture(SAND_TEXTURE);
			roadTextureID = TextureLibrary.instance.loadTexture(ROAD_TEXTURE);
		} catch (IOException e) {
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
		glActiveTexture(GL_TEXTURE0);
		glBindTexture(GL_TEXTURE_2D, sandTextureID);
		shader.setUniform("u_sandTexture", 0);
		
		glActiveTexture(GL_TEXTURE1);
		glBindTexture(GL_TEXTURE_2D, roadTextureID);
		shader.setUniform("u_roadTexture", 1);
		
		shader.setUniform("u_mvpMatrix", mvpMatrix);
		shader.setUniform("u_roadTextureOffset", roadTextureOffset);
		shader.setUniform("u_roadTextureScale", roadTextureScale);
		shader.setUniform("u_textureRotationAngle", roadTextureRotation);
		shader.setAttribute("a_position", vertexBuffer);
		shader.setAttribute("a_texcoord", uvBuffer);

		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, indexBuffer);
		if(wireFrameMode) {
			glPolygonMode(GL_FRONT_AND_BACK, GL_LINE);
		}
		else {
			glPolygonMode(GL_FRONT_AND_BACK, GL_FILL);
		}
		glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);
	}

	public void toggleWireFrameMode() {
		wireFrameMode = !wireFrameMode;
	}
}
