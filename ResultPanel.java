import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class ResultPanel extends JPanel {
    private JLabel titleLabel;
    private JLabel scoreLabel;
    private JLabel detailsLabel;
    private JTextArea wrongAnswersArea;
    private JButton retakeButton;
    private JButton exitButton;

    public ResultPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 248, 255));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top panel with title and score
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(new Color(240, 248, 255));

        titleLabel = new JLabel("Quiz Completed!");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(new Color(34, 139, 34));
        topPanel.add(titleLabel);
        topPanel.add(Box.createVerticalStrut(15));

        scoreLabel = new JLabel();
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 24));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        scoreLabel.setForeground(new Color(70, 130, 180));
        topPanel.add(scoreLabel);
        topPanel.add(Box.createVerticalStrut(10));

        detailsLabel = new JLabel();
        detailsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        detailsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        topPanel.add(detailsLabel);

        add(topPanel, BorderLayout.NORTH);

        // Center panel with wrong answers
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(240, 248, 255));

        JLabel wrongAnswersLabel = new JLabel("Wrong Answers:");
        wrongAnswersLabel.setFont(new Font("Arial", Font.BOLD, 14));
        wrongAnswersLabel.setForeground(new Color(220, 20, 60));
        centerPanel.add(wrongAnswersLabel, BorderLayout.NORTH);

        wrongAnswersArea = new JTextArea();
        wrongAnswersArea.setFont(new Font("Arial", Font.PLAIN, 12));
        wrongAnswersArea.setEditable(false);
        wrongAnswersArea.setLineWrap(true);
        wrongAnswersArea.setWrapStyleWord(true);
        wrongAnswersArea.setBackground(new Color(255, 250, 250));
        wrongAnswersArea.setBorder(BorderFactory.createLineBorder(new Color(220, 20, 60), 1));
        wrongAnswersArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(wrongAnswersArea);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom panel with buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(new Color(240, 248, 255));

        retakeButton = new JButton("Retake Quiz");
        retakeButton.setFont(new Font("Arial", Font.BOLD, 14));
        retakeButton.setBackground(new Color(70, 130, 180));
        retakeButton.setForeground(Color.WHITE);
        retakeButton.setPreferredSize(new Dimension(120, 40));

        exitButton = new JButton("Exit");
        exitButton.setFont(new Font("Arial", Font.BOLD, 14));
        exitButton.setBackground(new Color(220, 20, 60));
        exitButton.setForeground(Color.WHITE);
        exitButton.setPreferredSize(new Dimension(100, 40));

        bottomPanel.add(retakeButton);
        bottomPanel.add(exitButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // <CHANGE> Updated to accept wrong answers list and display them
    public void displayResults(int total, int correct, int attempted, ArrayList<String> wrongAnswers) {
        int wrong = attempted - correct;
        double percentage = attempted > 0 ? (correct * 100.0) / attempted : 0;

        scoreLabel.setText("Score: " + correct + "/" + total);
        detailsLabel.setText(String.format(
            "Total Questions: %d | Attempted: %d | Correct: %d | Wrong: %d | Percentage: %.2f%%",
            total, attempted, correct, wrong, percentage
        ));

        // <CHANGE> Display wrong answers with correct answers
        if (wrongAnswers.isEmpty()) {
            wrongAnswersArea.setText("Perfect! You got all questions correct!");
        } else {
            wrongAnswersArea.setText(String.join("\n\n", wrongAnswers));
        }
    }

    public void addRetakeButtonListener(ActionListener listener) {
        retakeButton.addActionListener(listener);
    }

    public void addExitButtonListener(ActionListener listener) {
        exitButton.addActionListener(listener);
    }
}