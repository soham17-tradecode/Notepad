

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
public class Notepad extends JFrame {
    JMenuBar menuBar;
    JMenu fileMenu, editMenu, viewMenu;
    JPopupMenu popup;
    JMenuBar statusBar;
    int width, height;

    JLabel charCountLabel, wordCountLabel;

    // File menu items
    JMenuItem newMenuItem, openMenuItem, saveMenuItem, saveAsMenuItem, exitMenuItem, printMenuItem;

    // Edit menu items
    JMenuItem cutMenuItem, copyMenuItem, pasteMenuItem, findMenuItem, replaceMenuItem, gotoMenuItem;

    // View menu items
    JCheckBoxMenuItem zoomMenuItem, wordWrapMenuItem, statusBarMenuItem;

    JTextArea mainTextArea;
    File currentFile;
    boolean fileChanged = false;

    private void init() {
        // get window width and height
        GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Rectangle rectangle = env.getMaximumWindowBounds();
        width = rectangle.width;
        height = rectangle.height;

        // set UI skin
        try
        {
            UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");
        } catch (Exception exc)
        {
            System.out.println(exc);
        }

        menuBar = new JMenuBar();
        statusBar = new JMenuBar();

        // status bar labels
        charCountLabel = new JLabel("Chars: 0   ");
        wordCountLabel = new JLabel("Words: 0   ");

        // menus
        fileMenu = new JMenu("File");
        editMenu = new JMenu("Edit");
        viewMenu = new JMenu("View");

        // popup menu
        popup = new JPopupMenu();

        // add menus to menu bar
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);

        // file menu items
        newMenuItem = new JMenuItem("New");
        openMenuItem = new JMenuItem("Open");
        saveMenuItem = new JMenuItem("Save");
        saveAsMenuItem = new JMenuItem("Save As");

        exitMenuItem = new JMenuItem("Exit");

        // add to file menu
        fileMenu.add(newMenuItem);
        fileMenu.add(openMenuItem);
        fileMenu.add(saveMenuItem);
        fileMenu.add(saveAsMenuItem);

        fileMenu.add(exitMenuItem);

        // edit menu items
        cutMenuItem = new JMenuItem("Cut");
        copyMenuItem = new JMenuItem("Copy");
        pasteMenuItem = new JMenuItem("Paste");
        findMenuItem = new JMenuItem("Find");
        replaceMenuItem = new JMenuItem("Replace");
        gotoMenuItem = new JMenuItem("Go to");

        // add to edit menu
        editMenu.add(cutMenuItem);
        editMenu.add(copyMenuItem);
        editMenu.add(pasteMenuItem);
        editMenu.add(findMenuItem);
        editMenu.add(replaceMenuItem);
        editMenu.add(gotoMenuItem);

        // popup menu items

        popup = new JPopupMenu();
        JMenuItem popupCut = new JMenuItem("Cut");
        JMenuItem popupCopy = new JMenuItem("Copy");
        JMenuItem popupPaste = new JMenuItem("Paste");
        popup.add(popupCut);
        popup.add(popupCopy);
        popup.add(popupPaste);



        // view menu items
        zoomMenuItem = new JCheckBoxMenuItem("Zoom", false);
        wordWrapMenuItem = new JCheckBoxMenuItem("Word Wrap", false);
        statusBarMenuItem = new JCheckBoxMenuItem("Status Bar", true);

        // add to view menu
        viewMenu.add(zoomMenuItem);
        viewMenu.addSeparator();
        viewMenu.add(wordWrapMenuItem);
        viewMenu.add(statusBarMenuItem);

        // text area
        mainTextArea = new JTextArea();
        mainTextArea.setFont(new Font("Arial", Font.PLAIN, 16));

        // frame properties
        setLayout(null);
        setVisible(true);
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Untitled - Notepad");






        // add components
        setLayout(new BorderLayout());

        // Proper way to add the menu bar
        setJMenuBar(menuBar);

        // Add scrollable text area in the center
        add(new JScrollPane(mainTextArea), BorderLayout.CENTER);

        // dd status bar at the bottom
        add(statusBar, BorderLayout.SOUTH);

        // Add labels to the status bar
        statusBar.add(wordCountLabel);
        statusBar.add(charCountLabel);

        bindListeners();

    }

    private void bindListeners() {
        // File menu actions
        newMenuItem.addActionListener(e -> newFile());
        openMenuItem.addActionListener(e -> openFile());
        saveMenuItem.addActionListener(e -> saveToFile(false));
        saveAsMenuItem.addActionListener(e -> saveToFile(true));
        exitMenuItem.addActionListener(e -> System.exit(0));

        // Edit menu actions
        cutMenuItem.addActionListener(e -> mainTextArea.cut());
        copyMenuItem.addActionListener(e -> mainTextArea.copy());
        pasteMenuItem.addActionListener(e -> mainTextArea.paste());

        // Word wrap
        wordWrapMenuItem.addActionListener(e -> mainTextArea.setLineWrap(wordWrapMenuItem.getState()));

        // Status bar visibility
        statusBarMenuItem.addActionListener(e -> statusBar.setVisible(statusBarMenuItem.getState()));

        // Popup menu (right click)
        mainTextArea.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    popup.show(mainTextArea, e.getX(), e.getY());
                }
            }
        });

        // Zoom with mouse wheel + Ctrl
        mainTextArea.addMouseWheelListener(e -> {
            if (e.isControlDown()) {
                Font font = mainTextArea.getFont();
                int newSize = font.getSize() + (e.getPreciseWheelRotation() < 0 ? 2 : -2);
                if (newSize > 8) {
                    mainTextArea.setFont(new Font(font.getFontName(), font.getStyle(), newSize));
                }
            }
        });

        // Status bar updater
        mainTextArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updateStatusBar();
                fileChanged = true;
                if (getTitle().equals("Untitled - Notepad") || getTitle().equals(currentFile == null ? "Untitled - Notepad" : currentFile.getName())) {
                    setTitle(getTitle() + "*");
                }
            }
        });
    }

    private void updateStatusBar() {
        String text = mainTextArea.getText();
        charCountLabel.setText("Chars: " + text.length() + "   ");
        String[] words = text.trim().isEmpty() ? new String[0] : text.trim().split("\\s+");
        wordCountLabel.setText("Words: " + words.length + "   ");
    }

    private void newFile()
    {
        if (fileChanged)
        {
            int option = JOptionPane.showConfirmDialog(this, "Do you want to save changes?", "Save", JOptionPane.YES_NO_CANCEL_OPTION);
            if (option == JOptionPane.YES_OPTION) {
                saveToFile(false);
            } else if (option == JOptionPane.CANCEL_OPTION) {
                return;
            }
        }
        mainTextArea.setText("");
        currentFile = null;
        setTitle("Untitled - Notepad");
        fileChanged = false;
        updateStatusBar();
    }

    private void openFile() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            currentFile = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(currentFile))) {
                mainTextArea.read(reader, null);
                setTitle(currentFile.getName());
                fileChanged = false;
                updateStatusBar();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error opening file", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveToFile(boolean saveAs) {
        if (currentFile == null || saveAs) {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                currentFile = fileChooser.getSelectedFile();
            } else {
                return;
            }
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(currentFile))) {
            writer.write(mainTextArea.getText());
            setTitle(currentFile.getName());
            fileChanged = false;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving file", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void openApplication() {
        init();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Notepad().openApplication());
    }
}