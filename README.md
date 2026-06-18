# Desert Oasis 3D

An interactive 3D driving simulation built with Java and LWJGL for COMP3170 Assignment 3. This project showcases fundamental 3D computer graphics techniques, including custom shaders, hierarchical modeling, and dynamic lighting.

## 📝 Description
This application renders a 1000x1000m desert environment where the player can drive a 3D car model. The scene features procedurally generated branching trees, a day/night cycle with dynamic sun and headlight illumination, and multiple camera views including a dynamic minimap.

## ✨ Features

### Technical Graphics Implementation
* **Anti-Aliasing:** Utilizes 4x multisampling (MSAA) for smooth edges.
* **Texture Filtering:** Mipmapping implemented with trilinear filtering for all textures.
* **Gamma Correction:** Set to a default gamma value of 2.2 for accurate color representation.
* **Culling:** Backface culling is enabled to optimize rendering performance.

### Environment & Modeling
* **Desert & Road:** A textured flat terrain with a smoothly blended diagonal road drawn via fragment shaders.
* **Hierarchical Car Model:** Features a Wavefront OBJ car with separate body, interior, transparent windows (alpha-blended at 0.5), and independently animating, steerable wheels.
* **Procedural Trees:** 100 randomly placed trees featuring truncated cone trunks and recursive branching structures.

### Cameras
* **Map Camera:** A top-down orthographic view of the entire map with zoom capabilities and dynamic letterboxing/aspect-ratio handling.
* **Third-Person Camera:** A perspective camera that orbits the car, featuring adjustable pitch, yaw, and field of view (zoom).
* **Minimap:** A top-down orthographic minimap rendered in the top-right corner using viewport and scissor rectangles.

### Illumination & Shading
* **Day Mode:** Features a blue sky, ambient/diffuse directional sunlight, specular highlights on the car body/windows, and a billboarded sun quad with a custom halo shader.
* **Night Mode:** Features a black sky, dual point-light headlights with 90-degree directional cones, and a screen-space bloom effect for brightly lit objects.

## 🎮 Controls

### Driving
* `W` / `S` : Increase/Decrease speed (6 speed settings including reverse).
* `A` / `D` : Steer left and right (turning speed scales with forward momentum).

### Camera & View
* `1` : Switch to Map Camera (Orthographic).
* `2` : Switch to Third-Person Camera (with minimap).
* `Arrow Keys` : Rotate camera yaw and pitch (in Third-Person mode).
* `Page Up` / `Page Down` : Zoom in and out.

### Lighting & Debug
* `M` : Toggle between Day and Night modes.
* `,` (Comma) / `.` (Period) : Rotate the sun's direction East/West (during Day mode).
* `B` : Toggle Wireframe debug mode.
* `N` : Toggle Normals debug mode (displays normals as RGB colors).

## 🛠️ Setup and Installation
1. Clone this repository.
2. Ensure you have the latest copy of the LWJGL library and wrapper code from the `comp3170-lwjgl` repository.
3. Run the project via your preferred Java IDE (Eclipse, IntelliJ, etc.).

## 👥 Authors
* [Your Name / Student ID]
* [Partner's Name / Student ID]
