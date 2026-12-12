package controller;

import graphics.mesh.*;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.WireframeMeshRenderer;
import transforms.*;
import view.Canvas;
import view.gui.CheckBox;
import view.gui.Toolbar;

import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

import static java.awt.event.KeyEvent.VK_C;
import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

/**
 * Coordinates scene rendering, user input, object selection,
 * animation and communication between the individual controllers.
 */
public class Controller {

    private static final List<String> SHAPE_NAMES = List.of("Krychle", "Pyramida", "Kužel", "Koule",
            "Kuželová spirála", "Šipka", "Coons", "Bézier", "Ferguson");

    // Maximum screen-space distance for object selection in pixels.
    private static final double SELECTION_DISTANCE = 15.0;

    private final Canvas canvas;
    private final Toolbar toolbar;
    private Solid activeSolid = null;

    private final Arrow arrow;
    private final Cube testCube;
    private final Pyramid pyramid;
    private final Cone cone;
    private final Sphere sphere;
    private final Solid coon;
    private final Solid bezier;
    private final Solid ferguson;
    private final ConeSpiral coneSpiral;

    private final CameraController cameraController;
    private final ModelController modelController;
    private final WireframeMeshRenderer meshRenderer;

    private final Timer animationTimer;


    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Constructors -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Controller(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;
        this.canvas.setFocusable(true);
        this.meshRenderer = new WireframeMeshRenderer(
                new GraphicsLineRasterizer(canvas.getRaster()),
                canvas.getRaster().getWidth(),
                canvas.getRaster().getHeight()
        );

        this.arrow = new Arrow();
        this.testCube = new Cube();
        this.pyramid = new Pyramid();
        this.cone = new Cone();
        this.sphere = new Sphere();
        this.coon = Curve.coons();
        this.bezier = Curve.bezier();
        this.ferguson = Curve.ferguson();
        this.coneSpiral = new ConeSpiral();
        initModelMatrices();
        this.cameraController = new CameraController(canvas, this::render, 0.1, 100.0);
        this.modelController = new ModelController();

        // Update the animation at regular time intervals
        this.animationTimer = new Timer(33, e -> {

            // Time step in seconds
            double time = 0.033;

            if (getVisibleSolids().contains(activeSolid)) {
                modelController.animateSolid(activeSolid, time);
                render();
            } else {
                ((Timer) e.getSource()).stop();
            }

        });
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Initialization -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public void init() {
        registerShapeOptions();
        registerToolbarActions();
        registerShapesPopupListener();
        registerInputListeners();
        registerResetShortcut();
        updateProjectionButton();
        render();
    }

    // Set the initial position and orientation of each object.
    private void initModelMatrices() {
        testCube.setModelMatrix(new Mat4Transl(0, -0.85, 0));
        pyramid.setModelMatrix(new Mat4RotZ(Math.toRadians(45)).mul(new Mat4Transl(0, 0.85, 0)));
        cone.setModelMatrix(new Mat4Transl(0, 0, -0.85));
        sphere.setModelMatrix(new Mat4Transl(0, 0, 0.85));
        arrow.setModelMatrix(new Mat4Transl(0, 0, 0));

        // Use the same initial position as the cube
        // to align the endpoints of the cubic curves.
        coon.setModelMatrix(new Mat4Transl(0, -0.85, 0));
        bezier.setModelMatrix(new Mat4Transl(0, -0.85, 0));
        ferguson.setModelMatrix(new Mat4Transl(0, -0.85, 0));
        coneSpiral.setModelMatrix(new Mat4Transl(0, 0.35, 0));
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Toolbar actions -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- */

    private void showShapesMenu() {
        toolbar.getShapesPopup().show(
                toolbar.getShapesButton(), 0,
                toolbar.getShapesButton().getHeight()
        );
    }

    // Update the button label to reflect the current projection.
    private void updateProjectionButton() {
        if (cameraController.isPerspective()) {
            toolbar.getCameraButton().setText("Perspektivní");
        } else {
            toolbar.getCameraButton().setText("Ortogonální");
        }
    }

    // Restore keyboard control of the canvas after GUI interaction.
    private void restoreCanvasFocus() {
        SwingUtilities.invokeLater(canvas::requestFocusInWindow
        );
    }

    // Register all objects and make them visible by default.
    private void registerShapeOptions() {
        for (String name : SHAPE_NAMES) {
            toolbar.registerShapeOption(name);

            toolbar.getShapeOptions()
                    .get(name).setSelected(true);
        }
    }


    private void registerToolbarActions() {
        toolbar.getResetButton().addActionListener(_ -> resetScene());
        toolbar.getShapesButton().addActionListener(_ -> showShapesMenu());
        toolbar.getAxesCheckBox().addActionListener(e -> {
            render();
        });
        toolbar.getCameraButton().addActionListener(e -> {
            cameraController.toggleProjection();
            updateProjectionButton();
            render();
            restoreCanvasFocus();
        });

        // Render the scene whenever object visibility changes.
        for (CheckBox option : toolbar.getShapeOptions().values()) {
            option.addActionListener(e -> {
                render();
            });
        }
    }

    private void registerShapesPopupListener() {
        toolbar.getShapesPopup().addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                restoreCanvasFocus();
            }

            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                restoreCanvasFocus();
            }
        });
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Input listeners -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- */

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {

                // Start/Stop animation using the space bar
                if (e.getKeyCode() == KeyEvent.VK_SPACE){
                    toggleAnimation();
                    return;
                }

                // Handle camera controls first.
                if (cameraController.handleKeyPressed(e.getKeyCode())) {
                    render();
                    return;
                }

                // Pass the remaining input to the model controller.
                if (modelController.handleKeyPressed(
                        e.getKeyCode(), activeSolid)) {
                    render();
                }
            }
        });

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Select an object using the left mouse button.
                if (SwingUtilities.isLeftMouseButton(e)) {
                    selectSolid(e);
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                canvas.requestFocusInWindow();
            }
        };

        canvas.addMouseListener(mouse);

        // Delegate camera rotation to the camera controller.
        canvas.addMouseListener(cameraController);
        canvas.addMouseMotionListener(cameraController);
    }

    private void registerResetShortcut() {
        canvas.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(getKeyStroke(VK_C, 0), "resetScene");
        canvas.getActionMap().put("resetScene", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetScene();
            }
        });
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Rendering -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    private void render() {
        canvas.clear();

        // Clear the selection and stop animation if the active object has been hidden.
        if (activeSolid != null && !getVisibleSolids().contains(activeSolid)) {
            animationTimer.stop();
            activeSolid = null;
        }

        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();

        // Coordinate axes x, y, z
        if (toolbar.getAxesCheckBox().isSelected()) {
            renderAxes(camera, projection);
        }

        // Cube
        if (toolbar.getShapeOptions().get("Krychle").isSelected()) {
            meshRenderer.renderTransformed(
                    testCube, camera, projection,
                    getSolidColor(testCube, Color.CYAN)
            );
        }

        // Pyramid
        if (toolbar.getShapeOptions().get("Pyramida").isSelected()) {
            meshRenderer.renderTransformed(
                    pyramid, camera, projection,
                    getSolidColor(pyramid, Color.CYAN)
            );
        }

        // Cone
        if (toolbar.getShapeOptions().get("Kužel").isSelected()) {
            meshRenderer.renderTransformed(
                    cone, camera, projection,
                    getSolidColor(cone, Color.CYAN)
            );
        }

        // Sphere
        if (toolbar.getShapeOptions().get("Koule").isSelected()) {
            meshRenderer.renderTransformed(
                    sphere, camera, projection,
                    getSolidColor(sphere, Color.CYAN)
            );
        }

        // Cone spiral
        if (toolbar.getShapeOptions().get("Kuželová spirála").isSelected()) {
            meshRenderer.renderTransformed(
                    coneSpiral, camera, projection,
                    getSolidColor(coneSpiral, Color.MAGENTA)
            );
        }

        // Arrow
        if (toolbar.getShapeOptions().get("Šipka").isSelected()) {
            meshRenderer.renderTransformed(
                    arrow, camera, projection,
                    getSolidColor(arrow, Color.CYAN)
            );
        }

        // Coons cubic curve
        if (toolbar.getShapeOptions().get("Coons").isSelected()) {
            meshRenderer.renderTransformed(
                    coon, camera, projection,
                    getSolidColor(coon, Color.GREEN)
            );
        }

        // Bezier cubic curve
        if (toolbar.getShapeOptions().get("Bézier").isSelected()) {
            meshRenderer.renderTransformed(
                    bezier, camera, projection,
                    getSolidColor(bezier, Color.ORANGE)
            );
        }

        // Ferguson cubic
        if (toolbar.getShapeOptions().get("Ferguson").isSelected()) {
            meshRenderer.renderTransformed(
                    ferguson, camera, projection,
                    getSolidColor(ferguson, Color.MAGENTA)
            );
        }

        // BONUS: Gizmo a bikubické plochy.

        canvas.repaint();
    }

    // Render world coordinate axes without model transformations.
    private void renderAxes(Camera camera, Mat4 projection) {

        // Axis X (red)
        meshRenderer.renderLine(
                new Point3D(-1.1, 0.0, 0.0),
                new Point3D(1.1, 0.0, 0.0),
                camera, projection, Color.RED.getRGB()
        );

        // Axis Y (green)
        meshRenderer.renderLine(
                new Point3D(0.0, -1.1, 0.0),
                new Point3D(0.0, 1.1, 0.0),
                camera, projection, Color.GREEN.getRGB()
        );

        // Axis Z (blue)
        meshRenderer.renderLine(
                new Point3D(0.0, 0.0, -1.1),
                new Point3D(0.0, 0.0, 1.1),
                camera, projection, Color.BLUE.getRGB()
        );
    }

    // Highlight the active object using a different color.
    private int getSolidColor(Solid solid, Color defaultColor) {
        if (solid == activeSolid) {
            return Color.PINK.getRGB();
        }

        return defaultColor.getRGB();
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Object selection -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    // Collect only objects currently enabled in the shapes menu.
    private List<Solid> getVisibleSolids() {
        List<Solid> solids = new ArrayList<>();

        if (toolbar.getShapeOptions().get("Krychle").isSelected()) {
            solids.add(testCube);
        }

        if (toolbar.getShapeOptions().get("Pyramida").isSelected()) {
            solids.add(pyramid);
        }

        if (toolbar.getShapeOptions().get("Kužel").isSelected()) {
            solids.add(cone);
        }

        if (toolbar.getShapeOptions().get("Koule").isSelected()) {
            solids.add(sphere);
        }

        if (toolbar.getShapeOptions().get("Kuželová spirála").isSelected()) {
            solids.add(coneSpiral);
        }

        if (toolbar.getShapeOptions().get("Šipka").isSelected()) {
            solids.add(arrow);
        }

        if (toolbar.getShapeOptions().get("Coons").isSelected()) {
            solids.add(coon);
        }

        if (toolbar.getShapeOptions().get("Bézier").isSelected()) {
            solids.add(bezier);
        }

        if (toolbar.getShapeOptions().get("Ferguson").isSelected()) {
            solids.add(ferguson);
        }

        return solids;
    }

    // Select the object with the closest edge to the mouse position.
    private void selectSolid(MouseEvent e) {
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();

        double minDistance = SELECTION_DISTANCE;

        Solid previousSolid = activeSolid;

        // Clear the previous selection.
        activeSolid = null;

        for (Solid solid : getVisibleSolids()) {
            double distance = meshRenderer.distanceToSolid(solid, camera,
                    projection, e.getX(), e.getY()
            );

            // Keep the closest object within the selection threshold.
            if (distance < minDistance) {
                minDistance = distance;
                activeSolid = solid;
            }
        }

        // Stop animation when the selected object changes
        if (previousSolid != activeSolid) {
            animationTimer.stop();
        }
        render();
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Animation -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    // Start/Stop the animation of the selected object
    private void toggleAnimation() {
        if (animationTimer.isRunning()){
            animationTimer.stop();
        } else if (getVisibleSolids().contains(activeSolid)){
            animationTimer.start();
        }

    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Reset -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    // Restore the initial scene, camera and object visibility.
    private void resetScene() {
        animationTimer.stop();

        toolbar.getShapeOptions().values()
                .forEach(option -> option.setSelected(true));

        toolbar.getAxesCheckBox().setSelected(true);

        initModelMatrices();

        cameraController.reset();
        updateProjectionButton();

        activeSolid = null;

        restoreCanvasFocus();

        render();
    }

}
