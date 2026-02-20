// Event.java
public class Event implements Comparable<Event> {
    public enum Type { CAR_ARRIVAL, SERVICE_END, FUEL_DELIVERY, PUMP_OPEN }
    public final Type type;
    public final double time; // минуты от начала симуляции
    public final Car car;     // может быть null
    public final FuelPump pump;// может быть null

    public Event(Type type, double time, Car car, FuelPump pump) {
        this.type = type; this.time = time; this.car = car; this.pump = pump;
    }

    @Override
    public int compareTo(Event o) {
        return Double.compare(this.time, o.time);
    }
}
