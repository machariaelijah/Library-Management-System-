import java.io.*;
import java.util.*;

/*
 * Books are stored in a Binary Search Tree (BST) using the book ID as the key.
 * Smaller IDs go to the left, larger IDs go to the right, so finding a book by ID
 * takes about O(log n) steps in a reasonably balanced tree instead of scanning
 * every book.
 */

// A single book record
class Book {
    int id;
    String title;
    String author;
    boolean available = true;
    String borrowedBy = "";

    Book(int id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
    }

    String status() {
        return available ? "Available" : "Borrowed (" + borrowedBy + ")";
    }

    // One line in the save file
    String toFileLine() {
        return id + "|" + title + "|" + author + "|" + available + "|" + borrowedBy;
    }
}

// A node of the tree: holds one Book and links to two children
class BookNode {
    Book book;
    BookNode left, right;

    BookNode(Book book) {
        this.book = book;
    }
}

// The Binary Search Tree of books (key = book ID)
class BookTree {
    private BookNode root;
    private int size = 0;

    public int size() { return size; }
    public boolean isEmpty() { return root == null; }

    // INSERT: returns false if a book with this ID already exists
    public boolean insert(Book b) {
        if (root == null) {
            root = new BookNode(b);
            size++;
            return true;
        }
        BookNode cur = root;
        while (true) {
            if (b.id == cur.book.id) return false;          // IDs must be unique
            if (b.id < cur.book.id) {
                if (cur.left == null) { cur.left = new BookNode(b); size++; return true; }
                cur = cur.left;
            } else {
                if (cur.right == null) { cur.right = new BookNode(b); size++; return true; }
                cur = cur.right;
            }
        }
    }

    // SEARCH by ID: returns the Book, or null if not found
    public Book search(int id) {
        BookNode cur = root;
        while (cur != null) {
            if (id == cur.book.id) return cur.book;
            cur = (id < cur.book.id) ? cur.left : cur.right;
        }
        return null;
    }

    // DELETE by ID: returns true if a book was removed
    public boolean delete(int id) {
        int before = size;
        root = delete(root, id);
        return size < before;
    }

    private BookNode delete(BookNode n, int id) {
        if (n == null) return null;
        if (id < n.book.id) {
            n.left = delete(n.left, id);
        } else if (id > n.book.id) {
            n.right = delete(n.right, id);
        } else {
            size--;
            if (n.left == null) return n.right;             // 0 or 1 child
            if (n.right == null) return n.left;
            BookNode successor = n.right;                   // 2 children: use the smallest ID on the right
            while (successor.left != null) successor = successor.left;
            n.book = successor.book;
            size++;                                         // the recursive call below will subtract again
            n.right = delete(n.right, successor.book.id);
        }
        return n;
    }

    // INORDER (Left, Root, Right) gives books sorted by ID
    public List<Book> inorderList() {
        List<Book> list = new ArrayList<>();
        inorder(root, list);
        return list;
    }

    private void inorder(BookNode n, List<Book> list) {
        if (n == null) return;
        inorder(n.left, list);
        list.add(n.book);
        inorder(n.right, list);
    }

    // PREORDER (Root, Left, Right) is used when saving, so the same tree shape is rebuilt on load
    public List<Book> preorderList() {
        List<Book> list = new ArrayList<>();
        preorder(root, list);
        return list;
    }

    private void preorder(BookNode n, List<Book> list) {
        if (n == null) return;
        list.add(n.book);
        preorder(n.left, list);
        preorder(n.right, list);
    }

    public int height() { return height(root); }

    private int height(BookNode n) {
        if (n == null) return 0;
        return 1 + Math.max(height(n.left), height(n.right));
    }

    // Draw the tree sideways (root on the left, larger IDs on top)
    public void display() {
        if (root == null) { System.out.println("The tree is empty."); return; }
        display(root, 0);
    }

    private void display(BookNode n, int level) {
        if (n == null) return;
        display(n.right, level + 1);
        System.out.println("      ".repeat(level) + n.book.id);
        display(n.left, level + 1);
    }
}

// Library operations built on top of the tree
class Library {
    private final BookTree tree = new BookTree();
    private static final String FILE_NAME = "books.txt";

    public boolean addBook(int id, String title, String author) {
        return tree.insert(new Book(id, title, author));
    }

    public Book findById(int id) { return tree.search(id); }

    public boolean removeBook(int id) { return tree.delete(id); }

    public List<Book> allBooks() { return tree.inorderList(); }

    // Search by a word in the title or author (the tree is keyed by ID, so this checks every book)
    public List<Book> searchByKeyword(String keyword) {
        List<Book> found = new ArrayList<>();
        String k = keyword.toLowerCase();
        for (Book b : tree.inorderList()) {
            if (b.title.toLowerCase().contains(k) || b.author.toLowerCase().contains(k)) {
                found.add(b);
            }
        }
        return found;
    }

    public String borrowBook(int id, String member) {
        Book b = tree.search(id);
        if (b == null) return "No book with ID " + id + " was found.";
        if (!b.available) return "Sorry, '" + b.title + "' is already borrowed by " + b.borrowedBy + ".";
        b.available = false;
        b.borrowedBy = member;
        return "'" + b.title + "' has been issued to " + member + ".";
    }

    public String returnBook(int id) {
        Book b = tree.search(id);
        if (b == null) return "No book with ID " + id + " was found.";
        if (b.available) return "'" + b.title + "' was not borrowed.";
        String who = b.borrowedBy;
        b.available = true;
        b.borrowedBy = "";
        return "'" + b.title + "' has been returned by " + who + ".";
    }

    public void showTree() { tree.display(); }
    public int count() { return tree.size(); }
    public int treeHeight() { return tree.height(); }
    public boolean isEmpty() { return tree.isEmpty(); }

    //Save and load
    public void save() {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Book b : tree.preorderList()) out.println(b.toFileLine());
            System.out.println("Saved " + tree.size() + " book(s) to " + FILE_NAME + ".");
        } catch (IOException e) {
            System.out.println("Could not save the file: " + e.getMessage());
        }
    }

    public boolean load() {
        File f = new File(FILE_NAME);
        if (!f.exists()) return false;
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = in.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                if (p.length < 5) continue;
                Book b = new Book(Integer.parseInt(p[0]), p[1], p[2]);
                b.available = Boolean.parseBoolean(p[3]);
                b.borrowedBy = p[4];
                tree.insert(b);
            }
            return true;
        } catch (IOException | NumberFormatException e) {
            System.out.println("Could not read " + FILE_NAME + ": " + e.getMessage());
            return false;
        }
    }

    // A few starter books, inserted in an unsorted order so the tree is nicely shaped
    public void loadSampleData() {
        addBook(50, "Data Structures and Algorithms", "Mark Allen Weiss");
        addBook(30, "Introduction to Java Programming", "Daniel Liang");
        addBook(70, "Database System Concepts", "Abraham Silberschatz");
        addBook(20, "Software Engineering", "Ian Sommerville");
        addBook(40, "Computer Networks", "Andrew Tanenbaum");
        addBook(60, "Operating System Concepts", "Abraham Silberschatz");
        addBook(80, "Introduction to Algorithms", "Thomas Cormen");
    }
}

// Console menu
public class LibraryManagementSystem {
    private static final Scanner sc = new Scanner(System.in);

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim().replace('|', '/');      // '|' is used as the separator in the save file
    }

    private static void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books to show.");
            return;
        }
        System.out.printf("%-6s %-34s %-24s %s%n", "ID", "TITLE", "AUTHOR", "STATUS");
        System.out.println("-".repeat(86));
        for (Book b : books) {
            System.out.printf("%-6d %-34s %-24s %s%n", b.id, b.title, b.author, b.status());
        }
    }

    public static void main(String[] args) {
        Library lib = new Library();
        if (!lib.load()) {
            lib.loadSampleData();
            System.out.println("Started with sample books.");
        }

        int choice;
        do {
            System.out.println("\n========== LIBRARY MANAGEMENT SYSTEM ==========");
            System.out.println("1. Add a book");
            System.out.println("2. Search a book by ID");
            System.out.println("3. Search by title or author");
            System.out.println("4. Display all books (sorted by ID)");
            System.out.println("5. Update a book");
            System.out.println("6. Borrow (issue) a book");
            System.out.println("7. Return a book");
            System.out.println("8. Delete a book");
            System.out.println("9. Show the BST structure and statistics");
            System.out.println("0. Save and exit");
            choice = readInt("Choose: ");

            switch (choice) {
                case 1: {
                    int id = readInt("Book ID: ");
                    String title = readText("Title: ");
                    String author = readText("Author: ");
                    if (title.isEmpty() || author.isEmpty()) {
                        System.out.println("Title and author cannot be empty.");
                    } else if (lib.addBook(id, title, author)) {
                        System.out.println("Book added.");
                    } else {
                        System.out.println("A book with ID " + id + " already exists.");
                    }
                    break;
                }
                case 2: {
                    Book b = lib.findById(readInt("Book ID to search: "));
                    if (b == null) {
                        System.out.println("Book not found.");
                    } else {
                        printBooks(Collections.singletonList(b));
                    }
                    break;
                }
                case 3: {
                    String keyword = readText("Enter a word in the title or author: ");
                    printBooks(lib.searchByKeyword(keyword));
                    break;
                }
                case 4:
                    printBooks(lib.allBooks());
                    break;
                case 5: {
                    Book b = lib.findById(readInt("ID of the book to update: "));
                    if (b == null) {
                        System.out.println("Book not found.");
                        break;
                    }
                    String t = readText("New title (press Enter to keep '" + b.title + "'): ");
                    String a = readText("New author (press Enter to keep '" + b.author + "'): ");
                    if (!t.isEmpty()) b.title = t;
                    if (!a.isEmpty()) b.author = a;
                    System.out.println("Book updated.");
                    break;
                }
                case 6: {
                    int id = readInt("ID of the book to borrow: ");
                    Book b = lib.findById(id);
                    if (b == null) {
                        System.out.println("No book with ID " + id + " was found.");
                        break;
                    }
                    String member = b.available ? readText("Member name: ") : "";
                    if (b.available && member.isEmpty()) {
                        System.out.println("Member name cannot be empty.");
                        break;
                    }
                    System.out.println(lib.borrowBook(id, member));
                    break;
                }
                case 7:
                    System.out.println(lib.returnBook(readInt("ID of the book being returned: ")));
                    break;
                case 8: {
                    int id = readInt("ID of the book to delete: ");
                    System.out.println(lib.removeBook(id) ? "Book deleted." : "Book not found.");
                    break;
                }
                case 9:
                    System.out.println("\nTree (root on the left, larger IDs on top):\n");
                    lib.showTree();
                    System.out.println("\nTotal books: " + lib.count());
                    System.out.println("Tree height (levels): " + lib.treeHeight());
                    break;
                case 0:
                    lib.save();
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice, try again.");
            }
        } while (choice != 0);

        sc.close();
    }
}