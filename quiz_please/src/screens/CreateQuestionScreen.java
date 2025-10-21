package screens;

import constants.CommonConstants;
import database.JDBC;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class CreateQuestionScreen extends JFrame {
    private JTextArea questionTextArea;
    private JTextField categoryTextField;
    private JTextField[] answerTextFields;
    private ButtonGroup buttonGroup;
    private JRadioButton[] answerRadioButtons;

    public CreateQuestionScreen() {
        super("Create Question Screen");
        setSize(851, 565);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(CommonConstants.pink);

        answerRadioButtons = new JRadioButton[4];
        answerTextFields = new JTextField[4];
        buttonGroup = new ButtonGroup();

        addGuiComponents();
    }

    private void addGuiComponents() {
        JLabel title = new JLabel("Create Question ");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setHorizontalAlignment(JLabel.CENTER);
        title.setBounds(50, 15, 310, 29);
        title.setForeground(CommonConstants.white);
        add(title);

        JLabel question = new JLabel("Question :");
        question.setFont(new Font("Arial", Font.BOLD, 18));
        question.setBounds(50, 60, 93, 20);
        question.setForeground(CommonConstants.white);
        add(question);

        questionTextArea = new JTextArea();
        questionTextArea.setFont(new Font("Arial", Font.BOLD, 16));
        questionTextArea.setBounds(50, 90, 310, 110);
        questionTextArea.setForeground(CommonConstants.magenta);
        questionTextArea.setLineWrap(true);
        questionTextArea.setWrapStyleWord(true);
        add(questionTextArea);

        JLabel category = new JLabel("Category :");
        category.setFont(new Font("Arial", Font.BOLD, 16));
        category.setBounds(50, 250, 93, 20);
        category.setForeground(CommonConstants.white);
        add(category);

        categoryTextField = new JTextField();
        categoryTextField.setFont(new Font("Arial", Font.BOLD, 16));
        categoryTextField.setBounds(50, 280, 310, 36);
        categoryTextField.setForeground(CommonConstants.magenta);
        categoryTextField.setBackground(CommonConstants.white);
        add(categoryTextField);

        addAnswerComponents();

        JButton submit = new JButton("Submit");
        submit.setFont(new Font("Arial", Font.BOLD, 16));
        submit.setBounds(300, 450, 262, 45);
        submit.setForeground(CommonConstants.magenta);
        submit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validateInput()) {
                    String question = questionTextArea.getText().trim();
                    String category = categoryTextField.getText().trim();
                    String[] answers = new String[answerTextFields.length];
                    int correctIndex = 0;

                    for (int i = 0; i < answerTextFields.length; i++) {
                        answers[i] = answerTextFields[i].getText().trim();
                        if (answerRadioButtons[i].isSelected()) {
                            correctIndex = i;
                        }
                    }

                    if (JDBC.saveQuestionCategoryAndAnswersToDatabase(question, category, answers, correctIndex)) {
                        JOptionPane.showMessageDialog(CreateQuestionScreen.this,
                                "Question Saved Successfully");
                        resetFields();
                    } else {
                        JOptionPane.showMessageDialog(CreateQuestionScreen.this,
                                "Failed to add question. Please try again");
                    }
                } else {
                    JOptionPane.showMessageDialog(CreateQuestionScreen.this,
                            "Invalid Input");
                }
            }
        });
        add(submit);

        JLabel goBack = new JLabel("Go Back");
        goBack.setFont(new Font("Arial", Font.BOLD, 16));
        goBack.setBounds(300, 500, 262, 20);
        goBack.setForeground(CommonConstants.magenta);
        goBack.setHorizontalAlignment(SwingConstants.CENTER);
        goBack.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                TitleScreen titleScreen = new TitleScreen();
                titleScreen.setLocationRelativeTo(CreateQuestionScreen.this);
                CreateQuestionScreen.this.dispose();
                titleScreen.setVisible(true);
            }
        });
        add(goBack);
    }

    private void addAnswerComponents() {
        int verticalSpacing = 100;

        for (int i = 0; i < 4; i++) {
            JLabel answerLabel = new JLabel("Answer #" + (i + 1));
            answerLabel.setFont(new Font("Arial", Font.BOLD, 16));
            answerLabel.setBounds(470, 60 + i * verticalSpacing, 93, 20);
            answerLabel.setForeground(CommonConstants.white);
            add(answerLabel);

            answerRadioButtons[i] = new JRadioButton();
            answerRadioButtons[i].setBounds(440, 100 + i * verticalSpacing, 21, 21);
            answerRadioButtons[i].setBackground(null);
            buttonGroup.add(answerRadioButtons[i]);
            add(answerRadioButtons[i]);

            answerTextFields[i] = new JTextField();
            answerTextFields[i].setBounds(470, 90 + i * verticalSpacing, 310, 36);
            answerTextFields[i].setFont(new Font("Arial", Font.PLAIN, 16));
            answerTextFields[i].setForeground(CommonConstants.magenta);
            add(answerTextFields[i]);
        }

        // Set first radio button as default selected
        answerRadioButtons[0].setSelected(true);
    }

    private boolean validateInput() {
        if (questionTextArea.getText().trim().isEmpty()) return false;
        if (categoryTextField.getText().trim().isEmpty()) return false;
        for (JTextField field : answerTextFields) {
            if (field.getText().trim().isEmpty()) return false;
        }
        return true;
    }

    private void resetFields() {
        questionTextArea.setText("");
        categoryTextField.setText("");
        for (JTextField field : answerTextFields) {
            field.setText("");
        }
        buttonGroup.clearSelection();
        answerRadioButtons[0].setSelected(true); // Set default again
    }
}
