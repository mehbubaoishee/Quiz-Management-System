package quiz;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class QuizSystem {

    private static final String USERS_FILE = "user.json";
    private static final String QUIZ_FILE = "quiz.json";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Quiz Management System ===");

        while (true) {
            System.out.print("\nEnter username: ");
            String username = sc.nextLine().trim();

            System.out.print("Enter password: ");
            String password = sc.nextLine().trim();

            User loggedInUser = login(username, password);

            if (loggedInUser != null) {
                System.out.println("\nWelcome " + loggedInUser.getUsername() + "!");

                if ("admin".equals(loggedInUser.getRole())) {
                    adminMenu(sc);
                } else if ("student".equals(loggedInUser.getRole())) {
                    studentMenu(sc);
                } else {
                    System.out.println("Unknown role!");
                }
            } else {
                System.out.println("Invalid username or password. Try again.");
            }

            System.out.print("\nDo you want to login again? (y/n): ");
            if (!"y".equalsIgnoreCase(sc.nextLine().trim())) {
                System.out.println("Goodbye!");
                break;
            }
        }

        sc.close();
    }


    // Read all users from users.json

    private static ArrayList<User> readUsers() {
        ArrayList<User> users = new ArrayList<>();

        JSONParser parser = new JSONParser();

        try (FileReader reader = new FileReader(USERS_FILE)) {
            Object obj = parser.parse(reader);
            JSONArray userArray = (JSONArray) obj;

            for (Object userObj : userArray) {
                JSONObject jsonUser = (JSONObject) userObj;

                String username = (String) jsonUser.get("username");
                String password = (String) jsonUser.get("password");
                String role = (String) jsonUser.get("role");

                users.add(new User(username, password, role));
            }
        } catch (IOException | ParseException e) {
            System.out.println("Error reading users.json: " + e.getMessage());
        }

        return users;
    }


    // Simple login check

    private static User login(String username, String password) {
        ArrayList<User> users = readUsers();

        for (User user : users) {
            if (username.equals(user.getUsername()) &&
                    password.equals(user.getPassword())) {
                return user;
            }
        }
        return null;
    }

    private static ArrayList<Question> readQuestions() {
        ArrayList<Question> questions = new ArrayList<>();
        JSONParser parser = new JSONParser();

        try (FileReader reader = new FileReader(QUIZ_FILE)) {
            Object obj = parser.parse(reader);
            JSONArray quizArray = (JSONArray) obj;

            for (Object qObj : quizArray) {
                JSONObject jsonQuestion = (JSONObject) qObj;

                String questionText = (String) jsonQuestion.get("question");
                String opt1 = (String) jsonQuestion.get("option1");
                String opt2 = (String) jsonQuestion.get("option2");
                String opt3 = (String) jsonQuestion.get("option3");
                String opt4 = (String) jsonQuestion.get("option4");
                long answerKeyLong = (long) jsonQuestion.get("answerkey");
                int answerKey = (int) answerKeyLong;

                Question q = new Question(questionText, opt1, opt2, opt3, opt4, answerKey);
                questions.add(q);
            }
        } catch (IOException | ParseException e) {
            System.out.println("Error reading quiz.json: " + e.getMessage());

        }

        return questions;
    }

    private static void addNewQuestion(Question newQuestion) {
        ArrayList<Question> allQuestions = readQuestions();

        allQuestions.add(newQuestion);

        JSONArray jsonArray = new JSONArray();

        for (Question q : allQuestions) {
            JSONObject obj = new JSONObject();
            obj.put("question", q.getQuestion());
            obj.put("option1", q.getOption1());
            obj.put("option2", q.getOption2());
            obj.put("option3", q.getOption3());
            obj.put("option4", q.getOption4());
            obj.put("answerkey", q.getAnswerKey());
            jsonArray.add(obj);
        }


        try (FileWriter file = new FileWriter(QUIZ_FILE)) {
            file.write(jsonArray.toJSONString());
            file.flush();
            System.out.println("Question saved successfully!");
        } catch (IOException e) {
            System.out.println("Error saving to quiz.json: " + e.getMessage());
        }
    }



    // Student Quiz 

    private static void studentMenu(Scanner sc) {
        System.out.println("Welcome to the Quiz!");
        System.out.println("We will throw you 10 questions. Each correct answer = 1 mark.");
        System.out.println("No negative marking. Good luck!\n");

        while (true) {
            System.out.print("Are you ready? Press 's' to start or 'q' to quit: ");
            String choice = sc.nextLine().trim().toLowerCase();

            if (choice.equals("q")) {
                System.out.println("Quiz cancelled. Returning to main menu...");
                break;
            }

            if (!choice.equals("s")) {
                System.out.println("Please press 's' or 'q'");
                continue;
            }

            takeQuiz(sc);

            System.out.print("\nWould you like to start again? (s = start / q = quit): ");
            if (!sc.nextLine().trim().toLowerCase().equals("s")) {
                System.out.println("Thank you for taking the quiz! Goodbye!");
                break;
            }
        }
    }

   // pick 10 random questions & score

    private static void takeQuiz(Scanner sc) {
        ArrayList<Question> allQuestions = readQuestions();

        if (allQuestions.isEmpty()) {
            System.out.println("No questions available yet! Ask admin to add some.");
            return;
        }

        Random rand = new Random();
        int score = 0;
        int totalQuestions = 10;

        System.out.println("\nStarting quiz... Good luck!\n");

        for (int i = 1; i <= totalQuestions; i++) {

            int randomIndex = rand.nextInt(allQuestions.size());
            Question q = allQuestions.get(randomIndex);

            q.printQuestion(i);

            System.out.print("Your answer (1-4): ");
            int userAnswer;
            try {
                userAnswer = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Marked as wrong.");
                userAnswer = -1; // wrong
            }

            if (userAnswer == q.getAnswerKey()) {
                score++;
                System.out.println("Correct!\n");
            } else {
                System.out.println("Wrong! Correct answer was: " + q.getAnswerKey() + "\n");
            }
        }

        // Show result
        System.out.println("Quiz finished!");
        System.out.println("Your score: " + score + " out of " + totalQuestions);

        if (score >= 8) {
            System.out.println("Excellent! You have got " + score + " out of 10");
        } else if (score >= 5) {
            System.out.println("Good. You have got " + score + " out of 10");
        } else if (score >= 3) {
            System.out.println("Very poor! You have got " + score + " out of 10");
        } else {
            System.out.println("Very sorry you are failed. You have got " + score + " out of 10");
        }
    }


    // Admin menu

    private static void adminMenu(Scanner sc) {
        System.out.println("Welcome Admin! You can add new questions to the question bank.");
        System.out.println("Press 'q' at any time to quit adding questions.\n");

        while (true) {
            System.out.print("Do you want to add a new question? (s = start / q = quit): ");
            String choice = sc.nextLine().trim().toLowerCase();

            if (choice.equals("q")) {
                System.out.println("Returning to main menu...");
                break;
            }

            if (!choice.equals("s")) {
                System.out.println("Please enter 's' or 'q'");
                continue;
            }


            System.out.print("Input your question: ");
            String questionText = sc.nextLine().trim();

            System.out.print("Input option 1: ");
            String opt1 = sc.nextLine().trim();

            System.out.print("Input option 2: ");
            String opt2 = sc.nextLine().trim();

            System.out.print("Input option 3: ");
            String opt3 = sc.nextLine().trim();

            System.out.print("Input option 4: ");
            String opt4 = sc.nextLine().trim();

            System.out.print("What is the answer key? (1,2,3,4): ");
            int answerKey;
            try {
                answerKey = Integer.parseInt(sc.nextLine().trim());
                if (answerKey < 1 || answerKey > 4) {
                    System.out.println("Invalid answer key! Must be 1-4. Question discarded.");
                    continue;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number! Question discarded.");
                continue;
            }

            Question newQ = new Question(questionText, opt1, opt2, opt3, opt4, answerKey);
            addNewQuestion(newQ);

            System.out.println("Saved successfully!\n");
        }
    }

}