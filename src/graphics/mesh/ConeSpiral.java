package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class ConeSpiral extends Solid {

    private static final int SEGMENTS = 200;
    private static final double RADIUS = 0.4;
    private static final double HEIGHT = 1.0;
    private static final int TURNS = 4;

    public ConeSpiral() {
        super(
                new VertexBuffer(getVertices()),
                new IndexBuffer(getIndices())
        );
    }

    private static Point3D[] getVertices() {
        Point3D[] vertices = new Point3D[SEGMENTS + 1];

        for (int i = 0; i <= SEGMENTS; i++) {
            double t = (double) i / SEGMENTS;

            double angle = 2 * Math.PI * TURNS * t;
            double radius = RADIUS * t;

            double x = radius * Math.cos(angle);
            double y = radius * Math.sin(angle);
            double z = HEIGHT * t - HEIGHT / 2;

            vertices[i] = new Point3D(x, y, z);
        }

        return vertices;
    }

    private static int[] getIndices() {
        int[] indices = new int[SEGMENTS * 2];

        for (int i = 0; i < SEGMENTS; i++) {
            indices[i * 2] = i;
            indices[i * 2 + 1] = i + 1;
        }

        return indices;
    }
}
