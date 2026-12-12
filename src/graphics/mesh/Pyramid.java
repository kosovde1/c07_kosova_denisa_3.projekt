package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

/**
 * Wireframe square-based pyramid consisting of 5 vertices and 8 edges.
 */
public final class Pyramid extends Solid {

    public Pyramid() {
        super(
                new VertexBuffer(

                        // Base vertices
                        new Point3D(-0.35, -0.35, -0.35),
                        new Point3D(0.35, -0.35, -0.35),
                        new Point3D(0.35, 0.35, -0.35),
                        new Point3D(-0.35, 0.35, -0.35),

                        // Apex
                        new Point3D(0, 0, 0.35)
                ),
                new IndexBuffer(

                        // Base edges
                        0, 1, 1, 2, 2, 3, 3, 0,

                        // Lateral edges
                        0, 4, 1, 4, 2, 4, 3, 4
                )
        );
    }
}