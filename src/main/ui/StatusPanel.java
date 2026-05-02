package ui;

import javax.swing.*;
import java.awt.*;

/*
Status bar panel displayed at the bottom of the window.
 */
public class StatusPanel extends JPanel {

    private JLabel statusLbl;

    // EFFECTS: sets background colour and draws the initial status label
    public StatusPanel() {
        setBackground(new Color(180, 180, 180));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEtchedBorder());
        statusLbl = new JLabel(" Ready");
        statusLbl.setPreferredSize(new Dimension(500, 22));
        add(statusLbl, BorderLayout.WEST);
    }

    // MODIFIES: this
    // EFFECTS:  sets label text to msg and repaints
    public void setText(String msg) {
        statusLbl.setText(" " + msg);
        repaint();
    }
}
