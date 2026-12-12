package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Mat4;
import transforms.Mat4Identity;

public abstract class Solid {

    private final IndexBuffer indexBuffer;
    private final VertexBuffer vertexBuffer;

    // Model matrix storing the current transformations of the object.
    private Mat4 modelMatrix = new Mat4Identity();

    protected Solid(VertexBuffer vertexBuffer, IndexBuffer indexBuffer) {
        if (vertexBuffer == null || indexBuffer == null) {
            throw new IllegalArgumentException("Solid buffers must not be null");
        }
        if (indexBuffer.size() % 2 != 0) {
            throw new IllegalArgumentException("Edge index count must be divisible by two");
        }

        for (int i = 0; i < indexBuffer.size(); i++) {
            int vertexIndex = indexBuffer.get(i);
            if (vertexIndex < 0 || vertexIndex >= vertexBuffer.size()) {
                throw new IllegalArgumentException("Vertex index out of range: " + vertexIndex);
            }
        }

        this.vertexBuffer = vertexBuffer;
        this.indexBuffer = indexBuffer;
    }

    public IndexBuffer getIndexBuffer() {
        return indexBuffer;
    }

    public VertexBuffer getVertexBuffer() {
        return vertexBuffer;
    }

    public Mat4 getModelMatrix() {
        return modelMatrix;
    }

    public void setModelMatrix(Mat4 modelMatrix) {
        this.modelMatrix = modelMatrix;
    }

    // Applies a transformation in world coordinates.
    public void transform(Mat4 transformation) {
        modelMatrix = modelMatrix.mul(transformation);
    }
}
