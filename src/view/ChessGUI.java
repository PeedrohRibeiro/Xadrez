package view;

import controller.Game;
import controller.ai.AIBase;
import controller.ai.IANivel1_Easy;
import controller.ai.IANivel6_Hard;
import model.board.Position;
import model.pieces.Piece;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ChessGUI extends JFrame {
    private Game game;
    private JButton[][] squares;
    private JLabel status;
    private JComboBox<String> difficulty;
    private JButton aiButton;
    private JCheckBox aiWhite, aiBlack;
    private volatile boolean aiRunning = false;

    private AIBase aiEasy = new IANivel1_Easy();
    private AIBase aiHard = new IANivel6_Hard();

    private Image logoImage; // marca d'água

    public ChessGUI() {
        game = new Game();
        setTitle("Xadrez Java");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 820);
        setLayout(new BorderLayout());

        // Tenta carregar a logo (resources/coritiba.png). Se não existir, segue sem marca d'água.
        try {
            ImageIcon logoIcon = new ImageIcon("resources/coritiba.png");
            logoImage = logoIcon.getImage();
            if (logoImage == null || logoIcon.getIconWidth() <= 0) {
                logoImage = null;
            }
        } catch (Exception ex) {
            logoImage = null;
        }

        JPanel top = new JPanel(new BorderLayout());
        status = new JLabel();
        status.setHorizontalAlignment(SwingConstants.CENTER);
        top.add(status, BorderLayout.CENTER);

        JPanel controls = new JPanel();
        controls.add(new JLabel("IA:"));
        difficulty = new JComboBox<>(new String[]{"Fácil", "Difícil"});
        controls.add(difficulty);
        aiWhite = new JCheckBox("IA Brancas");
        aiBlack = new JCheckBox("IA Pretas");
        controls.add(aiWhite);
        controls.add(aiBlack);
        aiButton = new JButton("IA jogar turno atual");
        aiButton.addActionListener(e -> runAIForCurrentTurn());
        controls.add(aiButton);
        top.add(controls, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        // Painel do tabuleiro com marca d'água
        JPanel boardPanel = new JPanel(new GridLayout(8,8)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (logoImage != null) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    float alpha = 0.12f; // transparência suave
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                    int panelW = getWidth();
                    int panelH = getHeight();

                    // Escala da logo: 60% do menor lado do painel
                    int target = (int)(Math.min(panelW, panelH) * 0.6);
                    int imgW = logoImage.getWidth(this);
                    int imgH = logoImage.getHeight(this);
                    if (imgW > 0 && imgH > 0) {
                        float scale = Math.min((float)target / imgW, (float)target / imgH);
                        int drawW = Math.max(1, (int)(imgW * scale));
                        int drawH = Math.max(1, (int)(imgH * scale));
                        int x = (panelW - drawW) / 2;
                        int y = (panelH - drawH) / 2;
                        g2d.drawImage(logoImage, x, y, drawW, drawH, this);
                    }
                    g2d.dispose();
                }
            }
        };
        add(boardPanel, BorderLayout.CENTER);

        squares = new JButton[8][8];
        for (int r=0;r<8;r++) for (int c=0;c<8;c++) {
            JButton b = new JButton();
            b.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 36));
            b.setOpaque(true);
            b.setFocusPainted(false);
            b.setBackground(((r+c)%2==0)?Color.WHITE:new Color(0,128,0));
            int rr=r, cc=c;
            b.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { onClick(rr, cc); }
            });
            squares[r][c]=b;
            boardPanel.add(b);
        }
        updateBoard();
        setLocationRelativeTo(null);
        setVisible(true);

        SwingUtilities.invokeLater(this::maybeAutoAI);
    }

    private void runAIForCurrentTurn() {
        if (game.isGameOver()) {
            JOptionPane.showMessageDialog(this, game.getResultText());
            return;
        }
        runAI(game.isWhiteTurn());
    }

    private void runAI(boolean side) {
        if (aiRunning) return;
        if (game.isGameOver()) return;
        aiRunning = true;
        AIBase ai = "Fácil".equals(difficulty.getSelectedItem()) ? aiEasy : aiHard;
        new Thread(() -> {
            try {
                Game.AIMove mv = ai.chooseMove(game, side);
                if (mv != null && !game.isGameOver()) {
                    SwingUtilities.invokeAndWait(() -> {
                        game.select(mv.from);
                        game.move(mv.to);
                        updateBoard();
                        if (game.isGameOver()) {
                            JOptionPane.showMessageDialog(this, game.getResultText());
                        } else if (game.inCheck(game.isWhiteTurn())) {
                            String who = game.isWhiteTurn() ? "Brancas" : "Pretas";
                            JOptionPane.showMessageDialog(this, "Xeque às " + who + "!");
                        }
                    });
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            } finally {
                aiRunning = false;
                SwingUtilities.invokeLater(this::maybeAutoAI);
            }
        }, "AI-Thread").start();
    }

    private void maybeAutoAI() {
        if (game.isGameOver()) return;
        boolean side = game.isWhiteTurn();
        if ((side && aiWhite.isSelected()) || (!side && aiBlack.isSelected())) {
            runAI(side);
        }
    }

    private void onClick(int r, int c) {
        if (aiRunning) return;
        if (game.isGameOver()) {
            JOptionPane.showMessageDialog(this, game.getResultText());
            return;
        }
        Position p = new Position(r,c);
        if (game.getSelectedPiece() == null) {
            game.select(p);
            highlight();
        } else {
            boolean moved = game.move(p);
            clearHighlights();
            updateBoard();
            if (!moved) {
                game.select(p);
                highlight();
                return;
            }
            if (game.isGameOver()) {
                JOptionPane.showMessageDialog(this, game.getResultText());
                return;
            }
            if (game.inCheck(game.isWhiteTurn())) {
                String who = game.isWhiteTurn() ? "Brancas" : "Pretas";
                JOptionPane.showMessageDialog(this, "Xeque às " + who + "!");
            }
            highlight();
            SwingUtilities.invokeLater(this::maybeAutoAI);
        }
    }

    private void updateBoard() {
        for (int r=0;r<8;r++) for (int c=0;c<8;c++) {
            Piece pc = game.getBoard().getPieceAt(new Position(r,c));
            if (pc == null) squares[r][c].setText("");
            else squares[r][c].setText(unicode(pc.getSymbol(), pc.isWhite()));
        }
        String base = game.isWhiteTurn() ? "Vez das Brancas" : "Vez das Pretas";
        boolean inCheck = game.inCheck(game.isWhiteTurn());
        if (!game.isGameOver() && inCheck) base += " — Rei em xeque";
        if (game.isGameOver()) base = game.getResultText();
        status.setText(base);
    }

    private String unicode(String sym, boolean white) {
        if (sym.equals("K")) return white ? "♔" : "♚";
        if (sym.equals("Q")) return white ? "♕" : "♛";
        if (sym.equals("R")) return white ? "♖" : "♜";
        if (sym.equals("B")) return white ? "♗" : "♝";
        if (sym.equals("N")) return white ? "♘" : "♞";
        return white ? "♙" : "♟";
    }

    private void clearHighlights() {
        for (int r=0;r<8;r++) for (int c=0;c<8;c++) squares[r][c].setBorder(null);
    }

    private void highlight() {
        clearHighlights();
        if (game.getSelectedPiece() == null) return;
        Position pos = game.getSelectedPiece().getPosition();
        squares[pos.getRow()][pos.getColumn()].setBorder(BorderFactory.createLineBorder(Color.BLUE, 3));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChessGUI::new);
    }
}