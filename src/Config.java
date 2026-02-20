// Config.java (простая конфигурация, все в минутах где нужно)
public class Config {
    public static final int SIMULATION_DAYS = 7;
    public static final int MINUTES_PER_DAY = 24 * 60;
    public static final double SIMULATION_END_MIN = SIMULATION_DAYS * MINUTES_PER_DAY;

    public static final int INITIAL_PUMPS = 2;
    public static final int MAX_PUMPS = 10;
    public static final double DEFAULT_FLOW_RATE = 20.0; // л/мин

    public static final double QUEUE_THRESHOLD_MIN = 12.0; // минут
    public static final int EXPANSION_DELAY_DAYS = 2; // дни до открытия после превышения
    public static final double EXPANSION_DELAY_MIN = EXPANSION_DELAY_DAYS * MINUTES_PER_DAY;

    public static final double INITIAL_FUEL = 10000.0;
    public static final double MAX_FUEL_CAPACITY = 15000.0;
    public static final double DELIVERY_INTERVAL_HOURS = 24.0;
    public static final double DELIVERY_INTERVAL_MIN = DELIVERY_INTERVAL_HOURS * 60.0;
    public static final double DELIVERY_VOLUME = 10000.0;
    public static final double DELIVERY_DURATION_MIN = 30.0;

    public static final long RANDOM_SEED = 42L;
}
