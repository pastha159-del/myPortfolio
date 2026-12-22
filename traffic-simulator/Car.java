public class Car {
    final int id;
    final int time;
    final int location;

    public Car(int id, int time, int location) {
        this.id = id;
        this.time = time;
        this.location = location;
    }

    public boolean isArterial() {
        return location == 0;
    }
}