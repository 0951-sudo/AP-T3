package game;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import ui.GamePanel;

public class TerminalJumpGame extends JFrame {

    public static final String GAME_TITLE = "모든 교수님의 수업을 통과하여 교수가 되세요!";
    public static final String GRADUATED_TITLE = "모든 교수님의 수업을 통과하여 교수가 되었습니다!";

    public TerminalJumpGame() {
        setTitle(GAME_TITLE + " - Become a Professor!");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        GamePanel gamePanel = new GamePanel(980, 860);
        add(gamePanel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        gamePanel.startGameLoop();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TerminalJumpGame::new);
    }
}