package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Cone extends Solid {

    private static final int SEGMENTS = 16;
    private static final double RADIUS = 0.35;
    private static final double HEIGHT = 0.7;

    public Cone() {
        super(createVertices(), createIndices());
    }

    private static VertexBuffer createVertices() {

        Point3D[] vertices = new Point3D[SEGMENTS + 1];

        // Vrcholy kruhové podstavy
        for (int i = 0; i < SEGMENTS; i++) {

            double angle = 2 * Math.PI * i / SEGMENTS;

            double x = RADIUS * Math.cos(angle);
            double y = RADIUS * Math.sin(angle);
            double z = -HEIGHT / 2;

            vertices[i] = new Point3D(x, y, z);
        }

        // Špička kužele
        vertices[SEGMENTS] = new Point3D(0, 0, HEIGHT / 2);

        return new VertexBuffer(vertices);
    }

    private static IndexBuffer createIndices() {

        int[] indices = new int[SEGMENTS * 4];
        int index = 0;

        for (int i = 0; i < SEGMENTS; i++) {

            // Hrany podstavy
            indices[index++] = i;
            indices[index++] = (i + 1) % SEGMENTS;

            // Boční hrany
            indices[index++] = i;
            indices[index++] = SEGMENTS;
        }

        return new IndexBuffer(indices);
    }
}
