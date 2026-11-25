import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
	
        System.out.println("========================================");
        System.out.println("         Jamaica Flies Forever          ");
        System.out.println("========================================");
        System.out.println("Simulation & testing menu. Select an option");
        System.out.println("below to replay a run, configure an interval");
        System.out.println("simulation, or execute a test routine.");
        System.out.println();


        while (running) {
            printMenu();
            System.out.print("Enter your choice (1-3): ");

            // Read the full line and trim whitespace to avoid Scanner newline/whitespace traps
            String rawInput = scanner.nextLine();
            String input = rawInput.trim();

            if (input.isEmpty()) {
                System.out.println("Input was empty. Please enter 1, 2, or 3.\n");
                continue;
            }

            // Reject multi-token inputs like "1 abc" or accidental spaces inside numbers
            if (input.matches("\\S+\\s+\\S+")) {
                System.out.println("Unexpected extra input (\"" + input + "\"). Please enter a single number (1-3).\n");
                continue;
            }

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input (\"" + input + "\"). Please enter a valid number (1, 2, or 3).\n");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.println("\n--> [1. Replay simulation] selected.");
                   
                   CSVFile arrivals = CSVReader.read("aircraft_arrivals.csv");
                   AircraftArrivalGenerator generator = new AircraftArrivalGenerator();

                   for (int r = 1; r <= arrivals.getRowCount(); r++) {
                      int time = 0; // for now
                      String aircraftId = arrivals.getValue("aircraft_id",r);
                      String category = arrivals.getValue("category",r);

                      try{
                        time = Integer.parseInt(arrivals.getValue("time",r));
                      }catch(NumberFormatException e){
                        System.out.println("Error at column "+r+" in aircraft_arrivals.csv. Time should be an integer value");
                        return;
                      }
                    if(time < 0){
                        System.out.println("Error at column "+r+" in aircraft_arrivals.csv. Time should be an integer value");
                        return;
                    }

                    Aircraft plane = new Aircraft(aircraftId,category,time);
                    generator.add(plane);

                   }
                    

                    // TODO: Call replaySimulation(scanner);
                    running = false;
                    break;

                case 2:
                    System.out.println("\n--> [2. Interval Simulation] selected.");
                    // TODO: Call intervalSimulation(scanner);
                    running = false;
                    break;

                case 3:
                    System.out.println("\n--> [3. Run a Test] selected.");
                    // TODO: Call runTest(scanner);
                    running = false;
                    break;

                default:
                    System.out.println("Option " + choice + " is not available. Please choose 1, 2, or 3.\n");
                    break;
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("Main Menu:");
        System.out.println("  1. Replay simulation");
        System.out.println("  2. Interval Simulation");
        System.out.println("  3. Run a Test");
    }
}
