// import javax.swing.*;
// import javax.swing.border.EmptyBorder;
// import javax.swing.event.DocumentEvent;
// import javax.swing.event.DocumentListener;
// import java.awt.*;
// import java.awt.event.*;
// import java.net.URI;
// import java.sql.*;
// import java.util.*;
// import java.util.List;

// public class ModernAutocompleteGUI extends JFrame {
//     private Trie trie = new Trie();
//     private JTextField inputField;
//     private DefaultListModel<String> suggestionListModel;
//     private JList<String> suggestionList;
//     private Connection dbConnection;
//     private boolean isDarkMode = false;
//     private final Color lightBackground = new Color(245, 245, 245);
//     private final Color lightForeground = Color.DARK_GRAY;
//     private final Color lightBorderColor = new Color(180, 180, 180);
//     private final Color lightHeadingBackground = new Color(240, 240, 240);
//     private final Color darkBackground = new Color(45, 45, 45);
//     private final Color darkForeground = new Color(230, 230, 230);
//     private final Color darkBorderColor = new Color(100, 100, 100);
//     private final Color darkHeadingBackground = new Color(60, 60, 60);
//     private JPanel centerPanel;
//     private JPanel bottomPanel;
//     private JLabel headingLabel;
//     private JButton historyButton;
//     private JButton themeToggleButton;
//     private JButton searchButton;
//     private JPanel inputPanel;
//     private JComboBox<SearchCategory> categoryComboBox;

//     private enum SearchCategory {
//         WEB("Web", ""),
//         IMAGES("Images", "isch"),
//         NEWS("News", "nws"),
//         VIDEOS("Videos", "vid"),
//         MAPS("Maps", "map");

//         private final String displayName;
//         private final String tbmParam;

//         SearchCategory(String displayName, String tbmParam) {
//             this.displayName = displayName;
//             this.tbmParam = tbmParam;
//         }
//         @Override
//         public String toString() {
//             return displayName;
//         }
//         public String getTbmParam() {
//             return tbmParam;
//         }
//     }

//     public ModernAutocompleteGUI() {
//         setupDatabase();
//         if (!showAuthenticationDialog()) {
//             System.exit(0);
//         }

//         setTitle("🔍 Smart Autocomplete System");
//         setSize(750, 600);
//         setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//         setLocationRelativeTo(null);
//         isDarkMode = false;
//         getContentPane().setBackground(lightBackground);
//         setLayout(new BorderLayout(10, 10));

//         loadSampleWords();

//         headingLabel = new JLabel("Type to search");
//         headingLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
//         headingLabel.setHorizontalAlignment(SwingConstants.CENTER);
//         headingLabel.setBorder(new EmptyBorder(10, 10, 0, 10));
//         headingLabel.setOpaque(true);
//         headingLabel.setBackground(lightHeadingBackground);
//         headingLabel.setForeground(lightForeground);
//         add(headingLabel, BorderLayout.NORTH);

//         inputField = new JTextField();
//         inputField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
//         inputField.setBorder(BorderFactory.createCompoundBorder(
//                 BorderFactory.createLineBorder(lightBorderColor, 1, true),
//                 new EmptyBorder(10, 15, 10, 15)));
//         inputField.setBackground(Color.WHITE);
//         inputField.setForeground(lightForeground);

//         categoryComboBox = new JComboBox<>(SearchCategory.values());
//         categoryComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
//         categoryComboBox.setFocusable(false);
//         categoryComboBox.setPreferredSize(new Dimension(110, 38));

//         suggestionListModel = new DefaultListModel<>();
//         suggestionList = new JList<>(suggestionListModel);
//         suggestionList.setFont(new Font("Segoe UI", Font.PLAIN, 16));
//         suggestionList.setCellRenderer(new NoIconListRenderer());
//         JScrollPane scrollPane = new JScrollPane(suggestionList);
//         scrollPane.setBorder(new EmptyBorder(10, 15, 10, 15));
//         scrollPane.setPreferredSize(new Dimension(600, 350));

//         searchButton = new JButton("Search");
//         searchButton.setFont(new Font("Segoe UI", Font.PLAIN, 16));

//         historyButton = new JButton("View Search History");
//         historyButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));

//         themeToggleButton = new JButton("Switch to Dark Mode");
//         themeToggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));

//         inputPanel = new JPanel(new BorderLayout(5, 5));
//         inputPanel.setBorder(new EmptyBorder(0, 15, 0, 15));

//         JPanel rightInputPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
//         rightInputPanel.setOpaque(false);
//         rightInputPanel.add(categoryComboBox);
//         rightInputPanel.add(searchButton);

//         inputPanel.add(inputField, BorderLayout.CENTER);
//         inputPanel.add(rightInputPanel, BorderLayout.EAST);

//         bottomPanel = new JPanel();
//         bottomPanel.setBackground(getContentPane().getBackground());
//         bottomPanel.add(historyButton);
//         bottomPanel.add(themeToggleButton);

//         centerPanel = new JPanel(new BorderLayout(10, 10));
//         centerPanel.setBackground(getContentPane().getBackground());
//         centerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
//         centerPanel.add(inputPanel, BorderLayout.NORTH);
//         centerPanel.add(scrollPane, BorderLayout.CENTER);
//         add(centerPanel, BorderLayout.CENTER);
//         add(bottomPanel, BorderLayout.SOUTH);

        
//         inputField.getDocument().addDocumentListener(new DocumentListener() {
//             public void changedUpdate(DocumentEvent e) { updateSuggestions(); }
//             public void removeUpdate(DocumentEvent e) { updateSuggestions(); }
//             public void insertUpdate(DocumentEvent e) { updateSuggestions(); }
//         });

//         inputField.addKeyListener(new KeyAdapter() {
//             public void keyPressed(KeyEvent e) {
//                 if (e.getKeyCode() == KeyEvent.VK_DOWN) {
//                     if (!suggestionListModel.isEmpty()) {
//                         suggestionList.requestFocusInWindow();
//                         suggestionList.setSelectedIndex(0);
//                     }
//                 } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
//                     performSearch();
//                 }
//             }
//         });

//         suggestionList.addKeyListener(new KeyAdapter() {
//             public void keyPressed(KeyEvent e) {
//                 if (e.getKeyCode() == KeyEvent.VK_ENTER) {
//                     int index = suggestionList.getSelectedIndex();
//                     if (index != -1) {
//                         String selected = suggestionListModel.getElementAt(index);
//                         inputField.setText(selected);
//                         suggestionList.clearSelection();
//                         suggestionListModel.clear();
//                         inputField.requestFocusInWindow();
//                         performSearch();
//                     }
//                 } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
//                     suggestionList.clearSelection();
//                     suggestionListModel.clear();
//                     inputField.requestFocusInWindow();
//                 }
//             }
//         });

//         searchButton.addActionListener(e -> performSearch());
//         historyButton.addActionListener(e -> showSearchHistory());
//         themeToggleButton.addActionListener(e -> toggleTheme());

//         applyTheme();
//     }

//     private void toggleTheme() {
//         isDarkMode = !isDarkMode;
//         applyTheme();
//     }

//     private void applyTheme() {
//         Color bg, fg, borderCol, headingBg;
//         if (isDarkMode) {
//             bg = darkBackground;
//             fg = darkForeground;
//             borderCol = darkBorderColor;
//             headingBg = darkHeadingBackground;
//             themeToggleButton.setText("Switch to Light Mode");
//         } else {
//             bg = lightBackground;
//             fg = lightForeground;
//             borderCol = lightBorderColor;
//             headingBg = lightHeadingBackground;
//             themeToggleButton.setText("Switch to Dark Mode");
//         }
//         getContentPane().setBackground(bg);
//         centerPanel.setBackground(bg);
//         bottomPanel.setBackground(bg);
//         headingLabel.setBackground(headingBg);
//         headingLabel.setForeground(fg);

//         inputField.setBackground(isDarkMode ? new Color(70, 70, 70) : Color.WHITE);
//         inputField.setForeground(fg);
//         inputField.setCaretColor(fg);
//         inputField.setBorder(BorderFactory.createCompoundBorder(
//                 BorderFactory.createLineBorder(borderCol, 1, true),
//                 new EmptyBorder(10, 15, 10, 15)));

//         suggestionList.setBackground(isDarkMode ? new Color(60, 60, 60) : Color.WHITE);
//         suggestionList.setForeground(fg);
//         suggestionList.repaint();

//         inputPanel.setBackground(bg);

//         searchButton.setBackground(isDarkMode ? new Color(80, 80, 80) : UIManager.getColor("Button.background"));
//         searchButton.setForeground(fg);

//         historyButton.setBackground(isDarkMode ? new Color(80, 80, 80) : UIManager.getColor("Button.background"));
//         historyButton.setForeground(fg);

//         themeToggleButton.setBackground(isDarkMode ? new Color(80, 80, 80) : UIManager.getColor("Button.background"));
//         themeToggleButton.setForeground(fg);

//         categoryComboBox.setBackground(isDarkMode ? new Color(80, 80, 80) : Color.WHITE);
//         categoryComboBox.setForeground(fg);
//     }

//     private boolean showAuthenticationDialog() {
//         try {
//             Statement stmt = dbConnection.createStatement();
//             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS count FROM users");
//             int userCount = 0;
//             if(rs.next()) {
//                 userCount = rs.getInt("count");
//             }
//             rs.close();
//             stmt.close();
//             if (userCount == 0) {
//                 return showRegistrationDialog();
//             } else {
//                 return showLoginDialog();
//             }
//         } catch (SQLException e) {
//             e.printStackTrace();
//             JOptionPane.showMessageDialog(this, "Database error during authentication: " + e.getMessage());
//             return false;
//         }
//     }

//     private boolean showRegistrationDialog() {
//         JTextField userField = new JTextField();
//         JPasswordField passField = new JPasswordField();
//         JPasswordField passConfirmField = new JPasswordField();

//         JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
//         panel.add(new JLabel("New username:"));
//         panel.add(userField);
//         panel.add(new JLabel("Password:"));
//         panel.add(passField);
//         panel.add(new JLabel("Confirm password:"));
//         panel.add(passConfirmField);

//         int result = JOptionPane.showConfirmDialog(null, panel, "📝 Register New User", JOptionPane.OK_CANCEL_OPTION);
//         if (result == JOptionPane.OK_OPTION) {
//             String username = userField.getText().trim();
//             String password = new String(passField.getPassword());
//             String confirmPassword = new String(passConfirmField.getPassword());

//             if (username.isEmpty()) {
//                 JOptionPane.showMessageDialog(this, "Username cannot be empty.");
//                 return showRegistrationDialog();
//             }
//             if (!password.equals(confirmPassword)) {
//                 JOptionPane.showMessageDialog(this, "Passwords do not match.");
//                 return showRegistrationDialog();
//             }
//             if (password.isEmpty()) {
//                 JOptionPane.showMessageDialog(this, "Password cannot be empty.");
//                 return showRegistrationDialog();
//             }
//             try {
//                 PreparedStatement ps = dbConnection.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)");
//                 ps.setString(1, username);
//                 ps.setString(2, password);
//                 ps.executeUpdate();
//                 ps.close();
//                 JOptionPane.showMessageDialog(this, "Registration successful! Please login.");
//                 return showLoginDialog();
//             } catch (SQLException e) {
//                 JOptionPane.showMessageDialog(this, "Error registering user: " + e.getMessage());
//                 return false;
//             }
//         }
//         return false;
//     }

//     private boolean showLoginDialog() {
//         JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
//         JLabel userLabel = new JLabel("Username:");
//         JLabel passLabel = new JLabel("Password:");
//         JTextField userField = new JTextField();
//         JPasswordField passField = new JPasswordField();

//         panel.add(userLabel);
//         panel.add(userField);
//         panel.add(passLabel);
//         panel.add(passField);

//         int result = JOptionPane.showConfirmDialog(null, panel, "🔐 Login", JOptionPane.OK_CANCEL_OPTION);
//         if (result == JOptionPane.OK_OPTION) {
//             String username = userField.getText().trim();
//             String password = new String(passField.getPassword());

//             if (username.isEmpty() || password.isEmpty()) {
//                 JOptionPane.showMessageDialog(this, "Username and password cannot be empty.");
//                 return showLoginDialog();
//             }

//             try {
//                 PreparedStatement ps = dbConnection.prepareStatement("SELECT password FROM users WHERE username = ?");
//                 ps.setString(1, username);
//                 ResultSet rs = ps.executeQuery();
//                 boolean authenticated = false;
//                 if (rs.next()) {
//                     String storedPassword = rs.getString("password");
//                     authenticated = storedPassword.equals(password);
//                 }
//                 rs.close();
//                 ps.close();
//                 if (!authenticated) {
//                     JOptionPane.showMessageDialog(this, "Invalid username or password.");
//                     return showLoginDialog();
//                 }
//                 return true;
//             } catch (SQLException e) {
//                 e.printStackTrace();
//                 JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
//                 return false;
//             }
//         }
//         return false;
//     }

//     private void updateSuggestions() {
//         String input = inputField.getText().toLowerCase();
//         suggestionListModel.clear();
//         if (!input.isEmpty()) {
//             Vector<String> trieMatches = trie.autocomplete(input);
//             List<String> historyMatches = loadSearchHistoryMatchingPrefix(input);
//             LinkedHashSet<String> combinedSuggestions = new LinkedHashSet<>();
//             combinedSuggestions.addAll(historyMatches); 
//             combinedSuggestions.addAll(trieMatches);    
//             int count = 0;
//             for (String suggestion : combinedSuggestions) {
//                 suggestionListModel.addElement(suggestion);
//                 count++;
//                 if (count >= 20) break;
//             }
//         }
//     }

//     private List<String> loadSearchHistoryMatchingPrefix(String prefix) {
//         List<String> matches = new ArrayList<>();
//         if (prefix == null || prefix.isEmpty()) return matches;
//         try {
//             PreparedStatement ps = dbConnection.prepareStatement(
//                 "SELECT DISTINCT term FROM searches WHERE LOWER(term) LIKE ? ORDER BY search_time DESC LIMIT 20");
//             ps.setString(1, prefix + "%");
//             ResultSet rs = ps.executeQuery();
//             while (rs.next()) {
//                 matches.add(rs.getString("term"));
//             }
//             rs.close();
//             ps.close();
//         } catch (SQLException e) {
//             e.printStackTrace();
//         }
//         return matches;
//     }

//     private void loadSampleWords() {
//         String[] words = {
//             "apple", "application", "apply", "banana", "band", "cat",
//             "car", "carbon", "dog", "door", "elephant", "ear",
//             "fan", "fantasy", "goat", "good", "house", "home",
//             "ice", "idea", "jam", "jungle", "kite", "king",
//             "lion", "lamp", "moon", "monkey", "nest", "night",
//             "orange", "oven", "pen", "pencil", "queen", "quiet",
//             "rose", "robot", "sun", "star", "tree", "table",
//             "umbrella", "van", "water", "window", "xylophone", "yellow",
//             "zebra", "zoo"
//         };
//         for (String word : words) {
//             trie.insert(word);
//         }
//     }

//     private void setupDatabase() {
//         try {
//             Class.forName("org.sqlite.JDBC");
//         } catch (ClassNotFoundException e) {
//             JOptionPane.showMessageDialog(this,
//                     "SQLite JDBC driver not found. Please ensure sqlite-jdbc jar is in your classpath.");
//             System.exit(1);
//         }

//         try {
//             dbConnection = DriverManager.getConnection("jdbc:sqlite:search_history");

//             try (Statement stmt = dbConnection.createStatement()) {
//                 stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
//                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
//                         "username TEXT UNIQUE NOT NULL," +
//                         "password TEXT NOT NULL" +
//                         ")");
//                 stmt.execute("CREATE TABLE IF NOT EXISTS searches (" +
//                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
//                         "term TEXT NOT NULL," +
//                         "search_time DATETIME DEFAULT CURRENT_TIMESTAMP" +
//                         ")");
//             }
//         } catch (SQLException e) {
//             JOptionPane.showMessageDialog(this,
//                     "Failed to initialize database: " + e.getClass().getSimpleName() + ": " + e.getMessage());
//             System.exit(1);
//         }
//     }

//     private void saveSearchToDatabase(String term) {
//         if (term == null || term.trim().isEmpty()) return;
//         try {
//             PreparedStatement ps = dbConnection.prepareStatement("INSERT INTO searches (term) VALUES (?)");
//             ps.setString(1, term.trim());
//             ps.executeUpdate();
//             ps.close();
//         } catch (SQLException e) {
//             e.printStackTrace();
//         }
//     }

//     private void showSearchHistory() {
//         JDialog historyDialog = new JDialog(this, "🔍 Search History", true);
//         historyDialog.setSize(500, 400);
//         historyDialog.setLocationRelativeTo(this);

//         DefaultListModel<String> historyModel = new DefaultListModel<>();
//         JList<String> historyList = new JList<>(historyModel);
//         historyList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
//         JScrollPane scrollPane = new JScrollPane(historyList);

//         try {
//             Statement stmt = dbConnection.createStatement();
//             ResultSet rs = stmt.executeQuery("SELECT id, term, search_time FROM searches ORDER BY id DESC");
//             Map<String, Integer> entryToIdMap = new HashMap<>();
//             while (rs.next()) {
//                 int id = rs.getInt("id");
//                 String term = rs.getString("term");
//                 String time = rs.getString("search_time");
//                 String displayString = time + " - " + term;
//                 historyModel.addElement(displayString);
//                 entryToIdMap.put(displayString, id);
//             }
//             rs.close();
//             stmt.close();

//             JButton deleteButton = new JButton("Delete Selected");
//             deleteButton.setEnabled(false);

//             historyList.addListSelectionListener(e -> deleteButton.setEnabled(historyList.getSelectedIndex() != -1));

//             deleteButton.addActionListener(e -> {
//                 String selected = historyList.getSelectedValue();
//                 if (selected != null) {
//                     Integer delId = entryToIdMap.get(selected);
//                     if (delId != null) {
//                         int confirm = JOptionPane.showConfirmDialog(historyDialog,
//                                 "Are you sure you want to delete this history entry?",
//                                 "Confirm Deletion", JOptionPane.YES_NO_OPTION);
//                         if (confirm == JOptionPane.YES_OPTION) {
//                             try {
//                                 PreparedStatement ps = dbConnection.prepareStatement("DELETE FROM searches WHERE id = ?");
//                                 ps.setInt(1, delId);
//                                 ps.executeUpdate();
//                                 ps.close();
//                                 historyModel.removeElement(selected);
//                                 entryToIdMap.remove(selected);
//                             } catch (SQLException ex) {
//                                 ex.printStackTrace();
//                                 JOptionPane.showMessageDialog(historyDialog,
//                                         "Error deleting history entry: " + ex.getMessage());
//                             }
//                         }
//                     }
//                 }
//             });

//             JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
//             bottomPanel.add(deleteButton);

//             historyDialog.setLayout(new BorderLayout());
//             historyDialog.add(scrollPane, BorderLayout.CENTER);
//             historyDialog.add(bottomPanel, BorderLayout.SOUTH);

//             historyDialog.setVisible(true);

//         } catch (SQLException e) {
//             e.printStackTrace();
//             JOptionPane.showMessageDialog(this, "Failed to load search history: " + e.getMessage());
//         }
//     }

//     private void performSearch() {
//         String term = inputField.getText().trim();
//         if (term.isEmpty()) {
//             JOptionPane.showMessageDialog(this, "Please enter a term to search.");
//             return;
//         }
//         saveSearchToDatabase(term);
//         suggestionListModel.clear();

//         try {
//             String query = java.net.URLEncoder.encode(term, "UTF-8");
//             SearchCategory selectedCategory = (SearchCategory) categoryComboBox.getSelectedItem();

//             String url;
//             if (selectedCategory == SearchCategory.MAPS) {
//                 url = "https://www.google.com/maps/search/" + query;
//             } else {
//                 String tbmParam = selectedCategory != null && !selectedCategory.getTbmParam().isEmpty()
//                         ? "&tbm=" + selectedCategory.getTbmParam() : "";
//                 url = "https://www.google.com/search?q=" + query + tbmParam;
//             }

//             Desktop desktop = Desktop.getDesktop();
//             if (desktop.isSupported(Desktop.Action.BROWSE)) {
//                 desktop.browse(new URI(url));
//             } else {
//                 JOptionPane.showMessageDialog(this, "Desktop browsing not supported.");
//             }
//         } catch (Exception e) {
//             JOptionPane.showMessageDialog(this, "Failed to open browser: " + e.getMessage());
//         }
//     }

//     public static void main(String[] args) {
//         SwingUtilities.invokeLater(() -> new ModernAutocompleteGUI().setVisible(true));
//     }
// }

// class Trie {
//     private TrieNode root;

//     public Trie() {
//         root = new TrieNode();
//     }

//     public void insert(String word) {
//         TrieNode node = root;
//         for (int i = 0; i < word.length(); i++) {
//             char c = word.charAt(i);
//             node.children.putIfAbsent(c, new TrieNode());
//             node = node.children.get(c);
//         }
//         node.isWord = true;
//     }

//     public Vector<String> autocomplete(String prefix) {
//         Vector<String> results = new Vector<>();
//         TrieNode node = root;
//         for (int i = 0; i < prefix.length(); i++) {
//             char c = prefix.charAt(i);
//             if (!node.children.containsKey(c)) {
//                 return results;
//             }
//             node = node.children.get(c);
//         }
//         findAllWords(node, prefix, results);
//         return results;
//     }

//     private void findAllWords(TrieNode node, String prefix, Vector<String> results) {
//         if (node.isWord) {
//             results.add(prefix);
//         }
//         for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
//             findAllWords(entry.getValue(), prefix + entry.getKey(), results);
//         }
//     }

//     private static class TrieNode {
//         Map<Character, TrieNode> children = new HashMap<>();
//         boolean isWord = false;
//     }
// }
// class NoIconListRenderer extends DefaultListCellRenderer {
//     public Component getListCellRendererComponent(JList<?> list, Object value,
//                                                   int index, boolean isSelected, boolean cellHasFocus) {
//         JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
//         label.setBorder(new EmptyBorder(5, 5, 5, 5));
//         return label;
//     }
// }



import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.net.URI;
import java.sql.*;
import java.util.*;
import java.util.List;

public class ModernAutocompleteGUI extends JFrame {
    private Trie trie = new Trie();
    private JTextField inputField;
    private DefaultListModel<String> suggestionListModel;
    private JList<String> suggestionList;
    private Connection dbConnection;
    private boolean isDarkMode = false;
    private final Color lightBackground = new Color(245, 245, 245);
    private final Color lightForeground = Color.DARK_GRAY;
    private final Color lightBorderColor = new Color(180, 180, 180);
    private final Color lightHeadingBackground = new Color(240, 240, 240);
    private final Color darkBackground = new Color(45, 45, 45);
    private final Color darkForeground = new Color(230, 230, 230);
    private final Color darkBorderColor = new Color(100, 100, 100);
    private final Color darkHeadingBackground = new Color(60, 60, 60);
    private JPanel centerPanel;
    private JPanel bottomPanel;
    private JLabel headingLabel;
    private JButton historyButton;
    private JButton themeToggleButton;
    private JButton searchButton;
    private JPanel inputPanel;
    private JComboBox<SearchCategory> categoryComboBox;

    private enum SearchCategory {
        WEB("Web", ""),
        IMAGES("Images", "isch"),
        NEWS("News", "nws"),
        VIDEOS("Videos", "vid"),
        MAPS("Maps", "map");

        private final String displayName;
        private final String tbmParam;

        SearchCategory(String displayName, String tbmParam) {
            this.displayName = displayName;
            this.tbmParam = tbmParam;
        }
        @Override
        public String toString() {
            return displayName;
        }
        public String getTbmParam() {
            return tbmParam;
        }
    }

    public ModernAutocompleteGUI() {
        setupDatabase();
        if (!showAuthenticationDialog()) {
            System.exit(0);
        }

        setTitle("🔍 Smart Autocomplete System");
        setSize(750, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        isDarkMode = false;
        getContentPane().setBackground(lightBackground);
        setLayout(new BorderLayout(10, 10));

        loadSampleWords();

        headingLabel = new JLabel("Type to search");
        headingLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        headingLabel.setBorder(new EmptyBorder(10, 10, 0, 10));
        headingLabel.setOpaque(true);
        headingLabel.setBackground(lightHeadingBackground);
        headingLabel.setForeground(lightForeground);
        add(headingLabel, BorderLayout.NORTH);

        inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(lightBorderColor, 1, true),
                new EmptyBorder(10, 15, 10, 15)));
        inputField.setBackground(Color.WHITE);
        inputField.setForeground(lightForeground);

        categoryComboBox = new JComboBox<>(SearchCategory.values());
        categoryComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        categoryComboBox.setFocusable(false);
        categoryComboBox.setPreferredSize(new Dimension(110, 38));

        suggestionListModel = new DefaultListModel<>();
        suggestionList = new JList<>(suggestionListModel);
        suggestionList.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        suggestionList.setCellRenderer(new NoIconListRenderer());
        JScrollPane scrollPane = new JScrollPane(suggestionList);
        scrollPane.setBorder(new EmptyBorder(10, 15, 10, 15));
        scrollPane.setPreferredSize(new Dimension(600, 350));

        searchButton = new JButton("Search");
        searchButton.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        historyButton = new JButton("View Search History");
        historyButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        themeToggleButton = new JButton("Switch to Dark Mode");
        themeToggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBorder(new EmptyBorder(0, 15, 0, 15));

        JPanel rightInputPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightInputPanel.setOpaque(false);
        rightInputPanel.add(categoryComboBox);
        rightInputPanel.add(searchButton);

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(rightInputPanel, BorderLayout.EAST);

        bottomPanel = new JPanel();
        bottomPanel.setBackground(getContentPane().getBackground());
        bottomPanel.add(historyButton);
        bottomPanel.add(themeToggleButton);

        centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(getContentPane().getBackground());
        centerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        centerPanel.add(inputPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        inputField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { updateSuggestions(); }
            public void removeUpdate(DocumentEvent e) { updateSuggestions(); }
            public void insertUpdate(DocumentEvent e) { updateSuggestions(); }
        });

        inputField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    if (!suggestionListModel.isEmpty()) {
                        suggestionList.requestFocusInWindow();
                        suggestionList.setSelectedIndex(0);
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performSearch();
                }
            }
        });

        suggestionList.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    int index = suggestionList.getSelectedIndex();
                    if (index != -1) {
                        String selected = suggestionListModel.getElementAt(index);
                        inputField.setText(selected);
                        suggestionList.clearSelection();
                        suggestionListModel.clear();
                        inputField.requestFocusInWindow();
                        performSearch();
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    suggestionList.clearSelection();
                    suggestionListModel.clear();
                    inputField.requestFocusInWindow();
                }
            }
        });

        searchButton.addActionListener(e -> performSearch());
        historyButton.addActionListener(e -> showSearchHistory());
        themeToggleButton.addActionListener(e -> toggleTheme());

        applyTheme();
    }

    private void toggleTheme() {
        isDarkMode = !isDarkMode;
        applyTheme();
    }

    private void applyTheme() {
        Color bg, fg, borderCol, headingBg;
        if (isDarkMode) {
            bg = darkBackground;
            fg = darkForeground;
            borderCol = darkBorderColor;
            headingBg = darkHeadingBackground;
            themeToggleButton.setText("Switch to Light Mode");
        } else {
            bg = lightBackground;
            fg = lightForeground;
            borderCol = lightBorderColor;
            headingBg = lightHeadingBackground;
            themeToggleButton.setText("Switch to Dark Mode");
        }
        getContentPane().setBackground(bg);
        centerPanel.setBackground(bg);
        bottomPanel.setBackground(bg);
        headingLabel.setBackground(headingBg);
        headingLabel.setForeground(fg);

        inputField.setBackground(isDarkMode ? new Color(70, 70, 70) : Color.WHITE);
        inputField.setForeground(fg);
        inputField.setCaretColor(fg);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderCol, 1, true),
                new EmptyBorder(10, 15, 10, 15)));

        suggestionList.setBackground(isDarkMode ? new Color(60, 60, 60) : Color.WHITE);
        suggestionList.setForeground(fg);
        suggestionList.repaint();

        inputPanel.setBackground(bg);

        searchButton.setBackground(isDarkMode ? new Color(80, 80, 80) : UIManager.getColor("Button.background"));
        searchButton.setForeground(fg);

        historyButton.setBackground(isDarkMode ? new Color(80, 80, 80) : UIManager.getColor("Button.background"));
        historyButton.setForeground(fg);

        themeToggleButton.setBackground(isDarkMode ? new Color(80, 80, 80) : UIManager.getColor("Button.background"));
        themeToggleButton.setForeground(fg);

        categoryComboBox.setBackground(isDarkMode ? new Color(80, 80, 80) : Color.WHITE);
        categoryComboBox.setForeground(fg);
    }

    private boolean showAuthenticationDialog() {
        while (true) {
            JTextField userField = new JTextField();
            JPasswordField passField = new JPasswordField();
            JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
            panel.add(new JLabel("Username:"));
            panel.add(userField);
            panel.add(new JLabel("Password:"));
            panel.add(passField);

            JButton registerButton = new JButton("Register");
            JButton loginButton = new JButton("Login");

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonPanel.add(loginButton);
            buttonPanel.add(registerButton);

            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.add(panel, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            JDialog authDialog = new JDialog(this, "🔐 Login or Register", true);
            authDialog.getContentPane().add(mainPanel);
            authDialog.pack();
            authDialog.setLocationRelativeTo(null);

            final boolean[] result = {false};
            final boolean[] closeWindow = {false};

            ActionListener loginAction = e -> {
                String username = userField.getText().trim();
                String password = new String(passField.getPassword());
                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(authDialog, "Username and password cannot be empty.");
                    return;
                }
                if (authenticateUser(username, password)) {
                    result[0] = true;
                    authDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(authDialog, "Invalid username or password.");
                }
            };

            loginButton.addActionListener(loginAction);
            userField.addActionListener(loginAction);
            passField.addActionListener(loginAction);

            registerButton.addActionListener(e -> {
                if (showRegistrationDialog()) {
                    // After successful registration, try to log in the new user
                    // or let the loop continue for the user to manually log in.
                    // For simplicity, let's just dispose and let the loop run again.
                    authDialog.dispose();
                }
            });

            authDialog.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    closeWindow[0] = true;
                }
            });

            authDialog.setVisible(true);

            if (closeWindow[0]) {
                return false;
            }
            if (result[0]) {
                return true;
            }
        }
    }

    private boolean authenticateUser(String username, String password) {
        try {
            PreparedStatement ps = dbConnection.prepareStatement("SELECT password FROM users WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            boolean authenticated = false;
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                authenticated = storedPassword.equals(password);
            }
            rs.close();
            ps.close();
            return authenticated;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
            return false;
        }
    }

    private boolean showRegistrationDialog() {
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JPasswordField passConfirmField = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("New username:"));
        panel.add(userField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);
        panel.add(new JLabel("Confirm password:"));
        panel.add(passConfirmField);

        int result = JOptionPane.showConfirmDialog(null, panel, "📝 Register New User", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());
            String confirmPassword = new String(passConfirmField.getPassword());

            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username cannot be empty.");
                return showRegistrationDialog();
            }
            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match.");
                return showRegistrationDialog();
            }
            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Password cannot be empty.");
                return showRegistrationDialog();
            }
            try {
                PreparedStatement ps = dbConnection.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)");
                ps.setString(1, username);
                ps.setString(2, password);
                ps.executeUpdate();
                ps.close();
                JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.");
                return true;
            } catch (SQLException e) {
                if (e.getMessage().contains("UNIQUE constraint failed")) {
                    JOptionPane.showMessageDialog(this, "Username already exists. Please choose a different one.");
                } else {
                    JOptionPane.showMessageDialog(this, "Error registering user: " + e.getMessage());
                }
                return showRegistrationDialog();
            }
        }
        return false;
    }

    private void updateSuggestions() {
        String input = inputField.getText().toLowerCase();
        suggestionListModel.clear();
        if (!input.isEmpty()) {
            Vector<String> trieMatches = trie.autocomplete(input);
            List<String> historyMatches = loadSearchHistoryMatchingPrefix(input);
            LinkedHashSet<String> combinedSuggestions = new LinkedHashSet<>();
            combinedSuggestions.addAll(historyMatches);
            combinedSuggestions.addAll(trieMatches);
            int count = 0;
            for (String suggestion : combinedSuggestions) {
                suggestionListModel.addElement(suggestion);
                count++;
                if (count >= 20) break;
            }
        }
    }

    private List<String> loadSearchHistoryMatchingPrefix(String prefix) {
        List<String> matches = new ArrayList<>();
        if (prefix == null || prefix.isEmpty()) return matches;
        try {
            PreparedStatement ps = dbConnection.prepareStatement(
                "SELECT DISTINCT term FROM searches WHERE LOWER(term) LIKE ? ORDER BY search_time DESC LIMIT 20");
            ps.setString(1, prefix + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                matches.add(rs.getString("term"));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return matches;
    }

    private void loadSampleWords() {
        String[] words = {
            "apple", "application", "apply", "banana", "band", "cat",
            "car", "carbon", "dog", "door", "elephant", "ear",
            "fan", "fantasy", "goat", "good", "house", "home",
            "ice", "idea", "jam", "jungle", "kite", "king",
            "lion", "lamp", "moon", "monkey", "nest", "night",
            "orange", "oven", "pen", "pencil", "queen", "quiet",
            "rose", "robot", "sun", "star", "tree", "table",
            "umbrella", "van", "water", "window", "xylophone", "yellow",
            "zebra", "zoo"
        };
        for (String word : words) {
            trie.insert(word);
        }
    }

    private void setupDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this,
                    "SQLite JDBC driver not found. Please ensure sqlite-jdbc jar is in your classpath.");
            System.exit(1);
        }

        try {
            dbConnection = DriverManager.getConnection("jdbc:sqlite:search_history");

            try (Statement stmt = dbConnection.createStatement()) {
                stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "username TEXT UNIQUE NOT NULL," +
                        "password TEXT NOT NULL" +
                        ")");
                stmt.execute("CREATE TABLE IF NOT EXISTS searches (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "term TEXT NOT NULL," +
                        "search_time DATETIME DEFAULT CURRENT_TIMESTAMP" +
                        ")");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to initialize database: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            System.exit(1);
        }
    }

    private void saveSearchToDatabase(String term) {
        if (term == null || term.trim().isEmpty()) return;
        try {
            PreparedStatement ps = dbConnection.prepareStatement("INSERT INTO searches (term) VALUES (?)");
            ps.setString(1, term.trim());
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void showSearchHistory() {
        JDialog historyDialog = new JDialog(this, "🔍 Search History", true);
        historyDialog.setSize(500, 400);
        historyDialog.setLocationRelativeTo(this);

        DefaultListModel<String> historyModel = new DefaultListModel<>();
        JList<String> historyList = new JList<>(historyModel);
        historyList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(historyList);

        try {
            Statement stmt = dbConnection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, term, search_time FROM searches ORDER BY id DESC");
            Map<String, Integer> entryToIdMap = new HashMap<>();
            while (rs.next()) {
                int id = rs.getInt("id");
                String term = rs.getString("term");
                String time = rs.getString("search_time");
                String displayString = time + " - " + term;
                historyModel.addElement(displayString);
                entryToIdMap.put(displayString, id);
            }
            rs.close();
            stmt.close();

            JButton deleteButton = new JButton("Delete Selected");
            deleteButton.setEnabled(false);

            historyList.addListSelectionListener(e -> deleteButton.setEnabled(historyList.getSelectedIndex() != -1));

            deleteButton.addActionListener(e -> {
                String selected = historyList.getSelectedValue();
                if (selected != null) {
                    Integer delId = entryToIdMap.get(selected);
                    if (delId != null) {
                        int confirm = JOptionPane.showConfirmDialog(historyDialog,
                                "Are you sure you want to delete this history entry?",
                                "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                        if (confirm == JOptionPane.YES_OPTION) {
                            try {
                                PreparedStatement ps = dbConnection.prepareStatement("DELETE FROM searches WHERE id = ?");
                                ps.setInt(1, delId);
                                ps.executeUpdate();
                                ps.close();
                                historyModel.removeElement(selected);
                                entryToIdMap.remove(selected);
                            } catch (SQLException ex) {
                                ex.printStackTrace();
                                JOptionPane.showMessageDialog(historyDialog,
                                        "Error deleting history entry: " + ex.getMessage());
                            }
                        }
                    }
                }
            });

            JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            bottomPanel.add(deleteButton);

            historyDialog.setLayout(new BorderLayout());
            historyDialog.add(scrollPane, BorderLayout.CENTER);
            historyDialog.add(bottomPanel, BorderLayout.SOUTH);

            historyDialog.setVisible(true);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load search history: " + e.getMessage());
        }
    }

    private void performSearch() {
        String term = inputField.getText().trim();
        if (term.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a term to search.");
            return;
        }
        saveSearchToDatabase(term);
        suggestionListModel.clear();

        try {
            String query = java.net.URLEncoder.encode(term, "UTF-8");
            SearchCategory selectedCategory = (SearchCategory) categoryComboBox.getSelectedItem();

            String url;
            if (selectedCategory == SearchCategory.MAPS) {
                url = "https://www.google.com/maps/search/" + query;
            } else {
                String tbmParam = selectedCategory != null && !selectedCategory.getTbmParam().isEmpty()
                        ? "&tbm=" + selectedCategory.getTbmParam() : "";
                url = "https://www.google.com/search?q=" + query + tbmParam;
            }

            Desktop desktop = Desktop.getDesktop();
            if (desktop.isSupported(Desktop.Action.BROWSE)) {
                desktop.browse(new URI(url));
            } else {
                JOptionPane.showMessageDialog(this, "Desktop browsing not supported.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to open browser: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ModernAutocompleteGUI().setVisible(true));
    }
}

class Trie {
    private TrieNode root;

    public Trie() {
        root = new TrieNode();
    }

    public void insert(String word) {
        TrieNode node = root;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);
        }
        node.isWord = true;
    }

    public Vector<String> autocomplete(String prefix) {
        Vector<String> results = new Vector<>();
        TrieNode node = root;
        for (int i = 0; i < prefix.length(); i++) {
            char c = prefix.charAt(i);
            if (!node.children.containsKey(c)) {
                return results;
            }
            node = node.children.get(c);
        }
        findAllWords(node, prefix, results);
        return results;
    }

    private void findAllWords(TrieNode node, String prefix, Vector<String> results) {
        if (node.isWord) {
            results.add(prefix);
        }
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            findAllWords(entry.getValue(), prefix + entry.getKey(), results);
        }
    }

    private static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        boolean isWord = false;
    }
}
class NoIconListRenderer extends DefaultListCellRenderer {
    public Component getListCellRendererComponent(JList<?> list, Object value,
                                                  int index, boolean isSelected, boolean cellHasFocus) {
        JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        label.setBorder(new EmptyBorder(5, 5, 5, 5));
        return label;
    }
}

