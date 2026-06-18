#version 410

uniform sampler2D u_sandTexture;
uniform sampler2D u_roadTexture;
in vec2 v_texcoord;
uniform float u_textureRotationAngle;
uniform float u_roadTextureOffset;
uniform float u_roadTextureScale;

layout(location = 0) out vec4 o_colour;

void main() {

	float angle = radians(u_textureRotationAngle);
	mat2 rotationMatrix = mat2(cos(angle), -sin(angle), sin(angle), cos(angle));
	vec2 rotatedTexcoord = rotationMatrix * v_texcoord;

	vec4 sandColor = texture(u_sandTexture, v_texcoord); // Original UV for sand
	vec4 roadColor = texture(u_roadTexture, (rotatedTexcoord + u_roadTextureOffset) * u_roadTextureScale); // Rotated UV,transform and scale for road

    // Calculate blend factor for road
    float roadWidth = 6;
    float distanceFromRoad = abs(v_texcoord.x - v_texcoord.y) ;
    float blendFactor = smoothstep(roadWidth - 0.01, roadWidth + 0.01, distanceFromRoad);

    // Blend sand and road textures
    o_colour = mix(roadColor, sandColor, blendFactor);
}
