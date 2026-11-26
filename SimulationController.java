public class SimulationController {

    private static final int MAX_TICKS = 10000;

    // Simulation counters
    private static int generated;
    private static int processed;
    private static int rejected;
    private static int queued;
    private static int inService;

    private static String status;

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
     *
     * Each queue owns its station (queue.getStation()),
     * so no separate stations array is needed.
     */
    public static String simulate(
            AircraftArrivalGenerator generator,
            ArrivalHoldingQueue[] queues) {

        reset(queues.length);

        status = "RUNNING";

        System.out.println("Simulation started");

        while (tick < MAX_TICKS && status.equals("RUNNING")) {

            // 1. Complete services due at this tick.

            for (ArrivalHoldingQueue queue : queues) {
                String current = "";
                if(queue != null)
                    current = queue.getStation().getCurrentAircraftId();
                if (queue != null && queue.getStation().completeIfDue(tick)) {
                    System.out.println("Aircraft "+current+"finished processing at station "+queue.getName()+" at tick "+tick);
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

                System.out.println("Aircraft "+aircraft.getId()+" arrived at tick "+tick);

                for (ArrivalHoldingQueue queue : queues) {

                    if (queue !=null && queue.getCategory().equals(
                            aircraft.getCategory())) {

                        assignedQueue = queue;
                        String availability = assignedQueue.isFull()?" this queue is full ":" this queue has space ";

                        System.out.println("Aircraft "+aircraft.getId() + " was assigned queue "+assignedQueue.getName() + availability);
                        break;
                    }
                }

                // Try the assigned queue and its alternates.
                while (assignedQueue != null
                        && assignedQueue.isFull()) {

                        assignedQueue = assignedQueue.getAlternate();
                        if(assignedQueue == null) break;
                        String availability = assignedQueue.isFull()?" this queue is full ":" this queue has space ";
                        System.out.println("Aircraft "+aircraft.getId()+" was redirected to queue "+ assignedQueue.getName() + availability + "(" +assignedQueue.getSize() + "/" + assignedQueue.getCapacity()+")");

                }

                // Reject the aircraft if no queue has capacity.
                if (assignedQueue == null) {
                    System.out.println("Capacity breach. All queues were full");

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

                for (ArrivalHoldingQueue queue : queues) {
                    if(queue == null) continue;

                    ArrivalProcessingStation station = queue.getStation();

                    if (station.canStart(tick) && !queue.isEmpty()) {

                        Aircraft aircraft = queue.dequeue();

                        station.start(aircraft, tick);

                        System.out.println("Started processing " + aircraft.getId() + " at queue "+queue.getName()); 

                        queued--;
                        inService++;
                    }
                }
            }


            // 4. Update queue peaks.

            for (int i = 0; i < queues.length; i++) {

                if (queues[i]!=null && queues[i].getSize() > queuePeaks[i]) {
                    queuePeaks[i] = queues[i].getSize();
                }
            }


            // 5. Print the current state (optional).

            System.out.println("Tick: " + tick);

            for (ArrivalHoldingQueue queue : queues) {

            if(queue != null)
                System.out.println(
                    "Queue " + queue.getName() + " " + queue.getSize() + "/" + queue.getCapacity()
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

            for (ArrivalHoldingQueue queue : queues) {
                if(queue == null) continue;

                if (queue.getStation().busy()) {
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
            if(queues[i] == null) continue;
            System.out.println(
                "Queue " + queues[i].getName() + " peak: " + queuePeaks[i]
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
            ArrivalHoldingQueue[] queues) {

        System.out.println("Replay Simulation started");
        return simulate(generator, queues);
    }


    /*
     * INTERVAL mode.
     *
     * Runs the same aircraft sequence using intervals
     * of 14, 9, 5 and 2 ticks.
     */
    public static int interval(
            Aircraft[] sequence,
            ArrivalHoldingQueue[] queues) {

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


            // Run using the supplied queues.
            // These must be reset to their original configuration
            // before each run.

            results[i] = simulate(generator, queues);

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

    public String results(){
        return "";
    }
}
