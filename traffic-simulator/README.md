# Adaptive Traffic Signal Simulator

A Java discrete-event simulation for COMP 2400 at the University of Manitoba. The model compares fixed traffic signals with signals that respond to queue lengths.

## Run the included example

From this directory with JDK 21, run

```sh
javac *.java
java TrafficSimulation signals.csv arrivals.csv 0
java TrafficSimulation signals.csv arrivals.csv 2
```

Each row in `signals.csv` gives the arterial and side-road green durations for one intersection in order. Each row in `arrivals.csv` gives an arrival time and entry location. Location 0 starts a trip through all intersections. A positive location identifies a side-road entry at that intersection, starting at 1. Use positive signal durations and a nonnegative integer extension cap.

The ten-car example is synthetic. Both runs should report an arterial average near 5.17. The side-road average rises from 2 to 3, an example of how an extension can hurt traffic on the opposing road.

## Scheduling

A priority queue processes light changes, crossings and arrivals in that order when timestamps tie. Each direction has its own FIFO queue. If the green queue is longer, the controller divides its length by the opposing queue length (at least one), rounds down and applies the cap. It allows one extension per green period. A cap of zero keeps the original schedule.

## Course experiment

I replayed the same 54 vehicles across three intersections using five caps. These are mean travel times in simulation units, measured from arrival to exit. The course inputs are separate from the public example and are omitted here.

| Extension cap | Arterial | Side road |
|---:|---:|---:|
| 0 | 9.28 | 17.07 |
| 1 | 8.48 | 15.59 |
| 2 | 8.56 | 15.07 |
| 5 | 10.16 | 13.00 |
| 10 | 11.60 | 11.38 |

A cap of two reduced average travel times by 7.8% and 11.7% respectively versus fixed timing. A cap of one gave the lowest arterial average. At five and ten, side-road trips got shorter while arterial trips took longer than under fixed timing. These results depend on the arrival pattern.
