package ui;

import model.Photo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/*
Panel displaying the selected photo's detail and image preview.
ImageCanvas inner class uses paintComponent(Graphics g) to draw the photo image directly
Buttons cover console commands: t (add tag), c (set caption), r (remove photo).
*/
public class DetailPanel extends JPanel {

    private static final int IMG_W = 290;
    private static final int IMG_H = 220;

    private PhotoAlbumGUI app;
    private Photo currentPhoto;
    private Image currentImage;

    private ImageCanvas imageCanvas;
    private JLabel titleLbl;
    private JLabel captionLbl;
    private JLabel tagsLbl;

    // EFFECTS: sets up image canvas, metadata labels, and action buttons
    public DetailPanel(PhotoAlbumGUI app) {
        this.app = app;
        setLayout(new BorderLayout(4, 4));
        setBorder(BorderFactory.createTitledBorder("Photo Detail"));

        imageCanvas = new ImageCanvas();
        add(imageCanvas, BorderLayout.NORTH);
        add(buildMetaPanel(), BorderLayout.CENTER);
        add(buildActionPanel(), BorderLayout.SOUTH);
    }

    // MODIFIES: this
    // EFFECTS: updates labels and triggers image load
    public void showPhoto(Photo p) {
        currentPhoto = p;
        titleLbl.setText("Title:   " + p.getTitle());
        captionLbl.setText("Caption: " + (p.getCaption().isEmpty() ? "—" : p.getCaption()));
        List<String> tags = p.getTags();
        tagsLbl.setText("Tags:    " + (tags.isEmpty() ? "—" : String.join(", ", tags)));
        loadImage(p.getPhotoUrl());
    }

    // MODIFIES: this
    // EFFECTS: re-reads metadata from currentPhoto
    public void refresh() {
        if (currentPhoto != null) {
            showPhoto(currentPhoto);
        }
    }

    // MODIFIES: this
    // EFFECTS: resets labels and image to empty state
    public void clear() {
        currentPhoto = null;
        currentImage = null;
        titleLbl.setText("Title:   —");
        captionLbl.setText("Caption: —");
        tagsLbl.setText("Tags:    —");
        imageCanvas.repaint();
    }

    // EFFECTS: returns currentPhoto
    public Photo getCurrentPhoto() {
        return currentPhoto;
    }

    // MODIFIES: this
    // EFFECTS: sets currentImage to the scaled image, or null if load fails
    private void loadImage(String path) {
        try {
            ImageIcon icon = new ImageIcon(path);
            if (icon.getIconWidth() < 0) {
                currentImage = null;
            } else {
                int imgW = icon.getIconWidth();
                int imgH = icon.getIconHeight();

                double scaleX = (double) IMG_W / imgW;
                double scaleY = (double) IMG_H / imgH;
                double scale = Math.max(scaleX, scaleY);

                int scaledW = (int) (imgW * scale);
                int scaledH = (int) (imgH * scale);
                currentImage = icon.getImage()
                        .getScaledInstance(scaledW, scaledH, Image.SCALE_SMOOTH);
            }
        } catch (Exception ex) {
            currentImage = null;
        }
        imageCanvas.repaint();
    }

    // EFFECTS: builds and returns the metadata labels panel
    private JPanel buildMetaPanel() {
        JPanel p = new JPanel(new GridLayout(3, 1, 2, 2));
        p.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        titleLbl = new JLabel("Title:   —");
        captionLbl = new JLabel("Caption: —");
        tagsLbl = new JLabel("Tags:    —");
        p.add(titleLbl);
        p.add(captionLbl);
        p.add(tagsLbl);
        return p;
    }

    // EFFECTS: builds and returns the action buttons panel
    private JPanel buildActionPanel() {
        JPanel p = new JPanel(new GridLayout(3, 1, 3, 3));
        p.setBorder(BorderFactory.createEmptyBorder(4, 6, 6, 6));
        JButton tagBtn = new JButton("Add Tag (t)");
        JButton captionBtn = new JButton("Set Caption (c)");
        JButton removeBtn = new JButton("Remove Photo (r)");
        tagBtn.addActionListener(new AddTagHandler());
        captionBtn.addActionListener(new SetCaptionHandler());
        removeBtn.addActionListener(new RemovePhotoHandler());
        p.add(tagBtn);
        p.add(captionBtn);
        p.add(removeBtn);
        return p;
    }

    /*
     * Inner class that paints the photo image onto a canvas.
     * Satisfies Requirement 4: visual component via paintComponent(Graphics g)
     */
    private class ImageCanvas extends JPanel {

        // Constructs the image canvas
        // effects: sets preferred size and dark background colour
        public ImageCanvas() {
            setPreferredSize(new Dimension(IMG_W, IMG_H));
            setBackground(Color.DARK_GRAY);
        }

        // Draws the photo image onto the canvas
        // modifies: g
        // effects: draws currentImage if available; otherwise draws placeholder text
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (currentImage != null) {
                int scaledW = currentImage.getWidth(this);
                int scaledH = currentImage.getHeight(this);
                if (scaledW > 0 && scaledH > 0) {
                    int x = (getWidth() - scaledW) / 2;
                    int y = (getHeight() - scaledH) / 2;
                    g.drawImage(currentImage, x, y, this);
                }
            } else {
                drawPlaceholder(g);
            }
        }

        // Draws centred placeholder text when no image is loaded
        // modifies: g
        // effects: draws "No photo selected" centred on the canvas
        private void drawPlaceholder(Graphics g) {
            String msg = "No photo selected";
            Color saved = g.getColor();
            g.setColor(Color.LIGHT_GRAY);
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            FontMetrics fm = g.getFontMetrics();
            int x = (IMG_W - fm.stringWidth(msg)) / 2;
            int y = IMG_H / 2;
            g.drawString(msg, x, y);
            g.setColor(saved);
        }
    }

    // Inner listener for Add Tag button — console command: t
    private class AddTagHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            app.doAddTag();
        }
    }

    // Inner listener for Set Caption button — console command: c
    private class SetCaptionHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            app.doSetCaption();
        }
    }

    // Inner listener for Remove Photo button — console command: r
    private class RemovePhotoHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            app.doRemovePhoto();
        }
    }
}
