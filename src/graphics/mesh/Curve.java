package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;

/**
 * Wireframe representation of a cubic curve defined
 * by a basis matrix and four control points.
 */
public class Curve extends Solid {
    private static final int SEGMENTS = 100;

    protected Curve(Cubic cubic) {
        super(
                new VertexBuffer(getVertices(cubic)),
                new IndexBuffer(getIndices())
        );
    }

    public Curve(Mat4 mat4, Point3D[] points) {
        this(new Cubic(mat4, points));
    }

    // Connect consecutive curve vertices with line segments.
    public static int[] getIndices() {
        int[] indices = new int[SEGMENTS * 2];
        for (int i = 0; i < SEGMENTS; i++) {
            indices[i * 2] = i;
            indices[i * 2 + 1] = i + 1;
        }
        return indices;
    }

    // Sample the cubic curve uniformly over the interval [0, 1].
    public static Point3D[] getVertices(Cubic cubic) {
        Point3D[] vertices = new Point3D[SEGMENTS + 1];
        for (int i = 0; i <= SEGMENTS; i++) {
            vertices[i] = cubic.compute((double) i / SEGMENTS);
        }
        return vertices;
    }

    // Control points are chosen so that the Coons curve
    // connects opposite vertices of the cube.
    // The endpoints are weighted combinations of control points.
    public static Curve coons() {
        return new Curve(
                Cubic.COONS,
                new Point3D[]{
                        new Point3D(-4.3, -1.1, -3.1),
                        new Point3D(0.6, -0.4, 0.4),
                        new Point3D(-0.2, 0.6, -0.6),
                        new Point3D(2.3, 0.1, 4.1)
                }
        );
    }

    // The first and last control points define the endpoints.
    // The intermediate control points determine the curve shape.
    public static Curve bezier() {
        return new Curve(
                Cubic.BEZIER,
                new Point3D[]{
                        new Point3D(-0.35, -0.35, -0.35),
                        new Point3D(0.8, -0.6, 1.2),
                        new Point3D(-0.8, 0.6, -0.4),
                        new Point3D(0.35, 0.35, 0.35)
                }
        );
    }

    // The first two points define the endpoints.
    // The remaining two represent tangent vectors (w = 0).
    public static Curve ferguson() {
        return new Curve(
                Cubic.FERGUSON,
                new Point3D[]{
                        new Point3D(-0.35, -0.35, -0.35),
                        new Point3D(0.35, 0.35, 0.35),
                        new Point3D(0.0, -2.0, 3.0, 0.0),
                        new Point3D(2.0, 0.0, -2.0, 0.0)
                }
        );
    }

}
