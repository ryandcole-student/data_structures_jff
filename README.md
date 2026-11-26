First run the `build.cmd` file to build the project, then `run.bat` will run the program in a command window (Note: this works on Windows). There is also `run.jar` file which is theoretically cross-platform, but I haven’t gotten that to work.

Note. If none if these commands work then you probably don’t have the **Java Development Kit (JDK)** installed on your machine. Download at install it first, then try again.

# Requirements

### What we were given
First, we were given a set of scaffolding class. By my analysis, the following two were the most important, since they were used in the Demo class, so we must first document the behavior to confirm exactly what these classes do, and what we are expected to do with them.

#### Aircraft Arrival Generator
The `AircraftArrivalGenerator` is actually a waiting area for Aircrafts. It is in fact a queue, since the first aircraft in is the first aircraft that comes out. It can hold a maximum of 2000 aircrafts.
- We can add new aircrafts to this queue using `add(Aircraft)` method.
- We can take an aircraft out using the `take()` method
- The `hasAtTick(int tick)` method checks if the next Aircraft arrives at the given tick.
- The `exhausted()` method tells when we have taken all Aircrafts out of the waiting area.
#### Arrival Processing Station
The `ArrivalProcessingStation` is a station that processes Aircrafts for a certain time period called `serviceTicks`. It processes one aircraft at a time. 
- The processing time is configured by the `configure(int)` method.
- We can close the station for certain periods using the `addClosure(int start,int end)`. It will then not process any Airplanes from `start` time to `end-1` time. There is a maximum of 200 closures for each station.
- The `completeIfDue(int tick)` checks if the current aircraft in the queue is due to finish processing at the specified tick.
- `canStart(int tick)` determines whether a new Aircraft can begin processing at the given tick. It simply checks if the station is closed, or there is an Aircraft currently there already, both of which would prevent a next Aircraft from starting.
- `start(Aircraft a,int tick)` starts processing the aircraft at the specified tick if it can, and schedules the completion time.
- `busy()` determines if there is currently an Aircraft at the station
- `processed()` gives the number of Airplanes that have been processed by the station so far.
- `getCurrentAircraftId()` gives the id of the current airplane at the station.

### What we must do
- Implement a bounded Queue. This class is to be called `ArrivalHoldingQueue` and should have custom FIFO: `enqueue`, `dequeue`, `isEmpty`, `isFull`, `size`, `capacity` ; It should not overwrite on full.
- Create a CSV Reader and Validator. It should parse files, validate schemas and report precise errors.
- 


# Assumptions

A few things were unclear in the project description, so we had to make some assumptions. Firstly, the project scenario stated that there were five routing queues. However, later it implies this information can be determined from the file anyway. When designing the algorithm, we took the simple assumption that there were five routing queues, however, later when designing the program, we decided it would be better to let the file determine this for us, as this will make our program solution work more generally. 

We have also assumed that the creation of test would best be accomplished by creating additional csv files, though this was not specified. Because the only way to input is either by the csv file or manually writing out the testing logic in code (which takes a lot longer). Additionally, we are not supposed to edit the csv files that were supplied. So we went ahead and created several csv test files and a main menu to select which to run. 




# UML Diagrams

```mermaid
classDiagram
direction LR
class ArrivalHoldingQueue{
	-head : Node
	-size : int
	-capacity : int
	-station : ArrivalProcessingStation
	-alternate: ArrivalHodingQueue
	-category: String
	-name: String
	+Queue(string,int,string,int,ArrivalHoldingQueue)
	+enqueue(Data) void
	+dequeue() Aircraft
	+isEmpty() boolean
	+isFull() boolean
	+getSize() int
	+getCapacity() int
	+getStation() ArrivalProcessingStation
	+getAlternate() ArrivalHodlingQueue
	+getCategory()
	+setAlternate(ArrivalHoldingQueue)
}

class Node{
	-data : Aircraft
	-next : Node
	+Node(Aircraft)
	+getData() Aircraft
	+setData(Data) void
	+getNext() Aircraft
	+setNext(Node) void
}

class Aircraft{
-id : string
-category : string
-arrivalTick : int
+Aircraft(string,string,int)
+getId() int
+getCategory() int
+getArrivalTick() int
}

ArrivalHoldingQueue *-- Node
Node *-- Aircraft

```

# Pseudocode

## For the Classes

#### The Node
```
NODE
    data <Aircraft>
    next <NODE>
END NODE
```

#### The Arrival Holding Queue
```
ARRIVALHOLDINGQUEUE
    head <NODE>
    size <integer>
    capacity <integer>
    station <AircraftProcessingStation>
    alternate <ArrivalHoldingQueue>
    category <string>
    name <string>
END ARRIVALHOLDINGQUEUE
```

#### The Simulation
```
SIMULATION
    generated <integer>
    processed <integer>
    rejected <integer>
    inService <integer>
    queuePeak<integer>
    status <string>
END SIMULATION
```

## For The Arrival Holding Queue

#### Enqueue
```
Algorithm enqueue(ref queue <ArrivalHoldingQueue>, val aircraft <Aircraft>)
# Insert an aircraft at the back of the queue
# Pre: queue is initialized and aircraft is a valid Aircraft object
# Post: Aircraft is inserted if the queue is not full
# Return: nothing

declare temp, temp2 as NODE

if queue->size < queue->capacity then
    allocate memory for temp

    if memory allocated for temp then
        temp->data <- aircraft
        temp->next <- empty node pointer

        if queue->head = empty node pointer then
            queue->head <- temp
        else
            temp2 <- queue->head

            while temp2->next != empty node pointer
                temp2 <- temp2->next
            end while

            temp2->next <- temp
        end if

        queue->size <- queue->size + 1
    else
        print "Out of Memory"
    end if
else
    print "Queue is Full"
end if
```

#### Dequeue 
```
Algorithm dequeue(ref queue <ArrivalHoldingQueue>)
# Remove and return the aircraft at the front of the queue
# Pre: queue is initialized
# Post: The first aircraft is removed and the queue size is decreased by 1
# Return: The removed Aircraft, or null if the queue is empty

declare temp as NODE
declare aircraft as Aircraft

if queue->head = empty node pointer then
    return null
else
    temp <- queue->head
    aircraft <- temp->data

    queue->head <- queue->head->next

    queue->size <- queue->size - 1

    deallocate memory for temp

    return aircraft
end if
```

## For the Simulation

#### Simulate

```
Algorithm simulate(generator <AircraftArrivalGenerator>,
                   queues <ArrivalHoldingQueue[]>,
                   stations <AircraftProcessingStation[]>)
# Execute the aircraft processing simulation
#
# Pre:
#   Aircraft arrival data is already loaded into the generator
#   Queues and stations are initialized and configured
#   All counters are initialized to zero
#
# Post:
#   Simulation terminates with SUCCESS, CAPACITY_BREACH or TIMEOUT
#
# Return: Simulation status

declare tick, i as integer
declare aircraft as Aircraft
declare assignedQueue as ArrivalHoldingQueue
declare status as string

tick <- 0
status <- "RUNNING"

while tick < 10000 AND status = "RUNNING"

    # 1. Complete services due at this tick

    for i <- 0 to length(stations)-1
        if stations[i]->completeIfDue(tick) = true then
            processed <- processed + 1
            inService <- inService - 1
        end if
    end for

    # 2. Process arrivals scheduled at this tick

    while generator->hasATick(tick) = true

        aircraft <- generator->take()
        generated <- generated + 1

        assignedQueue <- get queue assigned to aircraft category

        # Attempt assigned queue, then alternate

        while assignedQueue != null AND assignedQueue->isFull() = true
            assignedQueue <- assignedQueue->getAlternate()
        end while

        if assignedQueue = null then

            rejected <- rejected + 1
            status <- "CAPACITY_BREACH"

            break

        else

            assignedQueue->enqueue(aircraft)
            queued <- queued + 1

        end if

    end while

    if status = "CAPACITY_BREACH" then
        break
    end if

    # 3. Start services in station A-E order

    for i <- 0 to 4

        if stations[i]->canStart(tick) = true AND
           queues[i]->isEmpty() = false then

            aircraft <- queues[i]->dequeue()

            stations[i]->start(aircraft, tick)

            queued <- queued - 1
            inService <- inService + 1

        end if

    end for

    # 4. Capture queue peaks and trace

    for i <- 0 to 4
        if queues[i]->getSize() > queuePeaks[i] then
            queuePeaks[i] <- queues[i]->getSize()
        end if
    end for

    print simulation trace for tick

    # 5. Check accounting invariant

    if generated != processed + queued + inService + rejected then
        print "ACCOUNTING ERROR"
    end if

    # 6. Check successful completion

    if generator->exhausted() = true AND
       queued = 0 AND inService = 0 then

        status <- "SUCCESS"

    end if

    tick <- tick + 1

end while

if status = "RUNNING" then
    status <- "TIMEOUT"
end if

print final simulation report

return status
```

#### Replay
```
Algorithm replay(generator <AircraftArrivalGenerator>,
                 queues <ArrivalHoldingQueue[]>,
                 stations <AircraftProcessingStation[]>)
# Execute REPLAY mode using the specified aircraft arrival times
#
# Pre:
#   All aircraft arrival records have been loaded and validated
#   Arrival ticks are stored in the Aircraft objects
#   Queues and stations are initialized and configured
#
# Post:
#   Simulation is executed using the specified arrival times
#   Final simulation results are reported
#
# Return: Simulation status

declare status as string

status <- simulate(generator, queues, stations)

return status
```

#### Interval
```
Algorithm interval(sequence <Aircraft[]>,
                   queues <ArrivalHoldingQueue[]>,
                   stations <AircraftProcessingStation[]>)
# Execute INTERVAL mode using different arrival intervals
#
# Pre:
#   Aircraft sequence has been loaded and validated
#   Queues and stations are configured
#
# Post:
#   Four independent simulations are completed
#   The shortest tested successful interval is identified
#
# Return: Shortest successful interval, or NONE

declare intervals as integer[4]
declare results as string[4]
declare i, k as integer
declare bestInterval as integer
declare aircraft as Aircraft
declare status as string

intervals[0] <- 14
intervals[1] <- 9
intervals[2] <- 5
intervals[3] <- 2

bestInterval <- -1

for i <- 0 to 3

    # Reset queues, stations and counters

    for k <- 0 to 4

        queues[k]->clear()

        stations[k]->configure(getServiceTicks(k))

    end for

    generated <- 0
    processed <- 0
    rejected <- 0
    queued <- 0
    inService <- 0

    # Reset generator

    generator->next <- 0
    generator->count <- 0

    # Generate aircraft arrivals for current interval

    for k <- 0 to sequence->count - 1

        aircraft <- new Aircraft(
            sequence[k]->getId(),
            sequence[k]->getCategory(),
            k * intervals[i]
        )

        generator->add(aircraft)

    end for

    # Execute simulation

    status <- simulate(generator, queues, stations)

    results[i] <- status

end for

# Identify shortest successful interval

for i <- 0 to 3

    if results[i] = "SUCCESS" then

        if bestInterval = -1 OR intervals[i] < bestInterval then
            bestInterval <- intervals[i]
        end if

    end if

end for

if bestInterval = -1 then
    print "No tested interval qualifies for SUCCESS"
else
    print "Shortest successful interval: ", bestInterval
end if

return bestInterval
```


# Complexity Analysis



# CSV Schemas


# Test

### ideas
- show that the queue does not overwrite on full
- show that airplane ids are unique (hold on implement this!)