import javax.swing.SwingUtilities;
import game.TerminalJumpGame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(TerminalJumpGame::new);
    }
}