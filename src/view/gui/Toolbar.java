package view.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;

import view.gui.icons.ShapesIcon;

public final class Toolbar extends JPanel {

    private static final Color DIVIDER = new Color(0x3A3E43);
    private static final Color BACKGROUND = new Color(0x25282C);

    private final Button resetButton;
    private final Button shapesButton;
    private final Button cameraButton;
    private final CheckBox axesCheckBox;
    private final JPopupMenu shapesPopup;
    private final JPanel shapeOptionsPanel = new JPanel();
    private final JPanel curveOptionsPanel = new JPanel();
    private final Button curvesButton = new Button("Kubiky  ▸", false);

    private final Map<String, CheckBox> shapeOptions = new LinkedHashMap<>();

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Constructors -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Toolbar() {
        super(new BorderLayout());
        setOpaque(true);
        setFocusable(true);
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER),
                BorderFactory.createEmptyBorder(10, 6, 4, 6)
        ));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        controls.setOpaque(false);

        shapesButton = new Button("Tvary  ▾", false);
        shapesButton.setOutlineVisible(false);
        shapesButton.setIcon(new ShapesIcon());
        shapesButton.setIconTextGap(7);
        shapesButton.setToolTipText("Vyberte žádný, jeden nebo více tvarů");

        JPanel shapesControl = new JPanel(new BorderLayout());
        shapesControl.setOpaque(false);
        shapesControl.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 6));
        shapesControl.add(shapesButton, BorderLayout.CENTER);
        controls.add(shapesControl);

        axesCheckBox = new CheckBox("Osy");
        axesCheckBox.setSelected(true);
        axesCheckBox.setFont(axesCheckBox.getFont().deriveFont(Font.BOLD, 12f));
        axesCheckBox.setToolTipText("Zobrazit souřadnicové osy");
        controls.add(axesCheckBox);

        // Button for switching between projection types.
        cameraButton = new Button("Perspektivní", false);
        cameraButton.setOutlineVisible(false);
        cameraButton.setToolTipText("Přepnout typ projekce");
        controls.add(cameraButton);

        add(controls, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        resetButton = new Button("Reset");
        actions.setOpaque(false);
        actions.add(resetButton);
        add(actions, BorderLayout.EAST);

        shapesPopup = createShapesPopup();
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Popup menu =-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- */

    private JPopupMenu createShapesPopup() {
        JPopupMenu popup = new JPopupMenu();
        popup.setOpaque(true);
        popup.setBackground(BACKGROUND);
        popup.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel contents = new JPanel(new BorderLayout(0, 8));
        contents.setBackground(BACKGROUND);
        contents.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DIVIDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel title = new JLabel("Zobrazované tvary");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        contents.add(title, BorderLayout.NORTH);

        shapeOptionsPanel.setOpaque(false);
        shapeOptionsPanel.setLayout(new BoxLayout(shapeOptionsPanel, BoxLayout.Y_AXIS));

        // Separate panel for cubic curve checkboxes.
        curveOptionsPanel.setOpaque(false);
        curveOptionsPanel.setLayout(
                new BoxLayout(curveOptionsPanel, BoxLayout.Y_AXIS)
        );
        curveOptionsPanel.setBorder(
                BorderFactory.createEmptyBorder(0, 20, 0, 0)
        );

        // Keep the cubic curve options collapsed by default.
        curveOptionsPanel.setVisible(false);

        // Button for expanding and collapsing cubic curve options.
        curvesButton.setOutlineVisible(false);
        curvesButton.setAlignmentX(LEFT_ALIGNMENT);

        curvesButton.addActionListener(e -> {
            boolean expanded = !curveOptionsPanel.isVisible();

            curveOptionsPanel.setVisible(expanded);

            curvesButton.setText(
                    expanded ? "Kubiky  ▾" : "Kubiky  ▸"
            );

            // Resize the popup to match its current content.
            popup.revalidate();
            popup.pack();
            popup.repaint();
        });

        // Combine the shape options and collapsible curve options.
        JPanel optionsPanel = new JPanel();
        optionsPanel.setOpaque(false);
        optionsPanel.setLayout(
                new BoxLayout(optionsPanel, BoxLayout.Y_AXIS)
        );

        shapeOptionsPanel.setAlignmentX(LEFT_ALIGNMENT);
        curveOptionsPanel.setAlignmentX(LEFT_ALIGNMENT);

        optionsPanel.add(shapeOptionsPanel);
        optionsPanel.add(curvesButton);
        optionsPanel.add(curveOptionsPanel);

        contents.add(optionsPanel, BorderLayout.CENTER);
        popup.add(contents);
        return popup;
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Setters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public void registerShapeOption(String shapeName) {
        CheckBox option = new CheckBox(shapeName);
        shapeOptions.put(shapeName, option);

        // Place cubic curve checkboxes in the collapsible panel.
        if (shapeName.equals("Coons")
                || shapeName.equals("Bézier")
                || shapeName.equals("Ferguson")) {

            curveOptionsPanel.add(option);
            curveOptionsPanel.revalidate();

        } else {
            shapeOptionsPanel.add(option);
            shapeOptionsPanel.revalidate();
        }
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Button getShapesButton() {
        return shapesButton;
    }

    public Button getResetButton() {
        return resetButton;
    }

    public Button getCameraButton() {
        return cameraButton;
    }

    public CheckBox getAxesCheckBox() {
        return axesCheckBox;
    }

    public JPopupMenu getShapesPopup() {
        return shapesPopup;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension preferredSize = super.getPreferredSize();
        preferredSize.height = 56;
        return preferredSize;
    }

    public Map<String, CheckBox> getShapeOptions() {
        return Collections.unmodifiableMap(shapeOptions);
    }

}

