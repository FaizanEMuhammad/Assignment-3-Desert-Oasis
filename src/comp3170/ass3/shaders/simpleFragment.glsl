#version 410

uniform sampler2D u_Texture;
uniform vec4 u_colour;
in vec2 v_texcoord;

layout(location = 0) out vec4 o_colour;

void main() {
    //o_colour = texture(u_Texture, v_texcoord);
    o_colour = u_colour;
}
