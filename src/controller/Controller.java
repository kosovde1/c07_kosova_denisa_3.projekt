package controller;

import graphics.mesh.*;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.WireframeMeshRenderer;
import transforms.*;
import view.Canvas;
import view.gui.CheckBox;
import view.gui.Toolbar;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.SwingUtilities;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import static java.awt.event.KeyEvent.VK_C;
import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {

    private static final List<String> SHAPE_NAMES = List.of("Krychle", "Pyramida", "Kužel", "Koule");

    private final Canvas canvas;
    private final Toolbar toolbar;

    private final Arrow arrow;
    private final Cube testCube;
    private final Pyramid pyramid;
    private final Cone cone;
    private final Sphere sphere;
    private final CameraController cameraController;
    private final WireframeMeshRenderer meshRenderer;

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

        this.cameraController = new CameraController(
                canvas, this::render, 0.1, 100.0
        );
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Initialization -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public void init() {
        registerShapeOptions();
        registerToolbarActions();
        registerShapesPopupListener();
        registerInputListeners();
        registerResetShortcut();
        render();
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Actions -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- */

    private void showShapesMenu() {
        toolbar.getShapesPopup().show(
                toolbar.getShapesButton(), 0,
                toolbar.getShapesButton().getHeight()
        );
    }

    private void restoreToolbarFocus() {
        SwingUtilities.invokeLater(toolbar::requestFocusInWindow);
    }

    private void registerShapeOptions() {
        for (String name : SHAPE_NAMES) {
            toolbar.registerShapeOption(name);
        }
        toolbar.getShapeOptions()
                .get("Krychle").setSelected(true);

        toolbar.getShapeOptions()
                .get("Pyramida").setSelected(true);

        toolbar.getShapeOptions()
                .get("Kužel").setSelected(true);

        toolbar.getShapeOptions()
                .get("Koule").setSelected(true);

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


    private void registerToolbarActions() {
        toolbar.getResetButton().addActionListener(_ -> resetScene());
        toolbar.getShapesButton().addActionListener(_ -> showShapesMenu());
//        toolbar.getCameraButton().addActionListener(e -> {
//            // TODO (cvičení 10): Přepínejte mezi perspektivní (Mat4PerspRH) a pravoúhlou (Mat4OrthoRH) projekcí.
//            // TODO (cvičení 10): Nastavte parametry projekce podle rozměrů canvasu a aktualizujte popisek tlačítka.
//            render();
//        });
        toolbar.getArrowCheckBox().addActionListener(e -> {
            render();
        });
        toolbar.getAxesCheckBox().addActionListener(e -> {
            // TODO (cvičení 10): Podle stavu checkboxu zapínejte nebo vypínejte zobrazení souřadnicových os.
            // TODO (cvičení 10): Osy vykreslujte v barvách X (červená), Y (zelená) a Z (modrá).
            render();
        });

        for (CheckBox option : toolbar.getShapeOptions().values()) {
            option.addActionListener(e -> {
                // TODO (cvičení 10): Podle stavu checkboxu zobrazte nebo skryjte odpovídající těleso či kubiku.
                render();
            });
        }
    }

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // TODO (cvičení 10): Umožněte posunutí, otočení a změnu měřítka vybraného tělesa.
                // BONUS (cvičení 10): Přidejte přepínání mezi globálními a lokálními transformacemi.
                if (cameraController.handleKeyPressed(e.getKeyCode())) {
                    render();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                // TODO (cvičení 10): Ukončete pohyb kamery při uvolnění příslušné klávesy, pokud používáte průběžné ovládání.
            }
        });

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // TODO (cvičení 10): Umožněte výběr tělesa kliknutím a aktivní těleso zvýrazněte žlutou barvou.
            }

            @Override
            public void mousePressed(MouseEvent e) {
                // TODO (cvičení 10): Uložte počáteční polohu myši pro následný výpočet jejího pohybu.
                canvas.requestFocusInWindow();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                // TODO (cvičení 10): Ukončete případné tažení myší.
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                // TODO (cvičení 10): Vypočítejte změnu polohy myši a upravte azimut a zenit kamery.
                // TODO (cvičení 10): Aktualizujte poslední polohu myši a znovu vykreslete scénu.
                // BONUS (cvičení 10): Umožněte transformaci aktivního tělesa tažením za gizmo.
            }
        };

        canvas.addMouseListener(mouse);
        canvas.addMouseMotionListener(mouse);
        canvas.addMouseListener(cameraController);
        canvas.addMouseMotionListener(cameraController);
    }

    private void registerShapesPopupListener() {
        toolbar.getShapesPopup().addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                restoreToolbarFocus();
            }

            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {

            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                restoreToolbarFocus();
            }
        });
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Rendering -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    private void render() {
        canvas.clear();
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();
        if (toolbar.getAxesCheckBox().isSelected()) {

            // Osa X
            meshRenderer.renderLine(
                    new Point3D(-1.1, 0.0, 0.0),
                    new Point3D(1.1, 0.0, 0.0),
                    camera, projection, Color.RED.getRGB()
            );

            // Osa Y
            meshRenderer.renderLine(
                    new Point3D(0.0, -1.1, 0.0),
                    new Point3D(0.0, 1.1, 0.0),
                    camera, projection, Color.GREEN.getRGB()
            );

            // Osa Z
            meshRenderer.renderLine(
                    new Point3D(0.0, 0.0, -1.1),
                    new Point3D(0.0, 0.0, 1.1),
                    camera, projection, Color.BLUE.getRGB()
            );
        }
        // TODO (cvičení 11): Vytvořte Fergusonovu, Bézierovu a Coonsovu kubiku pomocí třídy Cubic a čtyř řídicích bodů.
        // TODO (cvičení 11): Vzorkujte křivky pomocí compute(t) a sousední body propojte úsečkami.
        // TODO (cvičení 11): Vytvořte bikubickou plochu ze 16 řídicích bodů a vykreslete její síť pomocí compute(u, v).

        // BONUS (cvičení 10): Zobrazte ve středu vybraného tělesa gizmo pro jeho posouvání, otáčení a změnu měřítka.

        // Vykreslení šipky
        if (toolbar.getArrowCheckBox().isSelected()) {
            meshRenderer.renderTransformed(
                    arrow, camera, projection,
                    Color.WHITE.getRGB()
            );
        }

        // Modelovací matice krychle
        if (toolbar.getShapeOptions().get("Krychle").isSelected()) {

            Mat4 cubeModel = new Mat4RotZ(Math.toRadians(45.0))
                    .mul(new Mat4Transl(0.0, -0.85, 0.0));

            meshRenderer.renderTransformed(
                    testCube, cubeModel, camera, projection,
                    Color.ORANGE.getRGB()
            );
        }
        if (toolbar.getShapeOptions().get("Pyramida").isSelected()) {
            Mat4 pyramidModel = new Mat4RotZ(Math.toRadians(45))
                    .mul(new Mat4Transl(0, 0.85, 0));

            meshRenderer.renderTransformed(
                    pyramid, pyramidModel, camera, projection,
                    Color.CYAN.getRGB()
            );
        }

        if (toolbar.getShapeOptions().get("Kužel").isSelected()) {
            Mat4 coneModel = new Mat4Transl(0, 0, -0.85);

            meshRenderer.renderTransformed(
                    cone, coneModel, camera, projection,
                    Color.MAGENTA.getRGB()
            );
        }

        if (toolbar.getShapeOptions().get("Koule").isSelected()) {
            Mat4 sphereModel = new Mat4Transl(0, 0, 0.85);

            meshRenderer.renderTransformed(
                    sphere, sphereModel, camera, projection,
                    Color.GREEN.getRGB()
            );
        }


        canvas.repaint();
    }

    private void resetScene() {
        toolbar.getShapeOptions().values()
                .forEach(option -> option.setSelected(false));

        toolbar.getAxesCheckBox().setSelected(false);
        toolbar.getArrowCheckBox().setSelected(true);
        toolbar.getShapeOptions().get("Krychle").setSelected(true);
        toolbar.getShapeOptions().get("Pyramida").setSelected(true);
        toolbar.getShapeOptions().get("Kužel").setSelected(true);
        toolbar.getShapeOptions().get("Koule").setSelected(true);

        cameraController.reset();

        render();
    }
}
