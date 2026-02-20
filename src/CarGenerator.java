// CarGenerator.java - неоднородный пуассон
import java.util.Random;

public class CarGenerator {
    private final Random rnd;
    private int nextId = 1;

    public CarGenerator(long seed) { this.rnd = new Random(seed); }

    // возвращает lambda (авт/мин) в зависимости от времени (мин от начала)
    public double lambdaAt(double timeMin) {
        int minuteOfDay = ((int) timeMin) % Config.MINUTES_PER_DAY;
        int hour = minuteOfDay / 60;
        if (hour >= 0 && hour <= 5) return 0.03;
        if (hour >= 6 && hour <= 9) return 0.25;
        if (hour >= 10 && hour <= 15) return 0.12;
        if (hour >= 16 && hour <= 19) return 0.30;
        return 0.08; // 20-23
    }

    // экспоненциальное распределение интервала (в мин)
    public double nextIntervalMinutes(double currentTime) {
        double lambda = lambdaAt(currentTime);
        if (lambda <= 0) return Double.POSITIVE_INFINITY;
        double u = rnd.nextDouble();
        if (u <= 0) u = Double.MIN_VALUE;
        return -Math.log(u) / lambda;
    }

    // создать автомобиль с простыми случайными параметрами
    public Car generateCar(double arrivalTime) {
        int[] possibleCap = {40,50,60,70,80};
        double tank = possibleCap[rnd.nextInt(possibleCap.length)];
        double fuelLevel = (0.1 + 0.8 * rnd.nextDouble()) * tank; // от 10% до 90%
        double maxFill = Math.max(0.0, tank - fuelLevel);
        double desired = 5.0 + rnd.nextDouble() * Math.max(0.0, maxFill - 5.0);
        Car c = new Car(nextId++, tank, fuelLevel, desired, arrivalTime);
        return c;
    }
}
