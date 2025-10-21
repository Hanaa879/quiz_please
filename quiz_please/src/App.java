import database.Category;
import screens.CreateQuestionScreen;
import screens.QuizScreen;
import screens.TitleScreen;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {

                new TitleScreen().setVisible(true);
            }
        });
    }
}
