package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

/**
 * Wireframe cube consisting of 8 vertices and 12 edges.
 */
public final class Cube extends Solid {

    public Cube() {
        super(
                new VertexBuffer(

                        // Bottom face
                        new Point3D(-0.35, -0.35, -0.35),
                        new Point3D(0.35, -0.35, -0.35),
                        new Point3D(0.35, 0.35, -0.35),
                        new Point3D(-0.35, 0.35, -0.35),

                        // Top face
                        new Point3D(-0.35, -0.35, 0.35),
                        new Point3D(0.35, -0.35, 0.35),
                        new Point3D(0.35, 0.35, 0.35),
                        new Point3D(-0.35, 0.35, 0.35)
                ),
                new IndexBuffer(

                        // Bottom face edges
                        0, 1, 1, 2, 2, 3, 3, 0,

                        // Top face edges
                        4, 5, 5, 6, 6, 7, 7, 4,

                        // Edges connecting the bottom and top faces
                        0, 4, 1, 5, 2, 6, 3, 7
                )
        );
    }
}
