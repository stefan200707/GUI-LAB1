// Car.java (с небольшими сеттерами)
public class Car {
    private final int id;
    private final double tankCapacity;
    private final double fuelLevel;
    private double desiredFuel;
    private final double arrivalTime;
    private double startServiceTime = -1.0;
    private double endServiceTime = -1.0;

    public Car(int id, double tankCapacity, double fuelLevel, double desiredFuel, double arrivalTime) {
        this.id = id;
        this.tankCapacity = tankCapacity;
        this.fuelLevel = fuelLevel;
        // инвариант: desiredFuel <= capacity - level
        double maxCan = tankCapacity - fuelLevel;
        this.desiredFuel = Math.min(desiredFuel, Math.max(0.0, maxCan));
        this.arrivalTime = arrivalTime;
    }

    public int getId() { return id; }
    public double getTankCapacity() { return tankCapacity; }
    public double getFuelLevel() { return fuelLevel; }
    public double getDesiredFuel() { return desiredFuel; }
    public double getArrivalTime() { return arrivalTime; }
    public double getStartServiceTime() { return startServiceTime; }
    public double getEndServiceTime() { return endServiceTime; }

    public void setStartServiceTime(double t) { startServiceTime = t; }
    public void setEndServiceTime(double t) { endServiceTime = t; }
    public double waitTime() { return startServiceTime - arrivalTime; }
}
