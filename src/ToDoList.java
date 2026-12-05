package todolist;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Ministry Task Manager
 *
 * Original Project: Java To-Do List
 * Original Developer: nurulashraf
 * Modified By: [Your Name]
 *
 * Description:
 * A task management application that allows users to add,
 * view, complete, delete, save, and load tasks.
 *
 * Original GitHub Repository:
 * https://github.com/nurulashraf/java-todo-list
 */
public class ToDoList {

    // Represents an individual task.
    static class Task {

        String description;
        boolean isDone;

        Task(String description) {
            this.description = description;
            this.isDone = false;
        }

        @Override
        public String toString() {
            return (isDone ? "[X] " : "[ ] ") + description;
        }
    }

    // Stores all tasks in memory.
    static final ArrayList<Task> tasks = new ArrayList<>();

    // Reads user input.
    static final Scanner scanner = new Scanner(System.in);

    // File used for permanent task storage.
    private static final Path TASK_FILE = Path.of("tasks.txt");

    /**
     * Starts the application and loads previously saved tasks.
     */
    public static void main(String[] args) {

        try {
            loadTasks();
        } catch (IOException e) {
            System.out.println("Unable to load tasks: "
                    + e.getMessage());
            return;
        }

        int choice;

        do {
            printMenu();

            choice = getIntInput("Choose an option: ");

            switch (choice) {
                case 1 -> addTask();
                case 2 -> viewTasks();
                case 3 -> markTaskCompleted();
                case 4 -> deleteTask();
                case 5 -> System.out.println("Goodbye!");
                default -> System.out.println(
                        "Invalid menu option.");
            }

        } while (choice != 5);
    }

    /**
     * Displays the main application menu.
     */
    private static void printMenu() {

        System.out.println("\n== MINISTRY TASK MANAGER ==");
        System.out.println("1. Add a Task");
        System.out.println("2. View All Tasks");
        System.out.println("3. Mark Task as Completed");
        System.out.println("4. Delete a Task");
        System.out.println("5. Exit");
    }

    /**
     * Adds a new task and saves the updated task list.
     */
    private static void addTask() {

        System.out.print("Enter task description: ");

        String description = scanner.nextLine().trim();

        // Prevent empty task descriptions.
        if (description.isEmpty()) {
            System.out.println(
                    "Task description cannot be empty.");
            return;
        }

        tasks.add(new Task(description));

        if (saveTasks()) {
            System.out.println("Task added and saved.");
        } else {
            // Undo the change if saving fails.
            tasks.remove(tasks.size() - 1);
        }
    }

    /**
     * Displays all existing tasks and completion statuses.
     */
    private static void viewTasks() {

        if (tasks.isEmpty()) {
            System.out.println("No tasks available.");
            return;
        }

        System.out.println("\nYour Tasks:");

        for (int i = 0; i < tasks.size(); i++) {

            System.out.println(
                    (i + 1) + ". " + tasks.get(i));
        }
    }

    /**
     * Marks a selected task as completed.
     */
    private static void markTaskCompleted() {

        viewTasks();

        if (tasks.isEmpty()) {
            return;
        }

        int index = getIntInput(
                "Enter task number to complete: ") - 1;

        // Validate the selected task number.
        if (index < 0 || index >= tasks.size()) {
            System.out.println("Invalid task number.");
            return;
        }

        Task task = tasks.get(index);

        boolean previousStatus = task.isDone;

        task.isDone = true;

        if (saveTasks()) {
            System.out.println("Completed task saved.");
        } else {
            // Restore the previous status if saving fails.
            task.isDone = previousStatus;
        }
    }

    /**
     * Deletes a selected task and saves the updated list.
     */
    private static void deleteTask() {

        viewTasks();

        if (tasks.isEmpty()) {
            return;
        }

        int index = getIntInput(
                "Enter task number to delete: ") - 1;

        // Validate the selected task number.
        if (index < 0 || index >= tasks.size()) {
            System.out.println("Invalid task number.");
            return;
        }

        Task removed = tasks.remove(index);

        if (saveTasks()) {
            System.out.println(
                    "Task deleted and changes saved.");
        } else {
            // Restore the deleted task if saving fails.
            tasks.add(index, removed);
        }
    }

    /**
     * Saves all tasks and completion statuses to a text file.
     *
     * @return true if saving succeeds, otherwise false
     */
    private static boolean saveTasks() {

        List<String> lines = new ArrayList<>();

        // Convert each task into a line of text.
        for (Task task : tasks) {

            lines.add(task.isDone + "|" + task.description);
        }

        // Temporary file helps protect existing saved data.
        Path temporaryFile = Path.of("tasks.txt.tmp");

        try {

            Files.write(temporaryFile, lines);

            try {

                Files.move(
                        temporaryFile,
                        TASK_FILE,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                        temporaryFile,
                        TASK_FILE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            return true;

        } catch (IOException e) {

            System.out.println("Unable to save tasks: "
                    + e.getMessage());

            return false;
        }
    }

    /**
     * Loads previously saved tasks from tasks.txt.
     *
     * @throws IOException if the file cannot be read
     * or contains invalid data
     */
    private static void loadTasks() throws IOException {

        // First-time users will not have a saved file.
        if (Files.notExists(TASK_FILE)) {
            return;
        }

        List<String> lines = Files.readAllLines(TASK_FILE);

        ArrayList<Task> loadedTasks = new ArrayList<>();

        for (String line : lines) {

            // Separate completion status from description.
            String[] parts = line.split("\\|", 2);

            // Validate the saved information.
            if (parts.length != 2
                    || !(parts[0].equals("true")
                    || parts[0].equals("false"))
                    || parts[1].isBlank()) {

                throw new IOException(
                        "Invalid data in tasks.txt");
            }

            // Recreate the saved task.
            Task task = new Task(parts[1]);

            // Restore its completion status.
            task.isDone = Boolean.parseBoolean(parts[0]);

            loadedTasks.add(task);
        }

        // Replace the current list only after validation.
        tasks.clear();
        tasks.addAll(loadedTasks);

        System.out.println("Loaded "
                + tasks.size() + " saved task(s).");
    }

    /**
     * Reads and validates integer input from the user.
     *
     * @param message prompt displayed to the user
     * @return valid integer entered by the user
     */
    private static int getIntInput(String message) {

        while (true) {

            System.out.print(message);

            try {

                return Integer.parseInt(
                        scanner.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number.");
            }
        }
    }
}