#version 410

uniform sampler2D u_Texture;
in vec2 v_texcoord;

uniform float u_alpha;				// ALPHA

layout(location = 0) out vec4 o_colour;

void main() {

    vec4 texel = texture(u_Texture, v_texcoord);

    o_colour = vec4(texel.rgb, texel.a * u_alpha);
}
