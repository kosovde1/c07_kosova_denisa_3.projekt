package graphics.buffer;

import transforms.Point3D;

/**
 * Stores the vertices defining the geometry of an object.
 */
public class VertexBuffer {

    private final Point3D[] vertices;

    public VertexBuffer(Point3D... vertices) {

        // Create a copy to prevent external modification of the array.
        this.vertices = vertices.clone();
    }

    public int size() {
        return vertices.length;
    }

    public Point3D get(int index) {
        return vertices[index];
    }
}

