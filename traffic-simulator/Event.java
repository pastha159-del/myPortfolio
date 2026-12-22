public class Event implements Comparable<Event> {

    enum Type { LIGHT, CROSS, ARRIVAL }

    final int time;
    final Type type;
    final int intersection;
    final int carID;
    public Event(int time, Type type,
                 int intersection, int carID) {

        this.time = time;
        this.type = type;
        this.intersection = intersection;
        this.carID = carID;
    }

    @Override
    public int compareTo(Event other) {

        if (time != other.time)
            return Integer.compare(time, other.time);

        if (type != other.type)
            return type.compareTo(other.type);

        return Integer.compare(intersection,
                               other.intersection);
    }
}