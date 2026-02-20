// Statistics.java (собираем основные метрики)
public class Statistics {
    public int totalArrived = 0;
    public int serviced = 0;
    public int refusals = 0;
    public double sumWait = 0.0;
    public double maxWait = 0.0;
    public double sumService = 0.0;
    public int maxQueueLength = 0;
    public int finalPumps = 0;
    public int expansions = 0;
    public int deliveries = 0;
    public double minFuelReserve = Double.MAX_VALUE;
    public double sumFuelSamples = 0.0;
    public int fuelSamples = 0;

    public void sampleFuel(double val) {
        fuelSamples++;
        sumFuelSamples += val;
        if (val < minFuelReserve) minFuelReserve = val;
    }

    public void recordServed(Car c) {
        serviced++;
        double wait = c.waitTime();
        sumWait += wait;
        if (wait > maxWait) maxWait = wait;
        double service = c.getEndServiceTime() - c.getStartServiceTime();
        sumService += service;
    }
}
