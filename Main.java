import java.util.Scanner;

public class Main {

    private static final String STATION_CONFIG_FILE = "station_config.csv";
    private static final String ARRIVALS_FILE      = "aircraft_arrivals.csv";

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
                    replaySimulation(ARRIVALS_FILE);
                    running = false;
                    break;

                case 2:
                    System.out.println("\n--> [2. Interval Simulation] selected.");
                    intervalSimulation("aircraft_sequence.csv");
                    running = false;
                    break;

                case 3:
                    System.out.println("\n--> [3. Run a Test] selected.");
                    runTests(scanner);
                    running = false;
                    break;

                default:
                    System.out.println("Option " + choice + " is not available. Please choose 1, 2, or 3.\n");
                    break;
            }
        }

        scanner.close();
    }

    private static boolean replaySimulation(String arrivalsFilename) {
        ArrivalHoldingQueue[] queues = loadStationConfig(STATION_CONFIG_FILE);
        if (queues == null) {
            return false;
        }

        CSVFile arrivals;
        try {
            arrivals = CSVReader.read(arrivalsFilename);
        } catch (IllegalArgumentException e) {
            // invalid CSV — the message says exactly which line failed
            System.err.println("Bad CSV: " + e.getMessage());
            return false;
        } catch (java.io.UncheckedIOException e) {
            // file missing, unreadable, etc.
            System.err.println("Cannot read file: " + e.getCause().getMessage());
            return false;
        }

        AircraftArrivalGenerator generator = new AircraftArrivalGenerator();

        // Load the aircraft arrivals
        for (int r = 1; r <= arrivals.getRowCount(); r++) {
            String aircraftId = arrivals.getValue("aircraft_id", r);
            String category   = arrivals.getValue("category", r);
            int time;

            try {
                time = Integer.parseInt(arrivals.getValue("time", r));
            } catch (NumberFormatException e) {
                System.out.println("Error at column " + r + " in " + arrivalsFilename
                        + ". Time should be an integer value");
                return false;
            }
            if (time < 0) {
                System.out.println("Error at column " + r + " in " + arrivalsFilename
                        + ". Time should be an integer value");
                return false;
            }

            Aircraft plane = new Aircraft(aircraftId, category, time);
            generator.add(plane);
        }

        SimulationController.replay(generator, queues);
        return true;
    }

    private static void intervalSimulation(String sequenceFilename) {
        ArrivalHoldingQueue[] queues = loadStationConfig(STATION_CONFIG_FILE);
        if (queues == null) {
            return;
        }


        CSVFile arrivals;
        try {
            arrivals = CSVReader.read(sequenceFilename);
        } catch (IllegalArgumentException e) {
            // invalid CSV — the message says exactly which line failed
            System.err.println("Bad CSV: " + e.getMessage());
            return;
        } catch (java.io.UncheckedIOException e) {
            // file missing, unreadable, etc.
            System.err.println("Cannot read file: " + e.getCause().getMessage());
            return;
        }


        Aircraft[] sequence = new Aircraft[arrivals.getRowCount()];
        for (int r = 1; r <= arrivals.getRowCount(); r++) {
            String aircraftId = arrivals.getValue("aircraft_id", r);
            String category   = arrivals.getValue("category", r);

            sequence[r-1] = new Aircraft(aircraftId, category, 0);
        }
        SimulationController.interval(sequence,queues);
    }

    private static ArrivalHoldingQueue[] loadStationConfig(String configFilename) {
        CSVFile config;
        try {
            config = CSVReader.read(configFilename);
        } catch (IllegalArgumentException e) {
            System.err.println("Bad CSV: " + e.getMessage());
            return null;
        } catch (java.io.UncheckedIOException e) {
            System.err.println("Cannot read file: " + e.getCause().getMessage());
            return null;
        }

        ArrivalHoldingQueue[] queues = new ArrivalHoldingQueue[500];

        // Load the Holding Queues and Stations
        for (int r = 1; r <= config.getRowCount(); r++) {
            String name          = config.getValue("station", r);
            String category      = config.getValue("category", r);
            String alternateName = config.getValue("alternate", r);
            int    capacity;
            int    serviceTicks;

            try {
                capacity     = Integer.parseInt(config.getValue("capacity", r));
                serviceTicks = Integer.parseInt(config.getValue("service_ticks", r));
            } catch (NumberFormatException e) {
                System.out.println("Error at column " + r + " in " + configFilename
                        + ". Time should be an integer value");
                return null;
            }
            if (capacity < 0) {
                System.out.println("Error at column " + r + " in " + configFilename
                        + ". Capacity should be positive");
                return null;
            }
            if (serviceTicks < 0) {
                System.out.println("Error at column " + r + " in " + configFilename
                        + ". Service ticks should be a positive value");
                return null;
            }

            ArrivalHoldingQueue alternate = findQueueByName(queues, alternateName);
            queues[r] = new ArrivalHoldingQueue(name, capacity, category, serviceTicks, alternate);
        }

        return queues;
    }

    public static void runTests(Scanner scanner){
        System.out.println("Choose a test to run:");
        System.out.println("  1. Test matrix T1 - Empty arrival file");
        System.out.println("  2. Test matrix T2 - One MAIL arrival at tick 0");
        System.out.println("  3. Test matrix T3 - Two arrivals at same tick");
        System.out.println("  4. Test matrix T4 - B full, A has space plane arrives");
        System.out.println("  5. Test matrix T5 -  B and A full, plane arrives");
        System.out.println("  6. Test matrix T6 - Station closed at arrival");
        System.out.println("  7. Test matrix T7 - Invalid category and duplicate Id");

        System.out.print("Enter your choice (1-3): ");

        // Read the full line and trim whitespace to avoid Scanner newline/whitespace traps
            String rawInput = scanner.nextLine();
            String input = rawInput.trim();

            if (input.isEmpty()) {
                System.out.println("Input was empty. Please enter 1, 2, or 3.\n");
                return;
            }

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input (\"" + input + "\"). Please enter a valid number (1, 2, or 3).\n");
               return;
            }

            switch(choice){
                case 1:
                    System.out.println("\n--> [1. Test matrix 1] selected.");
                    replaySimulation("test_tm_1.csv");
                    break;
                case 2:
                    System.out.println("\n--> [2. Test matrix 2] selected.");
                    replaySimulation("test_tm_2.csv");
                    break;
                case 3:
                    System.out.println("\n--> [3. Test matrix 3] selected.");
                    replaySimulation("test_tm_3.csv");
                    break;
                case 4:
                    System.out.println("\n--> [4. Test matrix 4] selected.");
                    replaySimulation("test_tm_4.csv");
                    break;
                case 5:
                    System.out.println("\n--> [5. Test matrix 5] selected.");
                    replaySimulation("test_tm_5.csv");
                    break;
                case 6:
                    System.out.println("\n--> [6. Test matrix 6] selected.");
                    replaySimulation("test_tm_6.csv");
                    break;
                case 7:
                    System.out.println("\n--> [7. Test matrix 7] selected.");
                    replaySimulation("test_tm_7.csv");
                    break;
            }



    }

    private static void printMenu() {
        System.out.println("Main Menu:");
        System.out.println("  1. Replay simulation");
        System.out.println("  2. Interval Simulation");
        System.out.println("  3. Run a Test");
    }

    private static ArrivalHoldingQueue findQueueByName(ArrivalHoldingQueue[] list, String name) {
        for (int i = 0; i < list.length; i++) {
            if (list[i] != null && list[i].getName() != null && list[i].getName().equals(name)) {
                return list[i];
            }
        }
        return null;
    }
}
