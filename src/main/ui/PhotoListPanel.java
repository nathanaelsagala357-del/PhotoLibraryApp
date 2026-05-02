package ui;

import model.Photo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/*
Panel displaying all photos in the currently selected album.
panel showing all photos added to the album.
two related actions — Add Photo (a) and Find by Tag (f).
*/
public class PhotoListPanel extends JPanel {

    private PhotoAlbumGUI app;
    private DefaultListModel<String> listModel;
    private JList<String> photoList;

    // EFFECTS: sets up JList and action buttons, registers listeners
    public PhotoListPanel(PhotoAlbumGUI app) {
        this.app = app;
        setLayout(new BorderLayout(3, 3));
        setBorder(BorderFactory.createTitledBorder("Photos in Album  (m)"));
        setPreferredSize(new Dimension(260, 0));

        listModel = new DefaultListModel<>();
        photoList = new JList<>(listModel);
        photoList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        photoList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int idx = photoList.getSelectedIndex();
                if (idx >= 0 && app.getCurrentAlbum() != null) {
                    List<Photo> photos = app.getCurrentAlbum().getPhotos();
                    if (idx < photos.size()) {
                        app.getDetailPanel().showPhoto(photos.get(idx));
                    }
                }
            }
        });

        add(new JScrollPane(photoList), BorderLayout.CENTER);
        initButton();
    }

    // EFFECTS: construct a button for the panel for photolist constructor ui
    private void initButton() {
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 4, 0));
        JButton addBtn = new JButton("Add Photo (a)");
        JButton tagBtn = new JButton("Find by Tag (f)");
        addBtn.addActionListener(new AddPhotoHandler());
        tagBtn.addActionListener(new FindByTagHandler());
        btnRow.add(addBtn);
        btnRow.add(tagBtn);
        add(btnRow, BorderLayout.SOUTH);
    }

    // MODIFIES: this
    // EFFECTS:  reloads photo titles from the current album
    public void refresh() {
        listModel.clear();
        if (app.getCurrentAlbum() == null) {
            return;
        }
        for (Photo p : app.getCurrentAlbum().getPhotos()) {
            listModel.addElement(p.getTitle());
        }
        repaint();
    }

    // Inner listener for Add Photo button — console command: a
    private class AddPhotoHandler implements ActionListener {
        // EFFECTS: adds a photo to current album when button is clicked
        @Override
        public void actionPerformed(ActionEvent e) {
            app.doAddPhoto();
        }
    }

    // Inner listener for Find by Tag button — console command: f
    private class FindByTagHandler implements ActionListener {
        // EFFECTS: finds photos by tag when button is clicked
        @Override
        public void actionPerformed(ActionEvent e) {
            app.doFindByTag();
        }
    }
}
