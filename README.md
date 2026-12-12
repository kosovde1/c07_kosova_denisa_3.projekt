# PGRF1: Task 03: 3D Wireframe Rendering

Starter project for the **PGRF1** course at the Faculty of Informatics and Management, University of Hradec Králové.

Author: Denisa Košová  
Course: PGRF1 – Computer Graphics  
Year: 2026

## Running the project

Clone or download the repository, open the project in your IDE, and run the `Main` class.
The project requires Java 22 or newer.

## Project structure

* `Main` – application entry point
* `Window` – creates and configures the main application window
* `Controller` – handles user input, object selection, animation and application flow
* `CameraController` – handles camera movement, rotation and projection switching
* `ModelController` – handles individual object transformations and animation
* `Canvas` – provides the raster drawing surface and displays the rendered image
* `Toolbar` – provides controls for object visibility, projection switching and scene reset

## Implementation

The application supports rendering and individual transformations of 3D wireframe objects.

* `Solid` – represents a geometric object with its own model matrix
* `VertexBuffer, IndexBuffer` – store vertices and edge indices
* `Cube, Pyramid, Cone, Sphere, Arrow` – represent wireframe objects
* `Curve` – generates Coons, Bézier and Ferguson cubic curves
* `ConeSpiral` – represents a parametric conical spiral
* `WireframeMeshRenderer` – handles transformations, wireframe rendering and object selection
* `LineClipper` – performs strict clipping in homogeneous coordinates
* `Viewport` – converts transformed vertices to window coordinates

The application supports perspective and orthographic projection, individual object transformations and RGB coordinate axes.

The selected object is highlighted in pink. Object visibility can be controlled through the shapes menu.

## Controls

### Camera

* W --> Move forward
* S --> Move backward
* A --> Move left
* D --> Move right
* Q / E --> Rotate the camera horizontally
* Shift --> Move up
* Ctrl --> Move down
* Mouse press and drag --> Rotate the camera

### Object transformations

* Left mouse click --> Select an object
* Up / Down --> Translate along the Z-axis
* Left / Right --> Translate along the Y-axis
* Page Up / Page Down --> Translate along the X-axis
* X / Y / Z --> Rotate around the corresponding local axis
* §
* `+`/ B --> Increase object size
* `-`/ T --> Decrease object size
* Space --> Start or stop animation of the selected object

### Toolbar and scene

* Tvary --> Show or hide individual objects
* Kubiky --> Expand or collapse cubic curve options
* Osy --> Show or hide coordinate axes
* Perspektivní / Ortogonální --> Switch projection type
* Reset / C --> Restore the initial scene

## Bonus – Animation

Any selected visible object, including curves, can be animated.

The animation rotates the object around its local Z-axis at approximately 45 degrees per second. A Swing Timer updates the animation every 33 milliseconds.

The animation stops when the selected object changes, becomes hidden, or the scene is reset.

## Course

**PGRF1 (Computer Graphics)**  
Faculty of Informatics and Management  
University of Hradec Králové
