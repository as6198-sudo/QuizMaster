import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.io.*;
import java.util.*;

public class QuizFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private HomePanel homePanel;
    private QuizPanel quizPanel;
    private ResultPanel resultPanel;
    private ArrayList<Question> questions;
    private ArrayList<Question> shuffledQuestions;
    private int currentQuestionIndex = 0;
    private int[] userAnswers;
    private Timer quizTimer;
    private int timeRemaining = 30;

    public QuizFrame() {
        setTitle("Quiz Master");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        homePanel = new HomePanel();
        quizPanel = new QuizPanel();
        resultPanel = new ResultPanel();

        mainPanel.add(homePanel, "Home");
        mainPanel.add(quizPanel, "Quiz");
        mainPanel.add(resultPanel, "Result");

        add(mainPanel);

        loadQuestions();
        setupListeners();

        setVisible(true);
    }

    private void loadQuestions() {
        questions = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("questions.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                
                String[] parts = line.split("\\|");
                if (parts.length == 6) {
                    String question = parts[0].trim();
                    String[] options = {
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        parts[4].trim()
                    };
                    int correctAnswer = Integer.parseInt(parts[5].trim()) - 1;
                    questions.add(new Question(question, options, correctAnswer));
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading questions: " + e.getMessage());
        }
    }

    private void setupListeners() {
        homePanel.addStartButtonListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                startQuiz();
            }
        });
        
        homePanel.addExitButtonListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                System.exit(0);
            }
        });

        quizPanel.addNextButtonListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                nextQuestion();
            }
        });
        
        quizPanel.addSubmitButtonListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                submitQuiz();
            }
        });

        resultPanel.addRetakeButtonListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                retakeQuiz();
            }
        });
        
        resultPanel.addExitButtonListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                System.exit(0);
            }
        });
    }

    private void startQuiz() {
        // <CHANGE> Shuffle questions each time quiz starts
        shuffledQuestions = new ArrayList<>(questions);
        Collections.shuffle(shuffledQuestions);
        
        currentQuestionIndex = 0;
        userAnswers = new int[shuffledQuestions.size()];
        Arrays.fill(userAnswers, -1);
        displayQuestion();
        cardLayout.show(mainPanel, "Quiz");
        startTimer();
    }

    private void displayQuestion() {
        if (currentQuestionIndex < shuffledQuestions.size()) {
            quizPanel.displayQuestion(shuffledQuestions.get(currentQuestionIndex), currentQuestionIndex);
            timeRemaining = 30;
        }
    }

    private void startTimer() {
        if (quizTimer != null) {
            quizTimer.stop();
        }
        timeRemaining = 30;
        quizTimer = new Timer(1000, e -> {
            timeRemaining--;
            quizPanel.setTimerLabel("Time: " + timeRemaining + "s");
            if (timeRemaining <= 0) {
                ((Timer) e.getSource()).stop();
                nextQuestion();
            }
        });
        quizTimer.start();
    }

    private void nextQuestion() {
        int selected = quizPanel.getSelectedOption();
        userAnswers[currentQuestionIndex] = selected;
        currentQuestionIndex++;

        if (currentQuestionIndex < shuffledQuestions.size()) {
            displayQuestion();
            startTimer();
        } else {
            submitQuiz();
        }
    }

    private void submitQuiz() {
        if (quizTimer != null) {
            quizTimer.stop();
        }

        int correct = 0;
        int attempted = 0;
        ArrayList<String> wrongAnswers = new ArrayList<>();

        for (int i = 0; i < shuffledQuestions.size(); i++) {
            if (userAnswers[i] != -1) {
                attempted++;
                Question q = shuffledQuestions.get(i);
                if (userAnswers[i] == q.getCorrectAnswer()) {
                    correct++;
                } else {
                    String wrongAnswerInfo = "Q" + (i + 1) + ": " + q.getQuestion() + "\n" +
                            "Your Answer: " + q.getOptions()[userAnswers[i]] + "\n" +
                            "Correct Answer: " + q.getOptions()[q.getCorrectAnswer()];
                    wrongAnswers.add(wrongAnswerInfo);
                }
            }
        }

        resultPanel.displayResults(shuffledQuestions.size(), correct, attempted, wrongAnswers);
        cardLayout.show(mainPanel, "Result");
    }

    private void retakeQuiz() {
        cardLayout.show(mainPanel, "Home");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new QuizFrame());
    }
}