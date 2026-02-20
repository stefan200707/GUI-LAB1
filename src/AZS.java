// AZS.java (GasStation) - основной менеджер
import java.util.*;

public class AZS {
    private final List<FuelPump> pumps = new ArrayList<>();
    private final Queue<Car> queue = new LinkedList<>();
    private double fuelReserve;
    private final double maxFuelCapacity;
    private double lastDeliveryTime = 0.0;

    // расширение
    private boolean expansionScheduled = false;
    private double scheduledExpansionTime = -1.0;

    // статистика & утилиты
    private final Statistics stats = new Statistics();
    private final PriorityQueue<Event> eventQueue = new PriorityQueue<>();
    private final CarGenerator generator;
    private final Random rnd;

    public AZS(CarGenerator generator, long seed) {
        this.generator = generator;
        this.rnd = new Random(seed);
        this.fuelReserve = Config.INITIAL_FUEL;
        this.maxFuelCapacity = Config.MAX_FUEL_CAPACITY;
        // создать начальные колонки
        for (int i = 1; i <= Config.INITIAL_PUMPS; i++) {
            pumps.add(new FuelPump(i, Config.DEFAULT_FLOW_RATE, 0));
        }
    }

    // Поиск свободной колонки (возвращаем первую свободную)
    private FuelPump findFreePump() {
        for (FuelPump p : pumps) if (!p.isBusy()) return p;
        return null;
    }

    // Запуск обслуживания автомобиля на колонке
    private void startService(FuelPump pump, Car car, double currentTime) {
        car.setStartServiceTime(currentTime);
        double duration = pump.serviceTimeFor(car);
        double endTime = currentTime + duration;
        car.setEndServiceTime(endTime);
        pump.serve(car, currentTime);
        // запланировать завершение обслуживания
        eventQueue.add(new Event(Event.Type.SERVICE_END, endTime, car, pump));
    }

    // Обработать событие прибытия автомобиля
    public void handleArrival(double currentTime) {
        Car car = generator.generateCar(currentTime);
        stats.totalArrived++;
        // сразу спланировать следующий приход
        double dt = generator.nextIntervalMinutes(currentTime);
        double next = currentTime + dt;
        if (next < Config.SIMULATION_END_MIN) {
            eventQueue.add(new Event(Event.Type.CAR_ARRIVAL, next, null, null));
        }

        // проверяем топливо
        if (fuelReserve < car.getDesiredFuel()) {
            stats.refusals++;
            return;
        }

        FuelPump free = findFreePump();
        if (free != null) {
            startService(free, car, currentTime);
        } else {
            queue.add(car);
            if (queue.size() > stats.maxQueueLength) stats.maxQueueLength = queue.size();
        }
    }

    // Обработать завершение обслуживания
    public void handleServiceEnd(double currentTime, Event ev) {
        FuelPump pump = ev.pump;
        Car served = ev.car;
        // списать топливо
        fuelReserve -= served.getDesiredFuel();
        // обновить статистику
        stats.recordServed(served);
        stats.sampleFuel(fuelReserve);
        // освободить колонку
        pump.release(currentTime);

        // если очередь не пуста - забираем следующий
        if (!queue.isEmpty()) {
            Car nextCar = queue.poll();
            // проверяем не превышено ли ожидание -> schedule expansion
            double wait = currentTime - nextCar.getArrivalTime();
            if (!expansionScheduled && wait > Config.QUEUE_THRESHOLD_MIN && pumps.size() < Config.MAX_PUMPS) {
                double openTime = currentTime + Config.EXPANSION_DELAY_MIN;
                eventQueue.add(new Event(Event.Type.PUMP_OPEN, openTime, null, null));
                expansionScheduled = true;
                scheduledExpansionTime = openTime;
            }
            // если у следующего авто нет топлива - это отказ
            if (fuelReserve < nextCar.getDesiredFuel()) {
                stats.refusals++;
            } else {
                startService(pump, nextCar, currentTime);
            }
        }
    }

    // Обработать доставку топлива
    public void handleDelivery(double currentTime) {
        stats.deliveries++;
        // за 30 минут идет разгрузка, но топливо зачислим в момент начала разгрузки для простоты
        fuelReserve = Math.min(maxFuelCapacity, fuelReserve + Config.DELIVERY_VOLUME);
        stats.sampleFuel(fuelReserve);
        lastDeliveryTime = currentTime;
        // запланировать следующую доставку
        double next = currentTime + Config.DELIVERY_INTERVAL_MIN;
        if (next < Config.SIMULATION_END_MIN) {
            eventQueue.add(new Event(Event.Type.FUEL_DELIVERY, next, null, null));
        }
    }

    // Открытие новой колонки (по правилу расширения)
    public void handlePumpOpen(double currentTime) {
        if (pumps.size() >= Config.MAX_PUMPS) return;
        int newId = pumps.size() + 1;
        pumps.add(new FuelPump(newId, Config.DEFAULT_FLOW_RATE, (int)(currentTime / Config.MINUTES_PER_DAY)));
        stats.expansions++;
        expansionScheduled = false;
        scheduledExpansionTime = -1.0;
        // если есть очередь, сразу попробуем обслужить
        while (!queue.isEmpty()) {
            FuelPump free = findFreePump();
            if (free == null) break;
            Car c = queue.poll();
            if (fuelReserve < c.getDesiredFuel()) { stats.refusals++; continue; }
            startService(free, c, currentTime);
        }
    }

    // главный цикл симуляции
    public void runSimulation() {
        // инициализация: первое прибытие и первая доставка
        eventQueue.add(new Event(Event.Type.CAR_ARRIVAL, 0.0, null, null));
        eventQueue.add(new Event(Event.Type.FUEL_DELIVERY, Config.DELIVERY_INTERVAL_MIN, null, null));
        // в процессе симуляции будем делать периодические замеры остатка топлива
        double nextSample = 0.0;

        while (!eventQueue.isEmpty()) {
            Event ev = eventQueue.poll();
            double now = ev.time;
            if (now > Config.SIMULATION_END_MIN) break;

            // взять замеры остатка топлива каждые час (пример)
            if (now >= nextSample) {
                stats.sampleFuel(fuelReserve);
                nextSample = now + 60.0;
            }

            switch (ev.type) {
                case CAR_ARRIVAL:
                    handleArrival(now);
                    break;
                case SERVICE_END:
                    handleServiceEnd(now, ev);
                    break;
                case FUEL_DELIVERY:
                    handleDelivery(now);
                    break;
                case PUMP_OPEN:
                    handlePumpOpen(now);
                    break;
            }
        }
        stats.finalPumps = pumps.size();
    }

    public Statistics getStats() { return stats; }

    // для тестового запуска/печати
    public void printReport() {
        Statistics s = getStats();
        System.out.println("=== Результаты симуляции АЗС (" + Config.SIMULATION_DAYS + " дней) ===");
        System.out.printf("Прибыло автомобилей: %d%n", s.totalArrived);
        System.out.printf("Обслужено: %d%n", s.serviced);
        System.out.printf("Отказов (нет топлива): %d%n", s.refusals);
        double avgWait = s.serviced > 0 ? s.sumWait / s.serviced : 0.0;
        System.out.printf("Ср. ожидание в очереди: %.2f мин%n", avgWait);
        System.out.printf("Макс. ожидание: %.2f мин%n", s.maxWait);
        System.out.printf("Макс. длина очереди: %d%n", s.maxQueueLength);
        System.out.printf("Колонок в начале: %d%n", Config.INITIAL_PUMPS);
        System.out.printf("Колонок в конце: %d (доп. открыто: %d)%n", s.finalPumps, s.expansions);
        System.out.printf("Доставок топлива: %d%n", s.deliveries);
        System.out.printf("Мин. остаток топлива: %.1f л%n", s.minFuelReserve == Double.MAX_VALUE ? 0.0 : s.minFuelReserve);
        // загрузка колонок (простой подсчёт)
        for (FuelPump p : pumps) {
            double util = (p.getTotalBusyTime() / Config.SIMULATION_END_MIN) * 100.0;
            System.out.printf("Колонка #%d загрузка: %.1f%%%n", p.getId(), util);
        }
    }
}
