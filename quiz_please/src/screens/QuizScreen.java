package screens;

import constants.CommonConstants;
import database.Answer;
import database.Category;
import database.Question;
import database.JDBC;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.function.Consumer;

public class QuizScreen extends JFrame implements ActionListener {
    private JLabel scoreLabel;
    private JTextArea questionTextArea;
    private JButton[] answerButtons;
    private JButton nextButton;

    private Category category;
    private ArrayList<Question> questions;
    private Question currentQuestion;
    private int currentQuestionNumber;
    private int numberOfQuestions;
    private int score;
    private boolean firstChoiceMade;

    public QuizScreen(Category category, int numOfQuestions) {
        super("Quiz game");
        setSize(400, 565);
        setLayout(null);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(CommonConstants.pink);

        answerButtons = new JButton[4];
        this.category = category;

        // ✅ Correct assignment to the class field
        this.questions = JDBC.getQuestions(category);

        // ✅ Defensive check for empty or null question list
        if (questions == null || questions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No questions found for this category.", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        // ✅ Ensure only the requested number of questions is used
        this.numberOfQuestions = Math.min(questions.size(), numOfQuestions);

        // ✅ Load answers for each question
        questions.forEach(new Consumer<Question>() {
            @Override
            public void accept(Question question) {
                ArrayList<Answer> answers = JDBC.getAnswers(question);
                question.setAnswers(answers);
            }
        });

        this.currentQuestionNumber = 0;
        this.score = 0;
        this.firstChoiceMade = false;
        this.currentQuestion = questions.get(currentQuestionNumber);

        // ✅ Replace getComponents() with actual UI setup method
        initializeUI();
    }

    // Placeholder method to set up UI components (you should define it properly)
    private void initializeUI() {
        // TODO: Add question label, answer buttons, next button, score display, etc.
        JLabel topicLabel = new JLabel("Topic" + category.getCategoryName());
        topicLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topicLabel.setBounds(15, 15, 250, 20);
        topicLabel.setForeground(Color.white);
        add(topicLabel);

        scoreLabel = new JLabel("Score" + score + "/" + numberOfQuestions);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 16));
        scoreLabel.setBounds(270, 15, 96, 20);
        scoreLabel.setForeground(Color.white);
        add(scoreLabel);

        questionTextArea = new JTextArea(currentQuestion.getQuestionText());
        questionTextArea.setFont(new Font("Arial", Font.BOLD, 16));
        questionTextArea.setBounds(15, 50, 350, 91);
        questionTextArea.setLineWrap(true);
        questionTextArea.setWrapStyleWord(true);
        questionTextArea.setEditable(false);
        questionTextArea.setForeground(Color.white);
        questionTextArea.setBackground(CommonConstants.pink);
        add(questionTextArea);

        addAnswerComponents();

        JButton returnToTitleButton = new JButton("Return to main menu");
        returnToTitleButton.setFont(new Font("Arial", Font.BOLD, 16));
        returnToTitleButton.setBounds(60, 420, 262, 35);
        returnToTitleButton.setBackground(Color.orange);
        returnToTitleButton.setForeground(Color.white);
        returnToTitleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                TitleScreen titleScreen = new TitleScreen();
                titleScreen.setLocationRelativeTo(QuizScreen.this);

                QuizScreen.this.dispose();

                titleScreen.setVisible(true);
            }
        });
        add(returnToTitleButton);

         nextButton = new JButton("Next");
        nextButton.setFont(new Font("Arial", Font.BOLD, 16));
        nextButton.setBounds(240, 470, 80, 35);
        nextButton.setBackground(Color.orange);
        nextButton.setForeground(Color.white);
        nextButton.setVisible(false);
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                nextButton.setVisible(false);

                firstChoiceMade = false;

                currentQuestion = questions.get(currentQuestionNumber);
                questionTextArea.setText(currentQuestion.getQuestionText());

                for (int i = 0; i < currentQuestion.getAnswers().size(); i++) {
                    Answer answer = currentQuestion.getAnswers().get(i);

                    answerButtons[i].setBackground(CommonConstants.pink);

                    answerButtons[i].setText(answer.getAnswerText());
                }
            }
        });
        add(nextButton);



    }
    private void addAnswerComponents() {
        int verticalSpacing = 60;

        for (int i = 0; i < currentQuestion.getAnswers().size(); i++) {
            Answer answer = currentQuestion.getAnswers().get(i);

            JButton answerButton = new JButton(answer.getAnswerText());
            answerButton.setFont(new Font("Arial", Font.BOLD, 18));
            answerButton.setBounds(60, 180 +  i * verticalSpacing, 262, 45);
            answerButton.setHorizontalAlignment(SwingConstants.LEFT);
            answerButton.setBackground(CommonConstants.white);
            answerButton.setForeground(CommonConstants.magenta);
            answerButton.addActionListener(this);
            answerButtons[i] = answerButton;
            add(answerButtons[i]);

        }


    }
    @Override
    public void actionPerformed(ActionEvent e) {
        JButton answerButton = (JButton) e.getSource();

        Answer correctAnswer = null;
        for (Answer answer : currentQuestion.getAnswers()){
            if(answer.isCorrect()){
                correctAnswer = answer;
                break;
            }
        }

        if(answerButton.getText().equals(correctAnswer.getAnswerText())){
            answerButton.setBackground(CommonConstants.cyan);
            if(!firstChoiceMade){
                scoreLabel.setText("Score: " + (++score) + "/" + numberOfQuestions);
            }

            if(currentQuestionNumber == numberOfQuestions - 1){
                JOptionPane.showMessageDialog(QuizScreen.this,
                        "Final Score" + score + "/" + numberOfQuestions);
            }else{
                nextButton.setVisible(true);
            }
        }else {
            answerButton.setBackground(CommonConstants.orange);
        }

        firstChoiceMade = true;
    }
}
