# CMP2006 starter kit — Semester 1 2026/2027
Due: 20 November 2026

## Files
- aircraft_arrivals.csv: REPLAY events (stable order on same tick)
- aircraft_sequence.csv: INTERVAL entries (entry k arrives at k × interval)
- station_config.csv: station capacities, categories, fallbacks and service ticks
- station_closures.csv: half-open windows [start_tick,end_tick)

## Scaffolding
Use cpp/ReferenceClasses.hpp or java/ReferenceClasses.java. The reference classes do not read CSVs, implement the required queues, route aircraft, or produce complete simulation results. Write those components yourself.

## Build demonstration
C++: `g++ -std=c++17 -Wall -Wextra cpp/demo.cpp -o demo && ./demo`
Java 17: `javac java/Aircraft.java java/ClosureWindow.java java/AircraftArrivalGenerator.java java/ArrivalProcessingStation.java java/Demo.java && java -cp java Demo`

The demonstration is not a complete simulation. See the assessment specification for tick ordering and submission requirements.
