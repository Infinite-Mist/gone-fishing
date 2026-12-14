import java.util.Scanner;

public class Menu {

    public void mainMenu() {
        Scanner uInput = new Scanner(System.in);



        System.out.println("Welcome to the Pond! ");

        System.out.println("1. Start");
        System.out.println("2. Options");
        System.out.println("3. Quit");

        String choice = uInput.nextLine();

        if (choice.equals("1") || choice.equalsIgnoreCase("start")) {

            startGame();

        } else if (choice.equals("2") || choice.equalsIgnoreCase("options")) {

            startOptions();
        } else if (choice.equals("3") || choice.equalsIgnoreCase("quit")) {

            System.out.println("Game Closed");
        }
        else {
            System.out.println("Invalid Choice");
        }

    }

    public void startGame() {
        System.out.println("test");


    }

    public void startOptions() {
        System.out.println("test2");
    }
}
