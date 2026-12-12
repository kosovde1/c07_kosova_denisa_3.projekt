package controller;

import graphics.mesh.Solid;
import transforms.*;

import java.awt.event.KeyEvent;

/**
 * Handles individual transformations of the selected object.
 */
public final class ModelController {

    private static final double MOVE_STEP = 0.1;
    private static final double ROTATION_STEP = Math.toRadians(5);
    private static final double SCALE_FACTOR = 1.1;

    public boolean handleKeyPressed(int keyCode, Solid solid) {

        // Transformations require an active object.
        if (solid == null) {
            return false;
        }

        switch (keyCode) {

            // Translation along world coordinate axes.
            case KeyEvent.VK_UP -> translate(solid, 0, 0, MOVE_STEP);
            case KeyEvent.VK_DOWN -> translate(solid, 0, 0, -MOVE_STEP);
            case KeyEvent.VK_LEFT -> translate(solid, 0, MOVE_STEP, 0);
            case KeyEvent.VK_RIGHT -> translate(solid, 0, -MOVE_STEP, 0);
            case KeyEvent.VK_PAGE_UP -> translate(solid, MOVE_STEP, 0, 0);
            case KeyEvent.VK_PAGE_DOWN -> translate(solid, -MOVE_STEP, 0, 0);

            // Rotation around local coordinate axes.
            case KeyEvent.VK_X -> rotate(solid, new Mat4RotX(ROTATION_STEP));
            case KeyEvent.VK_Y -> rotate(solid, new Mat4RotY(ROTATION_STEP));
            case KeyEvent.VK_Z -> rotate(solid, new Mat4RotZ(ROTATION_STEP));

            // Uniform scaling.
            case KeyEvent.VK_PLUS, KeyEvent.VK_ADD, KeyEvent.VK_EQUALS -> scale(solid, SCALE_FACTOR);
            case KeyEvent.VK_MINUS, KeyEvent.VK_SUBTRACT -> scale(solid, 1.0 / SCALE_FACTOR);

            default -> {
                return false;
            }
        }
        return true;
    }

    // Apply translation in world coordinates.
    private void translate(Solid solid, double x, double y, double z) {
        solid.transform(new Mat4Transl(x, y, z));
    }

    // Pre-multiply the model matrix to rotate around the local origin.
    private void rotate(Solid solid, Mat4 rotation) {
        solid.setModelMatrix(
                rotation.mul(solid.getModelMatrix())
        );
    }

    // Animate the selected object by rotating it around its local Z-axis.
    public void animateSolid(Solid solid, double time){
        double angle = Math.toRadians(45) * time;
        rotate(solid, new Mat4RotZ(angle));
    }

    // Scale around the local origin without changing its world position.
    private void scale(Solid solid, double factor) {
        solid.setModelMatrix(
                new Mat4Scale(factor).mul(solid.getModelMatrix())
        );
    }
}
