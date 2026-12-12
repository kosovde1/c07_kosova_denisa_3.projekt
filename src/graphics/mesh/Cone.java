package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

/**
 * Wireframe cone with a circular base.
 */
public final class Cone extends Solid {

    private static final int SEGMENTS = 16;
    private static final double RADIUS = 0.35;
    private static final double HEIGHT = 0.7;

    public Cone() {
        super(createVertices(), createIndices());
    }

    private static VertexBuffer createVertices() {

        // Base vertices and one additional vertex for the apex.
        Point3D[] vertices = new Point3D[SEGMENTS + 1];

        // Generate evenly spaced vertices around the circular base.
        for (int i = 0; i < SEGMENTS; i++) {

            double angle = 2 * Math.PI * i / SEGMENTS;

            double x = RADIUS * Math.cos(angle);
            double y = RADIUS * Math.sin(angle);
            double z = -HEIGHT / 2;

            vertices[i] = new Point3D(x, y, z);
        }

        // Cone apex.
        vertices[SEGMENTS] = new Point3D(0, 0, HEIGHT / 2);

        return new VertexBuffer(vertices);
    }

    private static IndexBuffer createIndices() {

        // Each base vertex contributes two edges.
        int[] indices = new int[SEGMENTS * 4];

        for (int i = 0; i < SEGMENTS; i++) {

            // Base edges; modulo closes the circular base.
            indices[4 * i] = i;
            indices[4 * i + 1] = (i + 1) % SEGMENTS;

            // Lateral edges connecting the base vertices to the apex.
            indices[4 * i + 2] = i;
            indices[4 * i + 3] = SEGMENTS;
        }
        return new IndexBuffer(indices);
    }
}
