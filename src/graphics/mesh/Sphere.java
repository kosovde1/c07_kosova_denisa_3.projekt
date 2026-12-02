package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Sphere extends Solid {

    private static final double RADIUS = 0.35;
    private static final int AZIMUTH_SEGMENTS = 16;
    private static final int ZENITH_SEGMENTS = 8;

    public Sphere() {
        super(createVertices(), createIndices());
    }

    private static VertexBuffer createVertices() {

        Point3D[] vertices = new Point3D[
                AZIMUTH_SEGMENTS * (ZENITH_SEGMENTS - 1) + 2
                ];

        int index = 0;

        // Dolní pól
        vertices[index++] = new Point3D(0, 0, -RADIUS);

        // Generování rovnoběžek
        for (int i = 1; i < ZENITH_SEGMENTS; i++) {

            double zenith = -Math.PI / 2
                    + Math.PI * i / ZENITH_SEGMENTS;

            for (int j = 0; j < AZIMUTH_SEGMENTS; j++) {

                double azimuth = 2 * Math.PI * j
                        / AZIMUTH_SEGMENTS;

                double x = RADIUS * Math.cos(zenith)
                        * Math.cos(azimuth);

                double y = RADIUS * Math.cos(zenith)
                        * Math.sin(azimuth);

                double z = RADIUS * Math.sin(zenith);

                vertices[index++] = new Point3D(x, y, z);
            }
        }

        // Horní pól
        vertices[index] = new Point3D(0, 0, RADIUS);

        return new VertexBuffer(vertices);
    }

    private static IndexBuffer createIndices() {

        int[] indices = new int[
                2 * AZIMUTH_SEGMENTS
                        * (2 * ZENITH_SEGMENTS - 1)
                ];

        int index = 0;

        int top = AZIMUTH_SEGMENTS
                * (ZENITH_SEGMENTS - 1) + 1;

        for (int i = 0; i < ZENITH_SEGMENTS - 1; i++) {

            for (int j = 0; j < AZIMUTH_SEGMENTS; j++) {

                int current = 1 + i * AZIMUTH_SEGMENTS + j;

                int next = 1 + i * AZIMUTH_SEGMENTS
                        + (j + 1) % AZIMUTH_SEGMENTS;

                // Hrany rovnoběžek
                indices[index++] = current;
                indices[index++] = next;

                // Spojení sousedních rovnoběžek
                if (i < ZENITH_SEGMENTS - 2) {
                    indices[index++] = current;
                    indices[index++] = current + AZIMUTH_SEGMENTS;
                }

                // Spojení s dolním pólem
                if (i == 0) {
                    indices[index++] = 0;
                    indices[index++] = current;
                }

                // Spojení s horním pólem
                if (i == ZENITH_SEGMENTS - 2) {
                    indices[index++] = current;
                    indices[index++] = top;
                }
            }
        }

        return new IndexBuffer(indices);
    }
}
