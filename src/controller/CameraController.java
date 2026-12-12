package controller;

import transforms.*;
import view.Canvas;

import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Handles camera movement, mouse rotation and projection switching.
 */
public final class CameraController extends MouseAdapter {

    private Camera camera;
    private Point lastPosition;
    private final Canvas canvas;
    private final Runnable onCameraChanged;
    private Mat4 projection;
    private final double near;
    private final double far;
    private boolean perspective = true;
    private static final double ORTHO_HEIGHT = 4.0;

    public CameraController(Canvas canvas, Runnable onCameraChanged, double near, double far) {
        this.canvas = canvas;
        this.onCameraChanged = onCameraChanged;
        this.near = near;
        this.far = far;
        reset();
    }

    // Handle keyboard input for camera movement and rotation.
    public boolean handleKeyPressed(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_W -> camera = camera.forward(0.1);
            case KeyEvent.VK_S -> camera = camera.backward(0.1);
            case KeyEvent.VK_A -> camera = camera.left(0.1);
            case KeyEvent.VK_D -> camera = camera.right(0.1);
            case KeyEvent.VK_E -> camera = camera.addAzimuth(-0.05);
            case KeyEvent.VK_Q -> camera = camera.addAzimuth(0.05);
            case KeyEvent.VK_SHIFT -> camera = camera.up(0.1);
            case KeyEvent.VK_CONTROL -> camera = camera.down(0.1);
            default -> {
                return false;
            }
        }
        return true;
    }

    // Restore the initial camera position and projection.
    public void reset() {
        camera = new Camera(new Vec3D(-3.0, 0.0, 0.0), 0.0, 0.0, 1.0, true);
        perspective = true;
        lastPosition = null;

        projection = createProjection(
                canvas.getRaster().getWidth(),
                canvas.getRaster().getHeight(),
                near,
                far,
                perspective
        );
    }

    @Override

    // Store the initial mouse position for camera rotation.
    public void mousePressed(MouseEvent e) {
        lastPosition = e.getPoint();
        canvas.requestFocusInWindow();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (lastPosition == null) {
            return;
        }

        // Calculate mouse movement relative to the previous position.
        int deltaX = e.getX() - lastPosition.x;
        int deltaY = e.getY() - lastPosition.y;
        lastPosition = e.getPoint();
        rotate(deltaX, deltaY);

        // Request scene rendering after the camera changes.
        onCameraChanged.run();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        lastPosition = null;
    }

    // Convert mouse movement into changes in azimuth and zenith.
    private void rotate(int deltaX, int deltaY) {
        camera = camera.addAzimuth(-deltaX * 0.01).addZenith(-deltaY * 0.01);
    }

    private static Mat4 createProjection(int width, int height, double near, double far, boolean perspective) {
        if (!Double.isFinite(near) || !Double.isFinite(far) || near <= 0.0 || far <= near) {
            throw new IllegalArgumentException("Clipping planes must satisfy 0 < near < far");
        }
        double aspect = (double) width / height;
        if (perspective) {
            return new Mat4PerspRH(Math.toRadians(60.0), 1.0 / aspect, near, far);
        }

        // Preserve the canvas aspect ratio in orthographic projection.
        return new Mat4OrthoRH(
                ORTHO_HEIGHT * aspect,
                ORTHO_HEIGHT,
                near,
                far
        );
    }

    // Switch between perspective and orthographic projection.
    public void toggleProjection() {
        perspective = !perspective;

        projection = createProjection(
                canvas.getRaster().getWidth(),
                canvas.getRaster().getHeight(),
                near,
                far,
                perspective
        );
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Camera getCamera() {
        return camera;
    }

    public Mat4 getProjection() {
        return projection;
    }

    public boolean isPerspective() {
        return perspective;
    }
}

