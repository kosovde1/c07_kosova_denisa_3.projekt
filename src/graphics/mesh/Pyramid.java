package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Pyramid extends Solid {

    public Pyramid() {
        super(
                new VertexBuffer(
                        // Podstava
                        new Point3D(-0.35, -0.35, -0.35),
                        new Point3D(0.35, -0.35, -0.35),
                        new Point3D(0.35, 0.35, -0.35),
                        new Point3D(-0.35, 0.35, -0.35),

                        // Špička pyramidy
                        new Point3D(0, 0, 0.35)
                ),
                new IndexBuffer(
                        // Hrany podstavy
                        0, 1, 1, 2, 2, 3, 3, 0,

                        // Boční hrany
                        0, 4, 1, 4, 2, 4, 3, 4
                )
        );
    }
}