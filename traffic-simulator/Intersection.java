public class Intersection {
    final int arterialTime;
    final int sideTime;

    boolean arterialGreen = true;
    boolean crossingScheduled = false;
    boolean extended = false;

    public Intersection(int arterialTime, int sideTime) {
        this.arterialTime = arterialTime;
        this.sideTime = sideTime;
    }

    public int switchLight() {
        arterialGreen = !arterialGreen;
        extended = false;

        return arterialGreen ? arterialTime : sideTime;
    }
}