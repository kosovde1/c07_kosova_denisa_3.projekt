package graphics.buffer;

/**
 * Stores indices referencing vertices in the VertexBuffer.
 */
public class IndexBuffer {

    private final int[] indices;

    public IndexBuffer(int... indices) {

        // Create a copy to prevent external modification.
        this.indices = indices.clone();
    }

    public int size() {
        return indices.length;
    }

    public int get(int index) {
        return indices[index];
    }
}
