import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;


public class LibraryApp extends JFrame {

  
    private DBHandler db;

   
    private JTable bookTable;
    private DefaultTableModel bookTableModel;
    private JTextField tfTitle, tfAuthor, tfISBN, tfCategory, tfBookSearch;
    private JButton btnAddBook, btnUpdateBook, btnDeleteBook, btnSearchBook, btnRefreshBooks;

    
    private JTable memberTable;
    private DefaultTableModel memberTableModel;
    private JTextField tfMemberName, tfMemberEmail, tfMemberSearch;
    private JButton btnAddMember, btnUpdateMember, btnDeleteMember, btnRefreshMembers, btnSearchMember;

    
    private JComboBox<String> cbBooksForIssue;
    private JComboBox<String> cbMembersForIssue;
    private JButton btnIssue, btnReturn;

    
    private JTable txnTable;
    private DefaultTableModel txnTableModel;

    public LibraryApp() {
        super("Library Management System");
        db = new DBHandler();
        db.init(); // create tables if not exists

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Books", createBooksPanel());
        tabs.addTab("Members", createMembersPanel());
        tabs.addTab("Issue / Return", createIssueReturnPanel());
        tabs.addTab("Transactions", createTransactionsPanel());

        add(tabs);

        
        refreshBooksTable();
        refreshMembersTable();
        refreshTransactionsTable();
        refreshIssueReturnCombos();
    }

   
    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Top form
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        tfTitle = new JTextField(20);
        tfAuthor = new JTextField(20);
        tfISBN = new JTextField(15);
        tfCategory = new JTextField(15);

        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("Title:"), c);
        c.gridx = 1;
        form.add(tfTitle, c);
        c.gridx = 2;
        form.add(new JLabel("Author:"), c);
        c.gridx = 3;
        form.add(tfAuthor, c);

        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("ISBN:"), c);
        c.gridx = 1;
        form.add(tfISBN, c);
        c.gridx = 2;
        form.add(new JLabel("Category:"), c);
        c.gridx = 3;
        form.add(tfCategory, c);

        btnAddBook = new JButton("Add Book");
        btnUpdateBook = new JButton("Update Book");
        btnDeleteBook = new JButton("Delete Book");
        btnRefreshBooks = new JButton("Refresh");
        tfBookSearch = new JTextField(20);
        btnSearchBook = new JButton("Search");

        JPanel buttons = new JPanel();
        buttons.add(btnAddBook);
        buttons.add(btnUpdateBook);
        buttons.add(btnDeleteBook);
        buttons.add(btnRefreshBooks);
        buttons.add(new JLabel("Search:"));
        buttons.add(tfBookSearch);
        buttons.add(btnSearchBook);

        panel.add(form, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.CENTER);

        // Table
        bookTableModel = new DefaultTableModel(new String[]{"ID", "Title", "Author", "ISBN", "Category", "Available"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        bookTable = new JTable(bookTableModel);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookTable.setAutoCreateRowSorter(true);
        bookTable.getColumnModel().getColumn(0).setPreferredWidth(40);

        panel.add(new JScrollPane(bookTable), BorderLayout.SOUTH);

        // Actions
        btnAddBook.addActionListener(e -> addBook());
        btnUpdateBook.addActionListener(e -> updateBook());
        btnDeleteBook.addActionListener(e -> deleteBook());
        btnRefreshBooks.addActionListener(e -> refreshBooksTable());
        btnSearchBook.addActionListener(e -> searchBooks());

        // Populate form when selecting row
        bookTable.getSelectionModel().addListSelectionListener(e -> onBookSelect());

        return panel;
    }

    private JPanel createMembersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        tfMemberName = new JTextField(20);
        tfMemberEmail = new JTextField(20);
        tfMemberSearch = new JTextField(20);

        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("Name:"), c);
        c.gridx = 1;
        form.add(tfMemberName, c);
        c.gridx = 2;
        form.add(new JLabel("Email:"), c);
        c.gridx = 3;
        form.add(tfMemberEmail, c);

        btnAddMember = new JButton("Add Member");
        btnUpdateMember = new JButton("Update Member");
        btnDeleteMember = new JButton("Delete Member");
        btnRefreshMembers = new JButton("Refresh");
        btnSearchMember = new JButton("Search");

        JPanel buttons = new JPanel();
        buttons.add(btnAddMember);
        buttons.add(btnUpdateMember);
        buttons.add(btnDeleteMember);
        buttons.add(btnRefreshMembers);
        buttons.add(new JLabel("Search:"));
        buttons.add(tfMemberSearch);
        buttons.add(btnSearchMember);

        panel.add(form, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.CENTER);

        memberTableModel = new DefaultTableModel(new String[]{"ID", "Name", "Email"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        memberTable = new JTable(memberTableModel);
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        memberTable.setAutoCreateRowSorter(true);
        memberTable.getColumnModel().getColumn(0).setPreferredWidth(40);

        panel.add(new JScrollPane(memberTable), BorderLayout.SOUTH);

        // Actions
        btnAddMember.addActionListener(e -> addMember());
        btnUpdateMember.addActionListener(e -> updateMember());
        btnDeleteMember.addActionListener(e -> deleteMember());
        btnRefreshMembers.addActionListener(e -> refreshMembersTable());
        btnSearchMember.addActionListener(e -> searchMembers());

        memberTable.getSelectionModel().addListSelectionListener(e -> onMemberSelect());

        return panel;
    }

    private JPanel createIssueReturnPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        cbBooksForIssue = new JComboBox<>();
        cbMembersForIssue = new JComboBox<>();

        btnIssue = new JButton("Issue Book");
        btnReturn = new JButton("Return Book");

        c.gridx = 0; c.gridy = 0;
        p.add(new JLabel("Select Book (ID - Title - ISBN - Available):"), c);
        c.gridx = 1;
        p.add(cbBooksForIssue, c);

        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("Select Member (ID - Name):"), c);
        c.gridx = 1;
        p.add(cbMembersForIssue, c);

        c.gridx = 0; c.gridy = 2;
        p.add(btnIssue, c);
        c.gridx = 1;
        p.add(btnReturn, c);

        panel.add(p, BorderLayout.NORTH);

        btnIssue.addActionListener(e -> issueBook());
        btnReturn.addActionListener(e -> returnBook());

        return panel;
    }

    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        txnTableModel = new DefaultTableModel(new String[]{"ID", "BookID", "BookTitle", "MemberID", "MemberName", "Type", "Timestamp"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        txnTable = new JTable(txnTableModel);
        txnTable.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(txnTable), BorderLayout.CENTER);
        return panel;
    }

    // ---------- Book actions ----------
    private void addBook() {
        String title = tfTitle.getText().trim();
        String author = tfAuthor.getText().trim();
        String isbn = tfISBN.getText().trim();
        String category = tfCategory.getText().trim();

        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title, Author and ISBN are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Book b = new Book(title, author, isbn, category, true);
        boolean ok = db.insertBook(b);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Book added.");
            clearBookForm();
            refreshBooksTable();
            refreshIssueReturnCombos();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add book. ISBN may be duplicate.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBook() {
        int sel = bookTable.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Select a book to update.");
            return;
        }
        sel = bookTable.convertRowIndexToModel(sel);
        int id = (int) bookTableModel.getValueAt(sel, 0);

        String title = tfTitle.getText().trim();
        String author = tfAuthor.getText().trim();
        String isbn = tfISBN.getText().trim();
        String category = tfCategory.getText().trim();

        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title, Author and ISBN are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean ok = db.updateBook(new Book(id, title, author, isbn, category, true));
        if (ok) {
            JOptionPane.showMessageDialog(this, "Book updated.");
            refreshBooksTable();
            refreshIssueReturnCombos();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update book. ISBN may conflict.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteBook() {
        int sel = bookTable.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Select a book to delete.");
            return;
        }
        sel = bookTable.convertRowIndexToModel(sel);
        int id = (int) bookTableModel.getValueAt(sel, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected book?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        db.deleteBook(id);
        refreshBooksTable();
        refreshIssueReturnCombos();
    }

    private void searchBooks() {
        String q = tfBookSearch.getText().trim();
        java.util.List<Book> list = db.searchBooks(q);
        populateBooks(list);
    }

    private void refreshBooksTable() {
        java.util.List<Book> list = db.getAllBooks();
        populateBooks(list);
    }

    private void populateBooks(java.util.List<Book> books) {
        bookTableModel.setRowCount(0);
        for (Book b : books) {
            bookTableModel.addRow(new Object[]{b.id, b.title, b.author, b.isbn, b.category, b.available ? "Yes" : "No"});
        }
    }

    private void onBookSelect() {
        int sel = bookTable.getSelectedRow();
        if (sel == -1) return;
        sel = bookTable.convertRowIndexToModel(sel);
        tfTitle.setText((String) bookTableModel.getValueAt(sel, 1));
        tfAuthor.setText((String) bookTableModel.getValueAt(sel, 2));
        tfISBN.setText((String) bookTableModel.getValueAt(sel, 3));
        tfCategory.setText((String) bookTableModel.getValueAt(sel, 4));
    }

    private void clearBookForm() {
        tfTitle.setText("");
        tfAuthor.setText("");
        tfISBN.setText("");
        tfCategory.setText("");
    }

    // ---------- Member actions ----------
    private void addMember() {
        String name = tfMemberName.getText().trim();
        String email = tfMemberEmail.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Member m = new Member(name, email);
        boolean ok = db.insertMember(m);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Member added.");
            clearMemberForm();
            refreshMembersTable();
            refreshIssueReturnCombos();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add member.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateMember() {
        int sel = memberTable.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Select a member to update.");
            return;
        }
        sel = memberTable.convertRowIndexToModel(sel);
        int id = (int) memberTableModel.getValueAt(sel, 0);

        String name = tfMemberName.getText().trim();
        String email = tfMemberEmail.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean ok = db.updateMember(new Member(id, name, email));
        if (ok) {
            JOptionPane.showMessageDialog(this, "Member updated.");
            refreshMembersTable();
            refreshIssueReturnCombos();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update member.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteMember() {
        int sel = memberTable.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Select a member to delete.");
            return;
        }
        sel = memberTable.convertRowIndexToModel(sel);
        int id = (int) memberTableModel.getValueAt(sel, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected member?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        db.deleteMember(id);
        refreshMembersTable();
        refreshIssueReturnCombos();
    }

    private void refreshMembersTable() {
        java.util.List<Member> list = db.getAllMembers();
        populateMembers(list);
    }

    private void searchMembers() {
        String q = tfMemberSearch.getText().trim();
        java.util.List<Member> list = db.searchMembers(q);
        populateMembers(list);
    }

    private void populateMembers(java.util.List<Member> members) {
        memberTableModel.setRowCount(0);
        for (Member m : members) {
            memberTableModel.addRow(new Object[]{m.id, m.name, m.email});
        }
    }

    private void onMemberSelect() {
        int sel = memberTable.getSelectedRow();
        if (sel == -1) return;
        sel = memberTable.convertRowIndexToModel(sel);
        tfMemberName.setText((String) memberTableModel.getValueAt(sel, 1));
        tfMemberEmail.setText((String) memberTableModel.getValueAt(sel, 2));
    }

    private void clearMemberForm() {
        tfMemberName.setText("");
        tfMemberEmail.setText("");
    }

    // ---------- Issue / Return ----------
    private void refreshIssueReturnCombos() {
        if (cbBooksForIssue == null || cbMembersForIssue == null) return;

        cbBooksForIssue.removeAllItems();
        java.util.List<Book> books = db.getAllBooks();
        for (Book b : books) {
            String item = String.format("%d - %s - %s - %s", b.id, truncate(b.title, 20), b.isbn, b.available ? "Yes" : "No");
            cbBooksForIssue.addItem(item);
        }

        cbMembersForIssue.removeAllItems();
        java.util.List<Member> members = db.getAllMembers();
        for (Member m : members) {
            String item = String.format("%d - %s", m.id, truncate(m.name, 20));
            cbMembersForIssue.addItem(item);
        }
    }

    private String truncate(String s, int len) {
        if (s == null) return "";
        return s.length() <= len ? s : s.substring(0, len - 3) + "...";
    }

    private void issueBook() {
        if (cbBooksForIssue.getSelectedItem() == null || cbMembersForIssue.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Select book and member.");
            return;
        }
        int bookId = parseIdFromCombo((String) cbBooksForIssue.getSelectedItem());
        int memberId = parseIdFromCombo((String) cbMembersForIssue.getSelectedItem());

        Book b = db.getBookById(bookId);
        if (b == null) {
            JOptionPane.showMessageDialog(this, "Book not found.");
            return;
        }
        if (!b.available) {
            JOptionPane.showMessageDialog(this, "Book is currently not available.");
            return;
        }

        boolean ok = db.issueBook(bookId, memberId);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Book issued.");
            refreshBooksTable();
            refreshTransactionsTable();
            refreshIssueReturnCombos();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to issue book.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void returnBook() {
        if (cbBooksForIssue.getSelectedItem() == null || cbMembersForIssue.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Select book and member.");
            return;
        }
        int bookId = parseIdFromCombo((String) cbBooksForIssue.getSelectedItem());
        int memberId = parseIdFromCombo((String) cbMembersForIssue.getSelectedItem());

        Book b = db.getBookById(bookId);
        if (b == null) {
            JOptionPane.showMessageDialog(this, "Book not found.");
            return;
        }
        boolean ok = db.returnBook(bookId, memberId);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Book returned.");
            refreshBooksTable();
            refreshTransactionsTable();
            refreshIssueReturnCombos();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to return book.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int parseIdFromCombo(String s) {
        // combo format: "123 - Title - ISBN - Yes"
        if (s == null) return -1;
        String[] parts = s.split(" - ");
        try {
            return Integer.parseInt(parts[0].trim());
        } catch (Exception ex) {
            return -1;
        }
    }

    // ---------- Transactions ----------
    private void refreshTransactionsTable() {
        java.util.List<Object[]> txns = db.getAllTransactions();
        txnTableModel.setRowCount(0);
        for (Object[] r : txns) {
            txnTableModel.addRow(r);
        }
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Use system look and feel for nicer UI
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new LibraryApp().setVisible(true);
        });
    }

    // ---------- Models ----------
    static class Book {
        int id;
        String title;
        String author;
        String isbn;
        String category;
        boolean available;

        Book(int id, String title, String author, String isbn, String category, boolean available) {
            this.id = id; this.title = title; this.author = author; this.isbn = isbn; this.category = category; this.available = available;
        }

        Book(String title, String author, String isbn, String category, boolean available) {
            this(-1, title, author, isbn, category, available);
        }
    }

    static class Member {
        int id;
        String name;
        String email;

        Member(int id, String name, String email) { this.id = id; this.name = name; this.email = email; }
        Member(String name, String email) { this(-1, name, email); }
    }

    // ---------- DB Handler ----------
    static class DBHandler {
        private final String DB_URL = "jdbc:sqlite:library.db";
        private Connection conn;

        void init() {
            try {
                // LOAD DRIVER (this is the crucial fix)
                Class.forName("org.sqlite.JDBC");

                // Connect (will create library.db automatically in working directory)
                conn = DriverManager.getConnection(DB_URL);
                createTables();
            } catch (ClassNotFoundException cnfe) {
                cnfe.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "SQLite JDBC driver not found. Make sure sqlite-jdbc jar is on classpath.",
                        "DB Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Failed to connect to DB: " + e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        }

        private void createTables() throws SQLException {
            String createBooks =
                    "CREATE TABLE IF NOT EXISTS books (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "title TEXT NOT NULL," +
                            "author TEXT NOT NULL," +
                            "isbn TEXT NOT NULL UNIQUE," +
                            "category TEXT," +
                            "available INTEGER NOT NULL DEFAULT 1" +
                            ");";

            String createMembers =
                    "CREATE TABLE IF NOT EXISTS members (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "name TEXT NOT NULL," +
                            "email TEXT" +
                            ");";

            String createTxns =
                    "CREATE TABLE IF NOT EXISTS transactions (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "book_id INTEGER," +
                            "member_id INTEGER," +
                            "type TEXT," + // ISSUE or RETURN
                            "timestamp TEXT," +
                            "FOREIGN KEY(book_id) REFERENCES books(id)," +
                            "FOREIGN KEY(member_id) REFERENCES members(id)" +
                            ");";

            try (Statement st = conn.createStatement()) {
                st.execute(createBooks);
                st.execute(createMembers);
                st.execute(createTxns);
            }
        }

        // ---- Books CRUD ----
        boolean insertBook(Book b) {
            String sql = "INSERT INTO books(title, author, isbn, category, available) VALUES(?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, b.title);
                ps.setString(2, b.author);
                ps.setString(3, b.isbn);
                ps.setString(4, b.category);
                ps.setInt(5, b.available ? 1 : 0);
                ps.executeUpdate();
                return true;
            } catch (SQLException e) {
                return false;
            }
        }

        boolean updateBook(Book b) {
            String sql = "UPDATE books SET title=?, author=?, isbn=?, category=? WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, b.title);
                ps.setString(2, b.author);
                ps.setString(3, b.isbn);
                ps.setString(4, b.category);
                ps.setInt(5, b.id);
                ps.executeUpdate();
                return true;
            } catch (SQLException e) {
                return false;
            }
        }

        void deleteBook(int id) {
            String sql = "DELETE FROM books WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        java.util.List<Book> getAllBooks() {
            java.util.List<Book> list = new ArrayList<>();
            String sql = "SELECT id, title, author, isbn, category, available FROM books";
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    list.add(new Book(rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("isbn"),
                            rs.getString("category"),
                            rs.getInt("available") == 1));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return list;
        }

        java.util.List<Book> searchBooks(String q) {
            java.util.List<Book> list = new ArrayList<>();
            if (q == null || q.isEmpty()) return getAllBooks();
            String like = "%" + q + "%";
            String sql = "SELECT id, title, author, isbn, category, available FROM books WHERE title LIKE ? OR author LIKE ? OR isbn LIKE ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(new Book(rs.getInt("id"),
                                rs.getString("title"),
                                rs.getString("author"),
                                rs.getString("isbn"),
                                rs.getString("category"),
                                rs.getInt("available") == 1));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return list;
        }

        Book getBookById(int id) {
            String sql = "SELECT id, title, author, isbn, category, available FROM books WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Book(rs.getInt("id"),
                                rs.getString("title"),
                                rs.getString("author"),
                                rs.getString("isbn"),
                                rs.getString("category"),
                                rs.getInt("available") == 1);
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return null;
        }
        boolean insertMember(Member m) {
            String sql = "INSERT INTO members(name, email) VALUES(?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, m.name);
                ps.setString(2, m.email);
                ps.executeUpdate();
                return true;
            } catch (SQLException e) {
                return false;
            }
        }

        boolean updateMember(Member m) {
            String sql = "UPDATE members SET name=?, email=? WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, m.name);
                ps.setString(2, m.email);
                ps.setInt(3, m.id);
                ps.executeUpdate();
                return true;
            } catch (SQLException e) {
                return false;
            }
        }

        void deleteMember(int id) {
            String sql = "DELETE FROM members WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        java.util.List<Member> getAllMembers() {
            java.util.List<Member> list = new ArrayList<>();
            String sql = "SELECT id, name, email FROM members";
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    list.add(new Member(rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email")));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return list;
        }

        java.util.List<Member> searchMembers(String q) {
            java.util.List<Member> list = new ArrayList<>();
            if (q == null || q.isEmpty()) return getAllMembers();
            String like = "%" + q + "%";
            String sql = "SELECT id, name, email FROM members WHERE name LIKE ? OR email LIKE ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, like);
                ps.setString(2, like);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(new Member(rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("email")));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return list;
        }

        // ---- Issue / Return / Transactions ----
        boolean issueBook(int bookId, int memberId) {
            try {
                conn.setAutoCommit(false);

                // Check available
                Book b = getBookById(bookId);
                if (b == null || !b.available) {
                    conn.setAutoCommit(true);
                    return false;
                }

                String updateBook = "UPDATE books SET available=0 WHERE id=?";
                try (PreparedStatement ps = conn.prepareStatement(updateBook)) {
                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }

                String insertTxn = "INSERT INTO transactions(book_id, member_id, type, timestamp) VALUES(?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(insertTxn)) {
                    ps.setInt(1, bookId);
                    ps.setInt(2, memberId);
                    ps.setString(3, "ISSUE");
                    ps.setString(4, now());
                    ps.executeUpdate();
                }

                conn.commit();
                conn.setAutoCommit(true);
                return true;
            } catch (SQLException e) {
                e.printStackTrace();
                try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) {}
                return false;
            }
        }

        boolean returnBook(int bookId, int memberId) {
            try {
                conn.setAutoCommit(false);

                String updateBook = "UPDATE books SET available=1 WHERE id=?";
                try (PreparedStatement ps = conn.prepareStatement(updateBook)) {
                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }

                String insertTxn = "INSERT INTO transactions(book_id, member_id, type, timestamp) VALUES(?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(insertTxn)) {
                    ps.setInt(1, bookId);
                    ps.setInt(2, memberId);
                    ps.setString(3, "RETURN");
                    ps.setString(4, now());
                    ps.executeUpdate();
                }

                conn.commit();
                conn.setAutoCommit(true);
                return true;
            } catch (SQLException e) {
                e.printStackTrace();
                try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) {}
                return false;
            }
        }

        java.util.List<Object[]> getAllTransactions() {
            java.util.List<Object[]> list = new ArrayList<>();
            String sql = "SELECT t.id, t.book_id, b.title as bookTitle, t.member_id, m.name as memberName, t.type, t.timestamp " +
                    "FROM transactions t LEFT JOIN books b ON t.book_id=b.id LEFT JOIN members m ON t.member_id=m.id ORDER BY t.id DESC";
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    Object[] r = new Object[]{
                            rs.getInt("id"),
                            rs.getInt("book_id"),
                            rs.getString("bookTitle"),
                            rs.getInt("member_id"),
                            rs.getString("memberName"),
                            rs.getString("type"),
                            rs.getString("timestamp")
                    };
                    list.add(r);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return list;
        }

        Book getBookByISBN(String isbn) {
            String sql = "SELECT id, title, author, isbn, category, available FROM books WHERE isbn=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, isbn);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Book(rs.getInt("id"),
                                rs.getString("title"),
                                rs.getString("author"),
                                rs.getString("isbn"),
                                rs.getString("category"),
                                rs.getInt("available") == 1);
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return null;
        }

        // utility
        private String now() {
            return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
    }
}
