import java.util.Scanner;

/*
 * The program asks the user for the number of disks and shows every
 * move needed to shift all the disks from rod A to rod C, using rod B
 * as a helper. It uses recursion, since Tower of Hanoi is a classic
 * recursive problem
 */
public class TowerOfHanoi {

    static int moveCount = 0;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter the number of disks: ");
        int disks = sc.nextInt();

        System.out.println("\nSteps to move " + disks + " disks from A to C:\n");
        solveHanoi(disks, 'A', 'C', 'B');

        System.out.println("\nTotal moves made: " + moveCount);
        System.out.println("(The minimum possible number of moves is " + (Math.pow(2, disks) - 1) + ")");

        sc.close();
    }

    // Moves "disks" number of disks from the "from" rod to the "to" rod,
    // using the "aux" rod as the spare one.
    static void solveHanoi(int disks, char from, char to, char aux) {
        if (disks == 0) {
            return;
        }

        // move the top (disks - 1) disks out of the way, onto the aux rod
        solveHanoi(disks - 1, from, aux, to);

        // move the biggest remaining disk to its final rod
        moveCount++;
        System.out.println("Move disk " + disks + " from " + from + " to " + to);

        // move the (disks - 1) disks from the aux rod onto the final rod
        solveHanoi(disks - 1, aux, to, from);
    }
}