
import java.io.*;
import java.util.*;

class Question {
    String question, opt1, opt2, opt3, opt4;
    int correctOption;

    public Question(String question, String opt1, String opt2, String opt3, String opt4, int correctOption) {
        this.question = question;
        this.opt1 = opt1;
        this.opt2 = opt2;
        this.opt3 = opt3;
        this.opt4 = opt4;
        this.correctOption = correctOption;
    }

    @Override
    public String toString() {
        return question + "|" + opt1 + "|" + opt2 + "|" + opt3 + "|" + opt4 + "|" + correctOption;
    }
}

public class QuizSystem {
    static final String QUESTIONS_FILE = "questions.txt";
    static final String RESULTS_FILE = "results.txt";
    static Scanner sc = new Scanner(System.in);
    static List<Question> questionList = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        loadQuestions();

        while (true) {
            System.out.println("\n--- Quiz System ---");
            System.out.println("1. Admin");
            System.out.println("2. User");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            switch (choice) {
                case 1 -> adminPanel();
                case 2 -> userPanel();
                case 3 -> System.exit(0);
                default -> System.out.println("Invalid option.");
            }
        }
    }

    static void loadQuestions() {
        questionList.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(QUESTIONS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 6) {
                    Question q = new Question(parts[0], parts[1], parts[2], parts[3], parts[4], Integer.parseInt(parts[5]));
                    questionList.add(q);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading questions.");
        }
    }

    static void saveQuestions() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(QUESTIONS_FILE))) {
            for (Question q : questionList) {
                bw.write(q.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving questions.");
        }
    }

    static void adminPanel() {
        System.out.print("Enter Admin Password: ");
        sc.nextLine(); // consume newline
        String password = sc.nextLine();
        if (!password.equals("admin123")) {
            System.out.println("Wrong password!");
            return;
        }

        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. View Questions");
            System.out.println("2. Add Question");
            System.out.println("3. Delete Question");
            System.out.println("4. Back to Main Menu");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline
            switch (choice) {
                case 1 -> {
                    int i = 1;
                    for (Question q : questionList) {
                        System.out.println(i++ + ". " + q.question);
                    }
                }
                case 2 -> {
                    System.out.print("Enter question: ");
                    String q = sc.nextLine();
                    System.out.print("Option 1: ");
                    String o1 = sc.nextLine();
                    System.out.print("Option 2: ");
                    String o2 = sc.nextLine();
                    System.out.print("Option 3: ");
                    String o3 = sc.nextLine();
                    System.out.print("Option 4: ");
                    String o4 = sc.nextLine();
                    System.out.print("Correct option number (1-4): ");
                    int correct = sc.nextInt();
                    questionList.add(new Question(q, o1, o2, o3, o4, correct));
                    saveQuestions();
                    System.out.println("Question added.");
                }
                case 3 -> {
                    System.out.print("Enter question number to delete: ");
                    int qno = sc.nextInt();
                    if (qno >= 1 && qno <= questionList.size()) {
                        questionList.remove(qno - 1);
                        saveQuestions();
                        System.out.println("Question deleted.");
                    } else {
                        System.out.println("Invalid question number.");
                    }
                }
                case 4 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static void userPanel() {
        sc.nextLine(); // consume newline
        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        if (questionList.size() < 1) {
            System.out.println("No questions available.");
            return;
        }

        int score = 0;
        int total = questionList.size();

        Collections.shuffle(questionList);
        for (Question q : questionList) {
            System.out.println("\n" + q.question);
            System.out.println("1. " + q.opt1);
            System.out.println("2. " + q.opt2);
            System.out.println("3. " + q.opt3);
            System.out.println("4. " + q.opt4);
            System.out.print("Your answer: ");
            int ans = sc.nextInt();
            if (ans == q.correctOption) {
                score++;
            }
        }

        System.out.println("\nQuiz completed! Your score: " + score + "/" + total);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RESULTS_FILE, true))) {
            bw.write(name + " scored " + score + "/" + total);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error writing result.");
        }
    }
}
