# Checkout Lab
How much does sharing one checkout line change the wait when staffing stays fixed?

Run with Node.js 24. No packages or customer data are required.

    node simulator.js
    node --test

The simulation starts empty. A seeded generator (42) creates 500 synthetic visits with exponential interarrival times averaging one minute in the model and uniform service times between one and five minutes. All six scenarios replay identical visits. Wait is time until service starts, in minutes.

* Pooled customers take the next available cashier in arrival order.
* Separate queues use the shortest line including customers in service. Ties go to the lowest lane number. Customers cannot switch lines.

| Cashiers | Pooled mean | Separate mean | Pooled p95 | Separate p95 |
|---|---:|---:|---:|---:|
|3|6.15|6.46|22.52|23.93|
|4|0.71|0.92|3.34|4.06|
|5|0.18|0.30|1.28|2.23|

With four cashiers, the 95th-percentile wait was 3.34 minutes in one shared line and 4.06 minutes with separate lines. These are single-run simulation outputs. No employer supplied data. The p95 uses nearest rank.

## In progress
Next steps are repeated runs across seeds, confidence intervals for paired differences and modelling lunchtime peaks. The three-lane scenario has expected demand equal to capacity, so its short-run result should not be extrapolated to steady state.

## Interview walkthrough
Try visits [[0,10],[0,2],[1,1]] with two lanes. At minute one both lines contain one person. A shortest-line tie sends the third arrival to the slow lane for nine minutes of waiting. A shared queue serves them at minute two after one minute of waiting. The test suite checks both outcomes.
