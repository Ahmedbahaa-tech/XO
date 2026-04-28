import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class XO {
    JFrame frame;
    JPanel startPanel, gamePanel, restartPanel, topPanel, boardPanel;
    JLabel statusLabel, scoreLabel;
    JButton[][] board = new JButton[3][3];
    JButton restartButton;

    String playerX = "X";
    String playerO = "O";
    String currentPlayer;
    boolean gameOver = false;
    int times = 0;

    int scoreX = 0, scoreO = 0;

    XO() {
        frame = new JFrame("XO Game");
        frame.setSize(600, 750);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new CardLayout());

        try {
            Image icon = new ImageIcon("icon.png").getImage();
            frame.setIconImage(icon);
        } catch (Exception e) {
            System.out.println("Icon not found, using default.");
        }

        createStartPanel();
        createGamePanel();
        createRestartPanel();

        frame.add(startPanel, "Start");
        frame.add(gamePanel, "Game");
        frame.add(restartPanel, "Restart");

        showStartPanel();
        frame.setVisible(true);
    }

    void createStartPanel() {
        startPanel = buildChoicePanel("Choose Your", 
            e -> startGame(playerX), 
            e -> startGame(playerO));
        addExitButton(startPanel, 2);
    }

    void createRestartPanel() {
        restartPanel = buildChoicePanel("Restart Game - Who Starts?", 
            e -> restartGame(playerX), 
            e -> restartGame(playerO));
        addExitButton(restartPanel, 2);
    }

    JPanel buildChoicePanel(String titleText, ActionListener xAction, ActionListener oAction) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(30, 30, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        JButton xButton = new JButton("Play as X");
        xButton.setFont(new Font("Segoe UI", Font.BOLD, 22));
        xButton.setBackground(new Color(70, 130, 180));
        xButton.setForeground(Color.WHITE);
        xButton.setFocusPainted(false);
        xButton.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        xButton.addActionListener(xAction);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(xButton, gbc);

        JButton oButton = new JButton("Play as O");
        oButton.setFont(new Font("Segoe UI", Font.BOLD, 22));
        oButton.setBackground(new Color(46, 204, 113));
        oButton.setForeground(Color.WHITE);
        oButton.setFocusPainted(false);
        oButton.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        oButton.addActionListener(oAction);

        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(oButton, gbc);

        return panel;
    }

    void addExitButton(JPanel panel, int gridY) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = gridY;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 20, 20, 20);

        JButton exitButton = new JButton("Exit Game");
        exitButton.setFont(new Font("Segoe UI", Font.BOLD, 20));
        exitButton.setBackground(new Color(200, 50, 50));
        exitButton.setForeground(Color.WHITE);
        exitButton.setFocusPainted(false);
        exitButton.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        exitButton.addActionListener(e -> System.exit(0));

        panel.add(exitButton, gbc);
    }

    void createGamePanel() {
        gamePanel = new JPanel(new BorderLayout());

        topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setBackground(new Color(40, 40, 40));

        statusLabel = new JLabel("Turn: ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 35));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(new Color(40, 40, 40));

        scoreLabel = new JLabel("X: 0   O: 0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setBackground(new Color(60, 63, 65));
        scoreLabel.setOpaque(true);
        scoreLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 100), 2, true),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        restartButton = new JButton(" ♾️ Restart");
        restartButton.setFont(new Font("Segoe UI", Font.BOLD, 20));
        restartButton.setForeground(Color.WHITE);
        restartButton.setBackground(new Color(220, 53, 69));
        restartButton.setFocusPainted(false);
        restartButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        restartButton.setOpaque(true);
        restartButton.addActionListener(e -> showRestartPanel());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(40, 40, 40));
        header.add(statusLabel, BorderLayout.CENTER);
        header.add(restartButton, BorderLayout.EAST);

        topPanel.add(header);
        topPanel.add(scoreLabel);

        gamePanel.add(topPanel, BorderLayout.NORTH);

        boardPanel = new JPanel(new GridLayout(3, 3));
        boardPanel.setBackground(new Color(30, 30, 30));
        gamePanel.add(boardPanel, BorderLayout.CENTER);

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                JButton tile = new JButton();
                board[r][c] = tile;
                styleBoardButton(tile);

                final int row = r, col = c;
                tile.addActionListener(e -> handleMove(tile, row, col));

                boardPanel.add(tile);
            }
        }
    }

    void styleBoardButton(JButton btn) {
        btn.setBackground(new Color(50, 50, 50));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 100));
        btn.setFocusable(false);
    }

    void showStartPanel() {
        CardLayout cl = (CardLayout) frame.getContentPane().getLayout();
        cl.show(frame.getContentPane(), "Start");
    }

    void showGamePanel() {
        CardLayout cl = (CardLayout) frame.getContentPane().getLayout();
        cl.show(frame.getContentPane(), "Game");
    }

    void showRestartPanel() {
        CardLayout cl = (CardLayout) frame.getContentPane().getLayout();
        cl.show(frame.getContentPane(), "Restart");
    }

    void startGame(String firstPlayer) {
        currentPlayer = firstPlayer;
        statusLabel.setText(currentPlayer + "'s Turn");
        resetBoard();
        showGamePanel();
    }

    void restartGame(String firstPlayer) {
        currentPlayer = firstPlayer;
        statusLabel.setText(currentPlayer + "'s Turn");
        resetBoard();
        showGamePanel();
    }

    void handleMove(JButton tile, int r, int c) {
        if (gameOver || !tile.getText().equals("")) return;

        tile.setText(currentPlayer);
        times++;
        checkWinner();

        if (!gameOver) {
            currentPlayer = currentPlayer.equals(playerX) ? playerO : playerX;
            statusLabel.setText(currentPlayer + "'s Turn");
        }
    }

    void resetBoard() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                board[r][c].setText("");
                styleBoardButton(board[r][c]);
            }
        }
        times = 0;
        gameOver = false;
    }

    void checkWinner() {
        for (int r = 0; r < 3; r++) {
            if (!board[r][0].getText().equals("") &&
                board[r][0].getText().equals(board[r][1].getText()) &&
                board[r][1].getText().equals(board[r][2].getText())) {
                highlightWinner(board[r][0], board[r][1], board[r][2]);
                addScore();
                return;
            }
        }
        for (int c = 0; c < 3; c++) {
            if (!board[0][c].getText().equals("") &&
                board[0][c].getText().equals(board[1][c].getText()) &&
                board[1][c].getText().equals(board[2][c].getText())) {
                highlightWinner(board[0][c], board[1][c], board[2][c]);
                addScore();
                return;
            }
        }
        if (!board[0][0].getText().equals("") &&
            board[0][0].getText().equals(board[1][1].getText()) &&
            board[1][1].getText().equals(board[2][2].getText())) {
            highlightWinner(board[0][0], board[1][1], board[2][2]);
            addScore();
            return;
        }
        if (!board[0][2].getText().equals("") &&
            board[0][2].getText().equals(board[1][1].getText()) &&
            board[1][1].getText().equals(board[2][0].getText())) {
            highlightWinner(board[0][2], board[1][1], board[2][0]);
            addScore();
            return;
        }
        if (times == 9) {
            statusLabel.setText("It's a Tie!");
            gameOver = true;
        }
    }

    void highlightWinner(JButton a, JButton b, JButton c) {
        a.setBackground(new Color(34, 139, 34));
        b.setBackground(new Color(34, 139, 34));
        c.setBackground(new Color(34, 139, 34));
        statusLabel.setText(currentPlayer + " Wins!");
        gameOver = true;
    }

    void addScore() {
        if (currentPlayer.equals(playerX)) scoreX++;
        else scoreO++;
        scoreLabel.setText("X: " + scoreX + "   O: " + scoreO);
    }

    public static void main(String[] args) {
        new XO();
    }
}
