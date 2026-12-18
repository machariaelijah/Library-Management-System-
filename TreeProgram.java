import java.util.Scanner;

/*
 * Create a Java program that allows a user to enter numbers into a tree,
 * applying the rule that a smaller value goes to the left and a larger
 * value goes to the right of a node (this is called a Binary Search Tree).
 *
 * It then shows the Tree Traversal (Depth First):
 *   i)  Preorder  (root, left, right)
 *   ii) Inorder   (left, root, right)
 *  iii) Postorder (left, right, root)
 */
public class TreeProgram {

    // A single node of the tree
    static class Node {
        int value;
        Node left, right;

        Node(int value) {
            this.value = value;
            left = null;
            right = null;
        }
    }

    static Node root = null;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Binary Search Tree Program");
        System.out.println("Enter numbers one at a time. Type -1 to stop.\n");

        while (true) {
            System.out.print("Enter a number: ");
            int num = sc.nextInt();
            if (num == -1) {
                break;
            }
            root = insert(root, num);
        }

        System.out.println("\nPreorder traversal:");
        preorder(root);

        System.out.println("\n\nInorder traversal:");
        inorder(root);

        System.out.println("\n\nPostorder traversal:");
        postorder(root);

        System.out.println();
        sc.close();
    }

    // Places a new value into the tree: smaller values go left,
    // larger values go right of each node.
    static Node insert(Node node, int value) {
        if (node == null) {
            return new Node(value);
        }

        if (value < node.value) {
            node.left = insert(node.left, value);
        } else if (value > node.value) {
            node.right = insert(node.right, value);
        }
        // if value is equal to node.value, we simply ignore the duplicate

        return node;
    }

    // Root, then left, then right
    static void preorder(Node node) {
        if (node == null) {
            return;
        }
        System.out.print(node.value + " ");
        preorder(node.left);
        preorder(node.right);
    }

    // Left, then root, then right (this prints the numbers in sorted order)
    static void inorder(Node node) {
        if (node == null) {
            return;
        }
        inorder(node.left);
        System.out.print(node.value + " ");
        inorder(node.right);
    }

    // Left, then right, then root
    static void postorder(Node node) {
        if (node == null) {
            return;
        }
        postorder(node.left);
        postorder(node.right);
        System.out.print(node.value + " ");
    }
}