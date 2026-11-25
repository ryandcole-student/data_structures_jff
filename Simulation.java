
public class Simulation {

    private static final int MAX_TICKS = 10000;

    // Simulation counters
    private static int generated;
    private static int processed;
    private static int rejected;
    private static int queued;
    private static int inService;

    // Queue statistics
    private static int[] queuePeaks;

    // Current simulation tick
    private static int tick;


    // Resets the simulation counters before a run.
    private static void reset(int numberOfQueues) {

        generated = 0;
        processed = 0;
        rejected = 0;
        queued = 0;
        inService = 0;

        tick = 0;

        queuePeaks = new int[numberOfQueues];
    }


    /*
     * Runs the simulation using the arrival ticks
     * already stored in the generator.
     */
    public static String simulate(
            AircraftArrivalGenerator generator,
            ArrivalHoldingQueue[] queues,
            ArrivalProcessingStation[] stations) {

        reset(queues.length);

        String status = "RUNNING";

        while (tick < MAX_TICKS && status.equals("RUNNING")) {

            // 1. Complete services due at this tick.

            for (int i = 0; i < stations.length; i++) {

                if (stations[i].completeIfDue(tick)) {
                    processed++;
                    inService--;
                }
            }


            // 2. Process arrivals scheduled for this tick.

            while (generator.hasAtTick(tick)) {

                Aircraft aircraft = generator.take();
                generated++;

                // Find the queue assigned to this aircraft.
                ArrivalHoldingQueue assignedQueue = null;

                for (int i = 0; i < queues.length; i++) {

                    if (queues[i].getCategory().equals(
                            aircraft.getCategory())) {

                        assignedQueue = queues[i];
                        break;
                    }
                }

                // Try the assigned queue and its alternates.
                while (assignedQueue != null
                        && assignedQueue.isFull()) {

                    assignedQueue = assignedQueue.getAlternate();
                }

                // Reject the aircraft if no queue has capacity.
                if (assignedQueue == null) {

                    rejected++;
                    status = "CAPACITY_BREACH";
                    break;

                } else {

                    assignedQueue.enqueue(aircraft);
                    queued++;
                }
            }


            // 3. Start services at available stations.

            if (!status.equals("CAPACITY_BREACH")) {

                for (int i = 0; i < stations.length; i++) {

                    if (stations[i].canStart(tick)
                            && !queues[i].isEmpty()) {

                        Aircraft aircraft = queues[i].dequeue();

                        stations[i].start(aircraft, tick);

                        queued--;
                        inService++;
                    }
                }
            }


            // 4. Update queue peaks.

            for (int i = 0; i < queues.length; i++) {

                if (queues[i].getSize() > queuePeaks[i]) {
                    queuePeaks[i] = queues[i].getSize();
                }
            }


            // 5. Print the current state (optional).

            System.out.println("Tick: " + tick);

            for (int i = 0; i < queues.length; i++) {

                System.out.println(
                    queues[i].getSize() + "/" +
                    queues[i].getCapacity()
                );
            }


            // 6. Check accounting invariant.

            if (generated != processed + queued
                    + inService + rejected) {

                throw new IllegalStateException(
                    "Simulation accounting error at tick " + tick
                );
            }


            // 7. Check whether the simulation is complete.

            if (status.equals("CAPACITY_BREACH")) {
                tick++;
                break;
            }

            boolean stationsIdle = true;

            for (ArrivalProcessingStation station : stations) {

                if (station.busy()) {
                    stationsIdle = false;
                    break;
                }
            }

            if (generator.exhausted()
                    && queued == 0
                    && inService == 0
                    && stationsIdle) {

                status = "SUCCESS";
            }

            tick++;
        }


        if (status.equals("RUNNING")) {
            status = "TIMEOUT";
        }


        // Final report.
        System.out.println("\nSimulation result: " + status);
        System.out.println("Generated: " + generated);
        System.out.println("Processed: " + processed);
        System.out.println("Rejected: " + rejected);

        for (int i = 0; i < queuePeaks.length; i++) {

            System.out.println(
                "Queue " + i + " peak: " + queuePeaks[i]
            );
        }

        return status;
    }


    /*
     * REPLAY mode.
     *
     * The generator already contains the specified arrival ticks.
     */
    public static String replay(
            AircraftArrivalGenerator generator,
            ArrivalHoldingQueue[] queues,
            ArrivalProcessingStation[] stations) {

        return simulate(generator, queues, stations);
    }


    /*
     * INTERVAL mode.
     *
     * Runs the same aircraft sequence using intervals
     * of 14, 9, 5 and 2 ticks.
     */
    public static int interval(
            Aircraft[] sequence,
            ArrivalHoldingQueue[] queues,
            ArrivalProcessingStation[] stations) {

        int[] intervals = {14, 9, 5, 2};

        String[] results = new String[intervals.length];

        int shortestSuccessful = -1;


        for (int i = 0; i < intervals.length; i++) {

            // Create a generator for this interval.
            AircraftArrivalGenerator generator =
                new AircraftArrivalGenerator();

            // Generate aircraft with the new arrival ticks.
            for (int k = 0; k < sequence.length; k++) {

                Aircraft original = sequence[k];

                Aircraft aircraft = new Aircraft(
                    original.getId(),
                    original.getCategory(),
                    k * intervals[i]
                );

                generator.add(aircraft);
            }


            // Run using the supplied queues and stations.
            // These must be reset to their original configuration
            // before each run.

            results[i] = simulate(generator, queues, stations);

            System.out.println(
                "Interval " + intervals[i] +
                ": " + results[i]
            );
        }


        // Find the shortest interval that achieved SUCCESS.

        for (int i = 0; i < intervals.length; i++) {

            if (results[i].equals("SUCCESS")) {

                if (shortestSuccessful == -1
                        || intervals[i] < shortestSuccessful) {

                    shortestSuccessful = intervals[i];
                }
            }
        }


        if (shortestSuccessful == -1) {

            System.out.println("No successful interval found.");

        } else {

            System.out.println(
                "Shortest successful interval: "
                + shortestSuccessful
            );
        }

        return shortestSuccessful;
    }
}
