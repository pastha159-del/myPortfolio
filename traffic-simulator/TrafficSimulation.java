import java.io.*;
import java.util.*;

public class TrafficSimulation {


    private final HashMap<Integer, Car> cars =
        new HashMap<>();

    private final ArrayList<Intersection> intersections =
        new ArrayList<>();

    private final PriorityQueue<Event> events =
        new PriorityQueue<>();

    private final HashMap<Integer, Queue<WaitingCar>>
        arterialWaiting = new HashMap<>();

    private final HashMap<Integer, Queue<WaitingCar>>
        sideWaiting = new HashMap<>();

   
    private int remaining = 0;

    private int arterialCount = 0;
    private int sideCount = 0;

    private long arterialTotal = 0;
    private long sideTotal = 0;

    private final int maxExtension;

    public TrafficSimulation() {
        this(0);
    }

    public TrafficSimulation(int maxExtension) {
        this.maxExtension = maxExtension;
    }
  
    public void readIntersections(String filename)
        throws IOException {

        try (Scanner file = new Scanner(new File(filename))) {

            while (file.hasNextLine()) {

                String line = file.nextLine().trim();

                if (line.isEmpty())
                    continue;

                String[] data = line.split(",");

                int a = Integer.parseInt(data[0].trim());
                int s = Integer.parseInt(data[1].trim());

                intersections.add(new Intersection(a, s));

                int i = intersections.size();

                arterialWaiting.put(i, new ArrayDeque<>());
                sideWaiting.put(i, new ArrayDeque<>());

                events.add( new Event(a, Event.Type.LIGHT, i, 0));

                System.out.println(  "Intersection " + i + ": " + a + ", " + s  );
            }
        }
    }

  public void readCars(String filename)
        throws IOException {
        try (Scanner file = new Scanner(new File(filename))) {

            int id = 0;
            while (file.hasNextLine()) {
                String line = file.nextLine().trim();
                if (line.isEmpty())
                    continue;
                String[] data = line.split(",");
                int time = Integer.parseInt(data[0].trim());
                int location = Integer.parseInt(data[1].trim());
                id++;
                cars.put(id, new Car(id, time, location));
                int i = location == 0 ? 1 : location;

                events.add( new Event(time, Event.Type.ARRIVAL, i, id)  );
                remaining++;
            }
        }
    }

     private Queue<WaitingCar> getQueue(int i, boolean arterial) {

        return arterial ? arterialWaiting.get(i) : sideWaiting.get(i);
    }
    private void scheduleCross(int time, int i) {
        Intersection x = intersections.get(i - 1);
       if (!x.crossingScheduled) {
            events.add( new Event(time, Event.Type.CROSS, i, 0) );

            x.crossingScheduled = true;
        }
    }

    private void enqueue(int id, int i, int time) {

        boolean arterial = cars.get(id).isArterial();

        getQueue(i, arterial).add( new WaitingCar(id, time + 1));

        if (intersections.get(i - 1).arterialGreen == arterial)
            scheduleCross(time + 1, i);
    }

    private void arrive(Event e) {
        System.out.println( "t=" + e.time + ": Car " + e.carID + " arrives at " + e.intersection );
        enqueue(e.carID, e.intersection, e.time);
    }


    private void switchLight(Event e) {
    int i = e.intersection;

    Intersection x = intersections.get(i - 1);
    int a = arterialWaiting.get(i).size();
    int s = sideWaiting.get(i).size();
    int greenQueue = x.arterialGreen ? a : s;
    int redQueue = x.arterialGreen ? s : a;
    if (!x.extended && greenQueue > redQueue) {
        int extra = Math.min(
            maxExtension,
            greenQueue / Math.max(1, redQueue)
        );
        if (extra > 0) {
            x.extended = true;
System.out.println("t=" + e.time + ": Intersection " + i + " extending " + (x.arterialGreen ? "Arterial" : "Side") + " by " + extra + " units");

            events.add(
                new Event(e.time + extra,Event.Type.LIGHT, i, 0));

            scheduleCross(e.time, i);

            return;
        }
    }
    int duration = x.switchLight();

    System.out.println( "t= " + e.time + " : Intersection " + i + " green: " + (x.arterialGreen ? "Arterial" : "Side"));

    events.add(new Event(e.time + duration,Event.Type.LIGHT, i, 0)); 
    if (!getQueue(i, x.arterialGreen).isEmpty())
        scheduleCross(e.time, i);
}
    private void cross(Event e) {
        int i = e.intersection;
        int time = e.time;

        Intersection x = intersections.get(i - 1);
        x.crossingScheduled = false;
        Queue<WaitingCar> q = getQueue(i, x.arterialGreen);

        if (!q.isEmpty() && q.peek().readyTime <= time) {
            int id = q.remove().id;
            if (x.arterialGreen && i < intersections.size()) {
                System.out.println(  "t=" + time + ": Car " + id + " moves " + i + " -> " + (i + 1));
                enqueue(id, i + 1, time);
            }
       else {
                leave(id, i, time);
            }
        }
        if (!q.isEmpty())
            scheduleCross(time + 1, i);
    }

    private void leave(int id, int i, int time) {
        Car car = cars.get(id);
        int elapsed = time - car.time;

        System.out.println(
            "t=" + time + ": Car " + id
            + " exits intersection " + i
            + ", elapsed=" + elapsed
        );

        if (car.isArterial()) {

            arterialCount++;
            arterialTotal += elapsed;
        }
        else {

            sideCount++;
            sideTotal += elapsed;
        }

        remaining--;
    }
    public void run() {

        while (remaining > 0 && !events.isEmpty()) {

            Event e = events.remove();

            switch (e.type) {

                case LIGHT:
                    switchLight(e);
                    break;

                case CROSS:
                    cross(e);
                    break;

                case ARRIVAL:
                    arrive(e);
                    break;
            }
        }

        System.out.println("Simulation complete.");

        if (arterialCount > 0)
            System.out.println( "Arterial average: "+ (double) arterialTotal / arterialCount);

        if (sideCount > 0)
            System.out.println( "Side average: "  + (double) sideTotal / sideCount);
    }

 
 public static void main(String[] args) throws IOException {

    if (args.length < 2) {
        System.out.println("Usage: java TrafficSimulation "
                           + "<intersections> <events> [extension]");
        return;
    }

    String intersectionFile = args[0];
    String eventFile = args[1];

    int extension = args.length > 2 ? Integer.parseInt(args[2]) : 0;

    TrafficSimulation sim = new TrafficSimulation(extension);

    sim.readIntersections(intersectionFile);
    sim.readCars(eventFile);

    sim.run();
}
}