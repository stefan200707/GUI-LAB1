//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
void main() {
    CarGenerator gen = new CarGenerator(Config.RANDOM_SEED);
    AZS station = new AZS(gen, Config.RANDOM_SEED);
    station.runSimulation();
    station.printReport();
}
