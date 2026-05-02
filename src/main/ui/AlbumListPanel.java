package ui;

import model.Album;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/*
Panel displaying all albums in the library.
Provides buttons for New Album (n) and Select Album (o).
 */
public class AlbumListPanel extends JPanel {

    private PhotoAlbumGUI app;
    private DefaultListModel<String> listModel;
    private JList<String> albumList;

    // EFFECTS: Constructs the album list panel
    // sets up JList and buttons, registers listeners
    public AlbumListPanel(PhotoAlbumGUI app) {
        this.app = app;
        setLayout(new BorderLayout(3, 3));
        setBorder(BorderFactory.createTitledBorder("Albums"));
        setPreferredSize(new Dimension(200, 0));
        listModel = new DefaultListModel<>();
        albumList = new JList<>(listModel);
        albumList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        albumList.addListSelectionListener(new AlbumSelectionHandler());
        JScrollPane scrollPane = new JScrollPane(albumList);
        add(scrollPane, BorderLayout.CENTER);
        constructorButton();
    }

    // EFFECTS : constructs button for the constructor
    private void constructorButton() {
        JPanel btnRow = new JPanel(new GridLayout(2, 1, 3, 3));
        JButton newBtn = new JButton("New Album (n)");
        JButton selectBtn = new JButton("Select Album (o)");
        newBtn.addActionListener(new NewAlbumHandler());
        selectBtn.addActionListener(new SelectAlbumHandler());
        btnRow.add(newBtn);
        btnRow.add(selectBtn);
        add(btnRow, BorderLayout.SOUTH);
    }

    // MODIFIES: this
    // EFFECTS: reloads album names from the library
    public void refresh() {
        listModel.clear();
        for (Album a : app.getLibrary().getAlbums()) {
            listModel.addElement(a.getName());
        }
        repaint();
    }

    // MODIFIES: this
    // EFFECTS: sets the list selection to match the named album
    public void highlightAlbum(String name) {
        for (int i = 0; i < listModel.size(); i++) {
            if (listModel.get(i).equals(name)) {
                albumList.setSelectedIndex(i);
                return;
            }
        }
    }

    // Inner listener for New Album button — mirrors inner class pattern from
    // SpaceInvaders
    private class NewAlbumHandler implements ActionListener {
        // EFFECTS: creates a new album when button is clicked
        @Override
        public void actionPerformed(ActionEvent e) {
            app.doCreateAlbum();
        }
    }

    // Inner listener for Select Album button
    private class SelectAlbumHandler implements ActionListener {
        // EFFECTS: opens select album dialog when button is clicked
        @Override
        public void actionPerformed(ActionEvent e) {
            app.doSelectAlbum();
        }
    }

    // MODIFIES: this
    // EFFECTS: if an album is selected in albumList (selected index >= 0),
    // calls app.doSelectAlbumByIndex with the selected index;
    // otherwise does nothing
    private void onAlbumClicked() {
        int idx = albumList.getSelectedIndex();
        if (idx >= 0) {
            app.doSelectAlbumByIndex(idx);
        }
    }

    // MODIFIES: this
    // EFFECTS: if the selection event is finished adjusting,
    // calls onAlbumClicked to handle the selection;
    // otherwise does nothing
    private class AlbumSelectionHandler implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            if (!e.getValueIsAdjusting()) {
                onAlbumClicked();
            }
        }
    }
}
