package ui;

import model.Album;
import model.Event;
import model.EventLog;
import model.Photo;
import model.PhotoLibrary;
import persistence.JsonReader;
import persistence.JsonWriter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

/*
GUI version of PhotoAlbumApp (console).
Every console command (n, o, g, a, t, c, r, m, s, f, w, e) is mapped to a button/action.
*/
public class PhotoAlbumGUI extends JFrame {

    private static final String JSON_STORE = "./data/photoLibrary.json";

    private PhotoLibrary library;
    private Album album;
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;

    private AlbumListPanel albumListPanel;
    private PhotoListPanel photoListPanel;
    private DetailPanel detailPanel;
    private StatusPanel statusPanel;

    // EFFECTS: initialises model, builds UI, prompts to load on start
    public PhotoAlbumGUI() {
        super("Photo Album Manager");

        library = new PhotoLibrary();
        album = null;
        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new CloseHandler());

        buildUI();
        pack();
        centreOnScreen();

        promptLoadOnStart();

        setVisible(true);
    }

    // MODIFIES: this
    // EFFECTS: assembles all panels into the frame
    private void buildUI() {
        setLayout(new BorderLayout(4, 4));

        albumListPanel = new AlbumListPanel(this);
        photoListPanel = new PhotoListPanel(this);
        detailPanel = new DetailPanel(this);
        statusPanel = new StatusPanel();

        JSplitPane rightSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, photoListPanel, detailPanel);
        rightSplit.setDividerLocation(260);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, albumListPanel, rightSplit);
        mainSplit.setDividerLocation(200);

        add(mainSplit, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
        setJMenuBar(buildMenuBar());
        setPreferredSize(new Dimension(950, 650));
    }

    // EFFECTS: builds and returns the menu bar
    private JMenuBar buildMenuBar() {
        JMenuBar mb = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        addItem(fileMenu, "Save Library (w)", e -> doSaveLibrary());
        addItem(fileMenu, "Load Library (e)", e -> doLoadLibrary());
        mb.add(fileMenu);

        JMenu albumMenu = new JMenu("Album");
        addItem(albumMenu, "New Album (n)", e -> doCreateAlbum());
        addItem(albumMenu, "Select Album (o)", e -> doSelectAlbum());
        addItem(albumMenu, "List Albums (g)", e -> doListAlbums());
        mb.add(albumMenu);

        JMenu photoMenu = new JMenu("Photo");
        addItem(photoMenu, "Add Photo (a)", e -> doAddPhoto());
        addItem(photoMenu, "Remove Photo (r)", e -> doRemovePhoto());
        addItem(photoMenu, "List Photos in Album (m)", e -> doListAlbumPhotos());
        photoMenu.addSeparator();
        addItem(photoMenu, "Add Tag (t)", e -> doAddTag());
        addItem(photoMenu, "Set Caption (c)", e -> doSetCaption());
        mb.add(photoMenu);

        JMenu searchMenu = new JMenu("Search");
        addItem(searchMenu, "Search by Keyword (s)", e -> doSearch());
        addItem(searchMenu, "Find by Tag (f)", e -> doFindByTag());
        mb.add(searchMenu);

        return mb;
    }

    // MODIFIES: menu
    // EFFECTS: adds a menu item with label and listener to menu
    private void addItem(JMenu menu, String label, ActionListener l) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(l);
        menu.add(item);
    }

    // MODIFIES: this
    // EFFECTS: prompts for name, creates album and selects it (mirrors console
    // doCreateAlbum)
    public void doCreateAlbum() {
        String name = JOptionPane.showInputDialog(this, "Album name:", "New Album", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        album = library.createAlbum(name.trim());
        albumListPanel.refresh();
        photoListPanel.refresh();
        detailPanel.clear();
        setStatus("Album created and selected: " + name.trim());
    }

    // MODIFIES: this
    // EFFECTS: shows album list dialog for user to pick one (mirrors console
    // doSelectAlbum)
    public void doSelectAlbum() {
        List<Album> albums = library.getAlbums();
        if (albums.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No albums available.");
            return;
        }
        String[] names = albums.stream().map(Album::getName).toArray(String[]::new);
        String chosen = (String) JOptionPane.showInputDialog(
                this, "Select album:", "Select Album",
                JOptionPane.PLAIN_MESSAGE, null, names, names[0]);
        if (chosen == null) {
            return;
        }
        album = library.getAlbumByName(chosen);
        albumListPanel.highlightAlbum(chosen);
        photoListPanel.refresh();
        detailPanel.clear();
        setStatus("Selected album: " + album.getName());
    }

    // MODIFIES: this
    // EFFECTS: selects album at given index — called when user clicks the JList
    public void doSelectAlbumByIndex(int index) {
        List<Album> albums = library.getAlbums();
        if (index < 0 || index >= albums.size()) {
            return;
        }
        album = albums.get(index);
        photoListPanel.refresh();
        detailPanel.clear();
        setStatus("Selected album: " + album.getName());
    }

    // EFFECTS: shows all album names in a dialog (mirrors console doListAlbums)
    public void doListAlbums() {
        List<String> names = library.listAlbumNames();
        if (names.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No albums.");
            return;
        }
        StringBuilder sb = new StringBuilder("Albums:\n\n");
        for (String name : names) {
            sb.append("- ").append(name).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Albums", JOptionPane.INFORMATION_MESSAGE);
    }

    // MODIFIES: this
    // EFFECTS: prompts for file path and title, adds photo to current album
    // (mirrors console doAddPhoto)
    public void doAddPhoto() {
        if (album == null) {
            JOptionPane.showMessageDialog(this, "No album selected.");
            return;
        }
        JTextField pathField = new JTextField();
        JTextField titleField = new JTextField();
        Object[] fields = { "File path:", pathField, "Title:", titleField };
        int res = JOptionPane.showConfirmDialog(this, fields, "Add Photo", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }
        String path = pathField.getText().trim();
        String title = titleField.getText().trim();
        if (path.isEmpty() || title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Path and title cannot be empty.");
            return;
        }
        album.addPhoto(new Photo(path, title));
        photoListPanel.refresh();
        setStatus("Photo added: " + title);
    }

    // MODIFIES: this
    // EFFECTS: lets user pick a photo then enter a tag (mirrors console doAddTag)
    public void doAddTag() {
        if (album == null) {
            JOptionPane.showMessageDialog(this, "No album selected.");
            return;
        }
        Photo p = selectPhoto();
        if (p == null) {
            return;
        }
        String tag = JOptionPane.showInputDialog(this, "Tag:", "Add Tag", JOptionPane.PLAIN_MESSAGE);
        if (tag == null || tag.trim().isEmpty()) {
            return;
        }
        p.addTag(tag.trim());
        detailPanel.refresh();
        setStatus("Tag added: " + tag.trim());
    }

    // MODIFIES: this
    // EFFECTS: lets user pick a photo then enter a caption (mirrors console
    // doSetCaption)
    public void doSetCaption() {
        if (album == null) {
            JOptionPane.showMessageDialog(this, "No album selected.");
            return;
        }
        Photo p = selectPhoto();
        if (p == null) {
            return;
        }
        String caption = JOptionPane.showInputDialog(this, "Caption:", p.getCaption());
        if (caption == null) {
            return;
        }
        p.setCaption(caption.trim());
        detailPanel.refresh();
        setStatus("Caption set.");
    }

    // MODIFIES: this
    // EFFECTS: lets user pick a photo then removes it (mirrors console
    // doRemovePhoto)
    public void doRemovePhoto() {
        if (album == null) {
            JOptionPane.showMessageDialog(this, "No album selected.");
            return;
        }
        Photo p = selectPhoto();
        if (p == null) {
            return;
        }
        album.removePhoto(p);
        if (detailPanel.getCurrentPhoto() == p) {
            detailPanel.clear();
        }
        photoListPanel.refresh();
        setStatus("Photo removed.");
    }

    // EFFECTS: shows all photo titles in current album in a dialog
    // (mirrors console doListAlbumPhotos)
    public void doListAlbumPhotos() {
        if (album == null) {
            JOptionPane.showMessageDialog(this, "No album selected.");
            return;
        }
        List<Photo> photos = album.getPhotos();
        if (photos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Album empty.");
            return;
        }
        StringBuilder sb = new StringBuilder("Photos in \"" + album.getName() + "\":\n\n");
        for (Photo p : photos) {
            sb.append("- ").append(p.getTitle()).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Photos", JOptionPane.INFORMATION_MESSAGE);
    }

    // EFFECTS: prompts for keyword, searches library, shows results
    // (mirrors console doSearch)
    public void doSearch() {
        String kw = JOptionPane.showInputDialog(this, "Keyword:", "Search", JOptionPane.PLAIN_MESSAGE);
        if (kw == null || kw.trim().isEmpty()) {
            return;
        }
        List<Photo> matches = library.search(kw.trim());
        showResults(matches);
    }

    // EFFECTS: prompts for tag, searches library, shows results
    // (mirrors console doFindByTag)
    public void doFindByTag() {
        String tag = JOptionPane.showInputDialog(this, "Tag:", "Find by Tag", JOptionPane.PLAIN_MESSAGE);
        if (tag == null || tag.trim().isEmpty()) {
            return;
        }
        List<Photo> matches = library.findByTag(tag.trim());
        showResults(matches);
    }

    // EFFECTS: shows results in a scrollable dialog, mirroring console "- title"
    // format
    private void showResults(List<Photo> matches) {
        if (matches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No matches.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Photo p : matches) {
            sb.append("- ").append(p.getTitle()).append("\n");
        }
        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setRows(Math.min(matches.size() + 2, 12));
        JOptionPane.showMessageDialog(this,
                new JScrollPane(area), "Results", JOptionPane.INFORMATION_MESSAGE);
    }

    // EFFECTS: saves library to file (mirrors console doSaveLibrary)
    public void doSaveLibrary() {
        try {
            jsonWriter.open();
            jsonWriter.write(library);
            jsonWriter.close();
            setStatus("Saved to " + JSON_STORE);
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Unable to write file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // MODIFIES: this
    // EFFECTS: loads library from file, resets album to null (mirrors console
    // doLoadLibrary)
    public void doLoadLibrary() {
        try {
            library = jsonReader.read();
            album = null;
            albumListPanel.refresh();
            photoListPanel.refresh();
            detailPanel.clear();
            setStatus("Loaded " + JSON_STORE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Unable to read file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // EFFECTS: on startup, prompts user to load saved library (Requirement 3)
    private void promptLoadOnStart() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Load saved library?", "Load", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            doLoadLibrary();
        }
    }

    // EFFECTS: on exit, prompts user to save library then closes (Requirement 3)
    private void promptSaveOnExit() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Save library before exiting?", "Save", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            doSaveLibrary();
        }
        printLog();
        dispose();
        System.exit(0);
    }

    private void printLog() {
        for (Event e : EventLog.getInstance()) {
            System.out.println(e.toString() + "\n");
        }
    }

    // EFFECTS: shows a dropdown dialog of photos in the current album;
    // returns the chosen photo, or null (mirrors console selectPhoto)
    public Photo selectPhoto() {
        List<Photo> photos = album.getPhotos();
        if (photos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No photos available.");
            return null;
        }
        String[] titles = photos.stream().map(Photo::getTitle).toArray(String[]::new);
        String chosen = (String) JOptionPane.showInputDialog(
                this, "Select photo:", "Select Photo",
                JOptionPane.PLAIN_MESSAGE, null, titles, titles[0]);
        if (chosen == null) {
            return null;
        }
        for (Photo p : photos) {
            if (p.getTitle().equals(chosen)) {
                return p;
            }
        }
        return null;
    }

    public PhotoLibrary getLibrary() {
        return library;
    }

    public Album getCurrentAlbum() {
        return album;
    }

    public DetailPanel getDetailPanel() {
        return detailPanel;
    }

    public void setStatus(String msg) {
        statusPanel.setText(msg);
    }

    // MODIFIES: this
    // EFFECTS: location of frame is set so frame is centred on desktop
    private void centreOnScreen() {
        Dimension scrn = Toolkit.getDefaultToolkit().getScreenSize();
        setLocation((scrn.width - getWidth()) / 2, (scrn.height - getHeight()) / 2);
    }

    // EFFECTS: respond to close events
    private class CloseHandler extends WindowAdapter {
        // EFFECTS: prompts to save when the window is closed
        @Override
        public void windowClosing(WindowEvent e) {
            promptSaveOnExit();
        }
    }
}
