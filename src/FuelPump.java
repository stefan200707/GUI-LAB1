// FuelPump.java  (модернизированная версия)
public class FuelPump {
    private final int id;
    private final double flowRate; // л/мин
    private boolean busy = false;
    private Car currentCar = null;
    private int openedAtDay = 0;
    // статистика
    private double totalBusyTime = 0.0;
    private double lastStartBusy = 0.0;

    public FuelPump(int id, double flowRate, int openedAtDay) {
        this.id = id; this.flowRate = flowRate; this.openedAtDay = openedAtDay;
    }

    public int getId() { return id; }
    public double getFlowRate() { return flowRate; }
    public boolean isBusy() { return busy; }
    public Car getCurrentCar() { return currentCar; }
    public int getOpenedAtDay() { return openedAtDay; }

    public double serviceTimeFor(Car car) {
        // минут
        return car.getDesiredFuel() / flowRate;
    }

    public void serve(Car car, double startTime) {
        this.currentCar = car;
        this.busy = true;
        this.lastStartBusy = startTime;
    }

    public void release(double currentTime) {
        if (busy) {
            totalBusyTime += (currentTime - lastStartBusy);
        }
        this.currentCar = null;
        this.busy = false;
    }

    public double getTotalBusyTime() { return totalBusyTime; }
}