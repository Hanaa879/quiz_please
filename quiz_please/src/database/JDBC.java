package database;

import java.sql.*;
import java.util.ArrayList;

public class JDBC {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/quiz_please";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "hanaa$456";

    public static boolean saveQuestionCategoryAndAnswersToDatabase(String question, String category, String[] answers, int correctIndex) {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {

            Category categoryObj = getCategory(connection, category);
            if (categoryObj == null) {
                categoryObj = insertCategory(connection, category);
            }

            Question questionObj = insertQuestion(connection, categoryObj, question);
            if (questionObj == null) return false;

            return insertAnswers(connection, questionObj, answers, correctIndex);

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static ArrayList<Question> getQuestions(Category category) {
        ArrayList<Question> questions = new ArrayList<>();
        String query = "SELECT * FROM QUESTION WHERE CATEGORY_ID = ? ORDER BY RAND()";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
             PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setInt(1, category.getCategoryId());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int questionId = rs.getInt("QUESTION_ID");
                    int categoryId = rs.getInt("CATEGORY_ID");
                    String questionText = rs.getString("QUESTION_TEXT");
                    questions.add(new Question(questionId, categoryId, questionText));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to retrieve questions", e);
        }

        return questions;
    }

    private static Question insertQuestion(Connection connection, Category category, String questionText) {
        String query = "INSERT INTO QUESTION(CATEGORY_ID, QUESTION_TEXT) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, category.getCategoryId());
            stmt.setString(2, questionText);
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int questionId = rs.getInt(1);
                    return new Question(questionId, category.getCategoryId(), questionText);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to insert question", e);
        }
        return null;
    }

    public static Category getCategory(Connection connection, String categoryName) {
        String query = "SELECT * FROM CATEGORY WHERE CATEGORY_NAME = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, categoryName);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int categoryId = rs.getInt("CATEGORY_ID");
                    return new Category(categoryId, categoryName);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to get category", e);
        }
        return null;
    }

    // FIXED: This method now correctly retrieves all category names.
    public static ArrayList<String> getCategories() {
        ArrayList<String> categoryList = new ArrayList<>();
        String query = "SELECT CATEGORY_NAME FROM CATEGORY";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                categoryList.add(rs.getString("CATEGORY_NAME"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to retrieve categories", e);
        }

        return categoryList;
    }

    private static Category insertCategory(Connection connection, String categoryName) {
        String query = "INSERT INTO CATEGORY(CATEGORY_NAME) VALUES (?)";
        try (PreparedStatement stmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, categoryName);
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int categoryId = rs.getInt(1);
                    return new Category(categoryId, categoryName);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to insert category", e);
        }
        return null;
    }

    public static ArrayList<Answer> getAnswers(Question question) {
        ArrayList<Answer> answers = new ArrayList<>();
        String query = "SELECT * FROM ANSWER WHERE QUESTION_ID = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
             PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setInt(1, question.getQuestionId());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int answerId = rs.getInt("idanswer");           // fixed column name
                    int questionId = rs.getInt("question_id");      // fixed column name
                    String answerText = rs.getString("answer_text");// fixed column name
                    boolean isCorrect = rs.getBoolean("is_correct");// fixed column name
                    answers.add(new Answer(answerId, questionId, answerText, isCorrect));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to retrieve answers", e);
        }

        return answers;
    }

    private static boolean insertAnswers(Connection connection, Question question, String[] answers, int correctIndex) {
        String query = "INSERT INTO ANSWER(QUESTION_ID, ANSWER_TEXT, IS_CORRECT) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            for (int i = 0; i < answers.length; i++) {
                stmt.setInt(1, question.getQuestionId());
                stmt.setString(2, answers[i]);
                stmt.setBoolean(3, i == correctIndex);
                stmt.addBatch();
            }
            stmt.executeBatch();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to insert answers", e);
        }
    }

    public static Category getCategory(String categoryName) {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            Category category = getCategory(connection, categoryName);

            // If not found and it's one of the allowed, insert it
            if (category == null &&
                    (categoryName.equalsIgnoreCase("Java") || categoryName.equalsIgnoreCase("General"))) {

                return insertCategory(connection, categoryName);
            }

            return category;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to get or insert category", e);
        }
    }

}

