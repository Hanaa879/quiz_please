package screens;

import constants.CommonConstants;
import database.Category;
import database.JDBC;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class TitleScreen extends JFrame {
    private JComboBox<String> categoriesMenu;
    private JTextField numOfQuestionsTextField;

    public TitleScreen() {
        super("Title Screen");

        setSize(480, 565);
        setLayout(null);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.pink);

        addGuiComponents();
    }

    private void addGuiComponents() {
        JLabel titleLabel = new JLabel(" Quiz Game!");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setBounds(45, 20, 390, 45);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setForeground(CommonConstants.white);
        add(titleLabel);

        JLabel chooseCategoryLabel = new JLabel("Choose a Category");
        chooseCategoryLabel.setFont(new Font("Arial", Font.BOLD, 16));
        chooseCategoryLabel.setBounds(45, 90, 390, 43);
        chooseCategoryLabel.setHorizontalAlignment(SwingConstants.CENTER);
        chooseCategoryLabel.setForeground(CommonConstants.white);
        add(chooseCategoryLabel);

        ArrayList<String> categoryList = JDBC.getCategories();
        categoriesMenu = new JComboBox<>(categoryList.toArray(new String[0]));
        categoriesMenu.setBounds(65, 130, 337, 30);
        categoriesMenu.setForeground(CommonConstants.magenta);
        add(categoriesMenu);

        JLabel numOfQuestionsLabel = new JLabel("Number of Questions:");
        numOfQuestionsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        numOfQuestionsLabel.setBounds(45, 190, 180, 26);
        numOfQuestionsLabel.setForeground(CommonConstants.white);
        add(numOfQuestionsLabel);

        numOfQuestionsTextField = new JTextField("10");
        numOfQuestionsTextField.setFont(new Font("Arial", Font.BOLD, 16));
        numOfQuestionsTextField.setBounds(230, 190, 100, 26);
        numOfQuestionsTextField.setHorizontalAlignment(SwingConstants.CENTER);
        numOfQuestionsTextField.setForeground(CommonConstants.magenta);
        add(numOfQuestionsTextField);

        JButton startButton = new JButton("Start");
        startButton.setFont(new Font("Arial", Font.BOLD, 16));
        startButton.setForeground(CommonConstants.magenta);
        startButton.setBackground(CommonConstants.white);
        startButton.setBounds(65, 290, 262, 45);
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validateInput()) {
                    Category category = JDBC.getCategory(categoriesMenu.getSelectedItem().toString());

                    if (category == null) return;

                    int numOfQuestions = Integer.parseInt(numOfQuestionsTextField.getText());

                    QuizScreen quizScreen = new QuizScreen(category, numOfQuestions);
                    quizScreen.setLocationRelativeTo(TitleScreen.this);
                    TitleScreen.this.dispose();
                    quizScreen.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(TitleScreen.this, "Please enter a valid number and select a category.", "Input Error", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        add(startButton);

        JButton exitButton = new JButton("Exit");
        exitButton.setFont(new Font("Arial", Font.BOLD, 16));
        exitButton.setForeground(CommonConstants.magenta);
        exitButton.setBackground(CommonConstants.white);
        exitButton.setBounds(65, 350, 262, 45);
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                TitleScreen.this.dispose();
            }
        });
        add(exitButton);

        JButton createAQuestionButton = new JButton("Create A Question");
        createAQuestionButton.setFont(new Font("Arial", Font.BOLD, 16));
        createAQuestionButton.setForeground(CommonConstants.magenta);
        createAQuestionButton.setBackground(CommonConstants.white);
        createAQuestionButton.setBounds(65, 420, 262, 45);
        createAQuestionButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                CreateQuestionScreen createQuestionScreen = new CreateQuestionScreen();
                createQuestionScreen.setLocationRelativeTo(TitleScreen.this);
                TitleScreen.this.dispose();
                createQuestionScreen.setVisible(true);
            }
        });
        add(createAQuestionButton);
    }

    // ✅ Fixed input validation
    private boolean validateInput() {
        String numText = numOfQuestionsTextField.getText().trim();

        if (numText.isEmpty()) return false;

        try {
            int number = Integer.parseInt(numText);
            if (number <= 0) return false;
        } catch (NumberFormatException e) {
            return false;
        }

        return categoriesMenu.getSelectedItem() != null;
    }
}
