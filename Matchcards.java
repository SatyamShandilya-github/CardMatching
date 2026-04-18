import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Collections;
import javax.swing.*;

public class Matchcards {

    class Card {
        String name;
        ImageIcon icon;

        Card(String name, ImageIcon icon) {
            this.name = name;
            this.icon = icon;
        }
    }
// List of card types (Pairs will be created) 
    String[] cardNames = {
            "darkness","double","fairy","fighting","fire",
            "grass","lightning","metal","psychic","water"
    };

    int rows = 4, cols = 5;
    int cardW = 100, cardH = 140;

    ArrayList<Card> cards;
    ArrayList<JButton> buttons;
// Main UI Components 
    JFrame frame = new JFrame("Memory Game");
    JLabel status = new JLabel("Moves: 0", JLabel.CENTER);
    JPanel boardPanel = new JPanel();
    JButton restartBtn = new JButton("Restart");

    ImageIcon backIcon;

    JButton first = null, second = null;
    int moves = 0;
    boolean ready = false;

    javax.swing.Timer timer;

    Matchcards() {
        setupCards();
        shuffle();

        frame.setSize(600, 700);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(30, 30, 30));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        status.setFont(new Font("Segoe UI", Font.BOLD, 22));
        status.setForeground(Color.WHITE);
        status.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        frame.add(status, BorderLayout.NORTH);

        boardPanel.setLayout(new GridLayout(rows, cols, 10, 10));
        boardPanel.setBackground(new Color(30, 30, 30));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        buttons = new ArrayList<>();

        for (int i = 0; i < cards.size(); i++) {
            JButton btn = createModernButton();
            btn.setIcon(cards.get(i).icon);

            btn.addActionListener(e -> handleClick(btn));

            buttons.add(btn);
            boardPanel.add(btn);
        }

        frame.add(boardPanel, BorderLayout.CENTER);

        restartBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        restartBtn.setBackground(new Color(70, 130, 180));
        restartBtn.setForeground(Color.WHITE);
        restartBtn.setFocusPainted(false);
        restartBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        restartBtn.addActionListener(e -> restartGame());

        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(30, 30, 30));
        bottom.add(restartBtn);

        frame.add(bottom, BorderLayout.SOUTH);

        frame.setVisible(true);

        timer = new javax.swing.Timer(1200, e -> hideCards());
        timer.setRepeats(false);

        timer.start();
    }

    JButton createModernButton() {
        JButton btn = new JButton();
        btn.setPreferredSize(new Dimension(cardW, cardH));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 2));
        btn.setBackground(new Color(50, 50, 50));
        btn.setOpaque(true);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(70, 70, 70));
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(50, 50, 50));
            }
        });

        return btn;
    }

    void handleClick(JButton btn) {
        if (!ready || btn.getIcon() != backIcon || btn == first) return;

        int index = buttons.indexOf(btn);
        btn.setIcon(cards.get(index).icon);

        if (first == null) {
            first = btn;
        } else {
            second = btn;
            moves++;
            status.setText("Moves: " + moves);

            if (first.getIcon() != second.getIcon()) {
                timer.start();
            } else {
                first = null;
                second = null;
                checkWin();
            }
        }
    }

    void checkWin() {
        for (JButton b : buttons) {
            if (b.getIcon() == backIcon) return;
        }
        JOptionPane.showMessageDialog(frame, "🎉 You Won in " + moves + " moves!");
    }

    void hideCards() {
        if (first != null && second != null) {
            first.setIcon(backIcon);
            second.setIcon(backIcon);
            first = null;
            second = null;
        } else {
            for (int i = 0; i < buttons.size(); i++) {
                buttons.get(i).setIcon(backIcon);
            }
            ready = true;
        }
    }

    void restartGame() {
        ready = false;
        first = null;
        second = null;
        moves = 0;
        status.setText("Moves: 0");

        shuffle();

        for (int i = 0; i < buttons.size(); i++) {
            buttons.get(i).setIcon(cards.get(i).icon);
        }

        timer.start();
    }

    void setupCards() {
        cards = new ArrayList<>();

        for (String name : cardNames) {
            Image img = new ImageIcon(getClass().getResource("./img/" + name + ".jpg")).getImage();
            ImageIcon icon = new ImageIcon(img.getScaledInstance(cardW, cardH, Image.SCALE_SMOOTH));
            cards.add(new Card(name, icon));
        }

        cards.addAll(new ArrayList<>(cards));

        Image back = new ImageIcon(getClass().getResource("./img/back.jpg")).getImage();
        backIcon = new ImageIcon(back.getScaledInstance(cardW, cardH, Image.SCALE_SMOOTH));
    }

    void shuffle() {
        Collections.shuffle(cards);
    }

    public static void main(String[] args) {
        new Matchcards();
    }
}
