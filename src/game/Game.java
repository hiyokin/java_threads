package game;

import io.SaveGameService;
import io.TrackStorageService;
import market.ComponentMarket;
import market.EngineerSchool;
import market.PilotSchool;
import model.Team;
import model.Track;
import model.car.*;
import model.enums.*;
import model.person.Engineer;
import model.person.Pilot;
import model.weapon.Weapon;
import model.enums.WeaponType;
import service.AssemblyCarService;
import service.RacePreparationService;
import service.RaceRewardService;
import service.SurvivalRaceService;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import game.concurrent.ConcurrentRaceService;
import game.concurrent.RaceStrategy;

public class Game {
    private Team playerTeam;
    private String playerName;
    private Track selectedTrack;
    private final List<Track> customTracks = new ArrayList<>();
    private final ComponentMarket market = new ComponentMarket();
    private final PilotSchool pilotSchool = new PilotSchool();
    private final EngineerSchool engineerSchool = new EngineerSchool();
    private final RaceSimulator raceSimulator = new RaceSimulator();
    private final ConcurrentRaceService concurrentRaceService = new ConcurrentRaceService();
    private final SurvivalRaceService survivalRaceService = new SurvivalRaceService();
    private final AssemblyCarService assemblyCarService = new AssemblyCarService();
    private final RacePreparationService racePreparationService = new RacePreparationService();
    private final RaceRewardService raceRewardService = new RaceRewardService();
    private final SaveGameService saveGameService = new SaveGameService();
    private final TrackStorageService trackStorageService = new TrackStorageService();
    private final Scanner scanner = new Scanner(System.in);
    private final Random random = new Random();
    private final List<Team> botTeams = new ArrayList<>();
    private boolean running = true;

    public void start() {
        System.out.println("Симулятор гоночной команды");
        loadTracks();
        playerName = readString("Введите имя игрока", "Игрок");
        if (tryLoadExistingGame()) {
            System.out.println("Сохранение загружено.");
        } else {
            manageTracksAtStart();
            chooseGameTrack();
            createPlayerTeam();
            createBotTeams();
        }
        while (running) {
            showMainMenu();
            handleMenuChoice(readInt("Выберите пункт меню", 1, 13));
        }
        System.out.println("Игра завершена.");
        scanner.close();
    }

    private void loadTracks() {
        try {
            customTracks.clear();
            customTracks.addAll(trackStorageService.loadTracks());
        } catch (IOException e) {
            System.out.println("Не удалось загрузить пользовательские трассы: " + e.getMessage());
        }
    }

    private boolean tryLoadExistingGame() {
        try {
            List<String> saves = saveGameService.listSaves(playerName);
            if (saves.isEmpty()) return false;
            System.out.println("Найдены ваши сохранения: " + saves);
            if (readInt("Загрузить сохранение? (1-да, 2-нет)", 1, 2) == 2) return false;
            String saveName = chooseFromList("Выберите сохранение", saves);
            restoreState(saveGameService.load(playerName, saveName));
            return true;
        } catch (Exception e) {
            System.out.println("Не удалось загрузить сохранение: " + e.getMessage());
            return false;
        }
    }

    private void restoreState(GameState state) {
        playerName = state.getPlayerName();
        playerTeam = state.getPlayerTeam();
        botTeams.clear();
        botTeams.addAll(state.getBotTeams());
        selectedTrack = state.getSelectedTrack();
        customTracks.clear();
        customTracks.addAll(state.getCustomTracks());
    }

    private void manageTracksAtStart() {
        while (true) {
            System.out.println("\nРедактор трасс");
            System.out.println("1. Создать трассу");
            System.out.println("2. Изменить трассу");
            System.out.println("3. Удалить трассу");
            System.out.println("4. Продолжить в игру");
            switch (readInt("Ваш выбор", 1, 4)) {
                case 1 -> createTrack();
                case 2 -> editTrack();
                case 3 -> deleteTrack();
                case 4 -> { return; }
            }
        }
    }

    private void createTrack() {
        String name = readString("Название трассы", "Новая трасса");
        double length = readDouble("Длина трассы", 0.5, 15.0);
        double turns = readDouble("Плотность поворотов", 0.05, 1.0);
        double straights = readDouble("Длина прямых", 0.1, length);
        customTracks.add(new Track(name, length, turns, straights));
        persistTracks();
    }

    private void editTrack() {
        if (customTracks.isEmpty()) {
            System.out.println("Пользовательских трасс пока нет.");
            return;
        }
        int idx = chooseIndex("Выберите трассу для изменения", customTracks);
        Track old = customTracks.get(idx);
        String name = readString("Название трассы", old.getName());
        double length = readDouble("Длина трассы", 0.5, 15.0);
        double turns = readDouble("Плотность поворотов", 0.05, 1.0);
        double straights = readDouble("Длина прямых", 0.1, length);
        customTracks.set(idx, new Track(name, length, turns, straights));
        persistTracks();
    }

    private void deleteTrack() {
        if (customTracks.isEmpty()) {
            System.out.println("Удалять нечего.");
            return;
        }
        int idx = chooseIndex("Выберите трассу для удаления", customTracks);
        System.out.println("Удалена трасса: " + customTracks.remove(idx).getName());
        persistTracks();
    }

    private void persistTracks() {
        try {
            trackStorageService.saveTracks(customTracks);
        } catch (IOException e) {
            System.out.println("Не удалось сохранить трассы: " + e.getMessage());
        }
    }

    private void chooseGameTrack() {
        List<Track> tracks = new ArrayList<>(TrackList.asList());
        tracks.addAll(customTracks);
        selectedTrack = chooseFromList("Выберите карту (изменить во время игры нельзя)", tracks);
        System.out.println("Выбрана трасса: " + selectedTrack.getName());
    }

    private void createPlayerTeam() {
        String name = readString("Введите название команды", "Моя команда");
        playerTeam = new Team(name, 150_000);
        int quickStart = readInt("Выдать тестовый набор? (1 - да, 2 - нет)", 1, 2);
        if (quickStart == 1) {
            giveStarterPack();
        }
    }

    private void giveStarterPack() {
        playerTeam.earn(500_000);
        Pilot pilot = new Pilot("x", 5_000, 60, 80, 60, 75, true);
        Engineer engineer = new Engineer("x", 4_500, 65, Specialty.MECHANIC);
        playerTeam.addPilot(pilot);
        playerTeam.addEngineer(engineer);

        Car car = new Car("x");
        car.setEngine(new Engine("middle", 0, 680, 160, EngineType.MIDDLE));
        car.setChassis(new Chassis("x", 0, 170, EnumSet.allOf(TransmissionType.class), 0.80, 0.78));
        car.setTransmission(new Transmission("x", 0, TransmissionType.AUTOMATIC, EnumSet.allOf(EngineType.class), 0.95));
        car.setTires(new Tires("medium", 0, TireType.MEDIUM, 1.02, 2.0, true));
        car.setFuelTank(new FuelTank("x", 0, 32.0));
        car.refuel(FuelType.AI_95, 28.0);
        engineer.assembleCar(car);
        playerTeam.addCar(car);
        System.out.println("Тестовый набор выдан.");
    }

    private void createBotTeams() {
        botTeams.clear();
        for (int i = 1; i <= 3; i++) {
            Team bot = new Team("Бот-команда " + i, 200_000);
            Pilot pilot = new Pilot("Пилот бота " + i, 4_000 + i * 1_000L, 40 + random.nextInt(30), 65 + random.nextInt(20), 45 + random.nextInt(30), 55 + random.nextInt(25), random.nextDouble() < 0.35);
            Engineer engineer = new Engineer("Инженер бота " + i, 3_500 + i * 1_000L, 40 + random.nextInt(30), Specialty.values()[random.nextInt(Specialty.values().length)]);
            Car car = new Car("Болид бота " + i);
            car.setEngine(new Engine("Двигатель бота", 0, 620 + random.nextInt(60), 150 + random.nextInt(15), EngineType.MIDDLE));
            car.setChassis(new Chassis("Шасси бота", 0, 180, EnumSet.allOf(TransmissionType.class), 0.68 + random.nextDouble() * 0.10, 0.66 + random.nextDouble() * 0.10));
            car.setTransmission(new Transmission("Трансмиссия бота", 0, TransmissionType.CVT, EnumSet.allOf(EngineType.class), 0.90 + random.nextDouble() * 0.05));
            car.setTires(new Tires("Шины бота", 0, TireType.MEDIUM, 1.01, 2.1, true));
            car.setFuelTank(new FuelTank("Бензобак бота", 0, 30.0));
            car.refuel(FuelType.AI_95, 30.0);
            engineer.assembleCar(car);
            if (pilot.isMage() && random.nextBoolean()) {
                car.installWeapon(new Weapon("Посох перегрузки", WeaponType.MAGIC, 12, 1.0));
            } else {
                car.installWeapon(new Weapon("Таран", WeaponType.MELEE, 20, 0.45));
            }
            bot.addPilot(pilot);
            bot.addEngineer(engineer);
            bot.addCar(car);
            botTeams.add(bot);
        }
    }

    private void showMainMenu() {
        System.out.println("\nГлавное меню");
        System.out.println("1. Купить комплектующие");
        System.out.println("2. Нанять пилота");
        System.out.println("3. Нанять инженера");
        System.out.println("4. Собрать болид");
        System.out.println("5. Начать обычную гонку");
        System.out.println("6. Показать гараж");
        System.out.println("7. Показать персонал");
        System.out.println("8. Сохранить игру");
        System.out.println("9. Загрузить игру");
        System.out.println("10. Установить оружие");
        System.out.println("11. Игра на выживание");
        System.out.println("12. Показать трассу");
        System.out.println("13. Выход");
        System.out.println("Игрок: " + playerName + " | Команда: " + playerTeam.getName() + " | Бюджет: " + playerTeam.getBudget());
    }

    private void handleMenuChoice(int choice) {
        switch (choice) {
            case 1 -> buyComponents();
            case 2 -> hirePilot();
            case 3 -> hireEngineer();
            case 4 -> assembleCar();
            case 5 -> startRace();
            case 6 -> showGarage();
            case 7 -> showPersonnel();
            case 8 -> manualSave();
            case 9 -> loadSave();
            case 10 -> installWeapon();
            case 11 -> startSurvivalRace();
            case 12 -> System.out.println("Текущая трасса: " + selectedTrack.toMenuString());
            case 13 -> running = false;
            default -> System.out.println("Неверный пункт меню.");
        }
    }

    private void buyComponents() {
        System.out.println("\nЧто хотите купить?");
        System.out.println("1. Двигатель");
        System.out.println("2. Шасси");
        System.out.println("3. Трансмиссию");
        System.out.println("4. Шины");
        System.out.println("5. Бензобак");
        System.out.println("6. Назад");

        switch (readInt("Ваш выбор", 1, 6)) {
            case 1 -> { market.showEngines(); printBuyResult(market.buyEngine(playerTeam, readInt("Введите номер двигателя", 1, 100))); }
            case 2 -> { market.showChassis(); printBuyResult(market.buyChassis(playerTeam, readInt("Введите номер шасси", 1, 100))); }
            case 3 -> { market.showTransmissions(); printBuyResult(market.buyTransmission(playerTeam, readInt("Введите номер трансмиссии", 1, 100))); }
            case 4 -> { market.showTires(); printBuyResult(market.buyTires(playerTeam, readInt("Введите номер шин", 1, 100))); }
            case 5 -> { market.showFuelTanks(); printBuyResult(market.buyFuelTank(playerTeam, readInt("Введите номер бензобака", 1, 100))); }
            default -> { }
        }
    }

    private void printBuyResult(Component component) {
        System.out.println(component == null ? "Покупка не удалась." : "Успешно куплено: " + component.getName());
    }

    private void hirePilot() {
        pilotSchool.showPilots();
        Pilot pilot = pilotSchool.hirePilot(playerTeam, readInt("Введите номер пилота", 1, 100));
        System.out.println(pilot == null ? "Не удалось нанять пилота." : "Нанят пилот: " + pilot.getName());
    }

    private void hireEngineer() {
        engineerSchool.showEngineers();
        Engineer engineer = engineerSchool.hireEngineer(playerTeam, readInt("Введите номер инженера", 1, 100));
        System.out.println(engineer == null ? "Не удалось нанять инженера." : "Нанят инженер: " + engineer.getName());
    }

    private void assembleCar() {
        List<Engine> engines = getComponentsByType(Engine.class);
        List<Chassis> chassisList = getComponentsByType(Chassis.class);
        List<Transmission> transmissions = getComponentsByType(Transmission.class);
        List<Tires> tiresList = getComponentsByType(Tires.class);
        List<FuelTank> fuelTanks = getComponentsByType(FuelTank.class);

        if (engines.isEmpty() || chassisList.isEmpty() || transmissions.isEmpty() || tiresList.isEmpty() || fuelTanks.isEmpty()) {
            System.out.println("Для сборки болида не хватает компонентов.");
            return;
        }
        if (playerTeam.getEngineers().isEmpty()) {
            System.out.println("Для сборки нужен инженер.");
            return;
        }

        String carName = readString("Введите название болида", "Новый болид");
        Engine engine = chooseFromList("Выберите двигатель", engines);
        Chassis chassis = chooseFromList("Выберите шасси", chassisList);
        Transmission transmission = chooseFromList("Выберите трансмиссию", transmissions);
        Tires tires = chooseFromList("Выберите шины", tiresList);
        FuelTank fuelTank = chooseFromList("Выберите бензобак", fuelTanks);
        Engineer engineer = chooseEngineer();

        AssemblyCarService.AssemblyResult result = assemblyCarService.assembleCar(playerTeam, carName, engine, chassis, transmission, tires, fuelTank, engineer);
        if (!result.isSuccess()) {
            System.out.println("Сборка невозможна:");
            result.getErrors().forEach(error -> System.out.println("- " + error));
            return;
        }
        System.out.println("Болид успешно собран: " + result.getCar().getName());
        autoSave("autosave_after_assemble");
        offerSave("car_build_save");
    }

    private void startRace() {
        if (playerTeam.getCars().isEmpty()) {
            System.out.println("У вас нет болидов.");
            return;
        }
        if (playerTeam.getPilots().isEmpty()) {
            System.out.println("У вас нет пилотов.");
            return;
        }

        Car car = chooseReadyCar();
        if (car == null) {
            System.out.println("Нет готового болида для гонки.");
            return;
        }
        Pilot pilot = choosePilot();
        Engineer engineer = chooseOptionalEngineer();
        prepareFuel(car, selectedTrack);

        List<RaceSimulator.Participant> participants = racePreparationService.buildParticipants(playerTeam, car, pilot, engineer, botTeams);
        RaceStrategy playerStrategy = chooseStrategy();
        int playerPitStops = readInt("Сколько пит-стопов запланировать", 0, 3);
        List<ConcurrentRaceService.RaceEntry> raceEntries = new ArrayList<>();
        raceEntries.add(new ConcurrentRaceService.RaceEntry(playerTeam, car, pilot, engineer, playerStrategy, playerPitStops));

        for (RaceSimulator.Participant participant : participants) {
            if (participant.getTeam() == playerTeam) {
                continue;
            }
            RaceStrategy botStrategy = RaceStrategy.randomStrategy(random);
            int botPitStops = random.nextInt(3);
            raceEntries.add(new ConcurrentRaceService.RaceEntry(
                    participant.getTeam(),
                    participant.getCar(),
                    participant.getPilot(),
                    participant.getEngineer(),
                    botStrategy,
                    botPitStops
            ));
        }

        System.out.println("\nГонка начинается на трассе: " + selectedTrack.getName());
        System.out.println("Включен многопоточный режим: отдельные потоки гонки, болидов, погоды и инцидентов.");

        List<RaceResult> results = concurrentRaceService.runRace(raceEntries, selectedTrack);
        showRaceResults(results);

        long salaries = playerTeam.paySalaries();
        System.out.println("Выплачены зарплаты: " + salaries);
        autoSave("autosave_after_race");
        offerSave("race_save");
    }

    private void startSurvivalRace() {
        if (playerTeam.getCars().isEmpty() || playerTeam.getPilots().isEmpty()) {
            System.out.println("Для режима выживания нужен готовый болид и пилот.");
            return;
        }
        Car car = chooseReadyCar();
        if (car == null) {
            System.out.println("Нет готового болида.");
            return;
        }
        if (car.getWeapons().isEmpty()) {
            System.out.println("Для режима выживания необходимо установить оружие.");
            return;
        }
        boolean hasMagicWeapon = car.getWeapons().stream().anyMatch(w -> w.getType() == WeaponType.MAGIC);
        boolean hasMagePilot = playerTeam.getPilots().stream().anyMatch(Pilot::isMage);
        if (hasMagicWeapon && hasMagePilot) {
            System.out.println("У вас доступна магическая атака \"Отказ двигателя\" без ограничения по расстоянию.");
        }
        String result = survivalRaceService.runRace(playerTeam, botTeams, selectedTrack, scanner);
        System.out.println(result);
        offerSave("survival_manual_save");
    }

    private void installWeapon() {
        Car car = chooseReadyCar();
        if (car == null) {
            System.out.println("Нет готового болида для установки оружия.");
            return;
        }
        System.out.println("1. Ближний бой");
        System.out.println("2. Дальний бой");
        System.out.println("3. Магическое");
        int type = readInt("Тип оружия", 1, 3);
        Weapon weapon = switch (type) {
            case 1 -> new Weapon(readString("Название оружия", "Таран"), WeaponType.MELEE, readDouble("Вес", 1, 80), 0.45);
            case 2 -> new Weapon(readString("Название оружия", "Пушка"), WeaponType.RANGED, readDouble("Вес", 1, 80), 0.35);
            default -> new Weapon(readString("Название оружия", "Посох перегрузки"), WeaponType.MAGIC, readDouble("Вес", 1, 80), 1.0);
        };
        System.out.println(car.installWeapon(weapon) ? "Оружие установлено." : "Оружие несовместимо или превышен лимит установки.");
    }

    private void prepareFuel(Car car, Track track) {
        double estimated = car.estimateFuelNeeded(track.getLengthKm() * 10);
        System.out.println("\nПодготовка к гонке");
        System.out.println("Текущий бак: " + car.getFuelTank().toStatusString());
        System.out.printf("Рекомендуемый объем топлива: %.1f л%n", estimated);
        int choice = readInt("Заправить машину? (1 - да, 2 - нет)", 1, 2);
        if (choice == 2) {
            System.out.println("Вы отказались от заправки.");
            return;
        }
        FuelType fuelType = chooseFuelType();
        double liters = readDouble("Сколько литров залить", 0.0, car.getFuelTank().getCapacityLiters());
        double added = car.refuel(fuelType, liters);
        System.out.printf("Заправлено %.1f л топлива %s%n", added, fuelType.getDisplayName());
    }

    private FuelType chooseFuelType() {
        System.out.println("\nВыберите тип топлива:");
        FuelType[] values = FuelType.values();
        for (int i = 0; i < values.length; i++) {
            System.out.println((i + 1) + ". " + values[i].getDisplayName());
        }
        return values[readInt("Номер топлива", 1, values.length) - 1];
    }


    private RaceStrategy chooseStrategy() {
        System.out.println("\nВыберите тактику на гонку:");
        System.out.println("1. Сбалансированная — стабильно в любую погоду");
        System.out.println("2. Агрессивная — быстрее в хорошую погоду, рискованнее в плохую");
        System.out.println("3. Осторожная — медленнее в сухих условиях, но безопаснее в дождь и шторм");
        return switch (readInt("Тактика", 1, 3)) {
            case 1 -> RaceStrategy.balanced();
            case 2 -> RaceStrategy.aggressive();
            default -> RaceStrategy.careful();
        };
    }

    private void showRaceResults(List<RaceResult> results) {
        System.out.println("\nРезультаты гонки:");
        int place = 1;
        for (RaceResult result : results) {
            if (result.getStatus() == Status.FINISHED) {
                System.out.println(place + ". " + result);
                if (result.getTeamName().equals(playerTeam.getName())) {
                    applyPrize(place);
                }
                place++;
            } else {
                System.out.println("- " + result);
            }
        }
    }

    private void applyPrize(int place) {
        long prize = raceRewardService.getPrizeForPlace(place);
        if (prize > 0) {
            playerTeam.recordRace(place, prize);
            System.out.println("Вы получили призовые: " + prize);
        } else {
            playerTeam.recordRace(place, 0);
        }
    }

    private void showGarage() {
        System.out.println("\nГараж:");
        if (playerTeam.getCars().isEmpty()) {
            System.out.println("Болидов нет.");
            return;
        }
        for (int i = 0; i < playerTeam.getCars().size(); i++) {
            Car car = playerTeam.getCars().get(i);
            System.out.println((i + 1) + ". " + car.toStatusString());
        }
    }

    private void showPersonnel() {
        System.out.println("\nПилоты:");
        if (playerTeam.getPilots().isEmpty()) System.out.println("Пилотов нет."); else showList(playerTeam.getPilots());
        System.out.println("\nИнженеры:");
        if (playerTeam.getEngineers().isEmpty()) System.out.println("Инженеров нет."); else showList(playerTeam.getEngineers());
    }

    private void manualSave() {
        String saveName = readString("Введите название сохранения", "manual_save");
        try {
            saveGameService.save(playerName, saveName, snapshotState());
            System.out.println("Игра сохранена.");
        } catch (IOException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    private void loadSave() {
        try {
            List<String> saves = saveGameService.listSaves(playerName);
            if (saves.isEmpty()) {
                System.out.println("У вас нет сохранений.");
                return;
            }
            String saveName = chooseFromList("Выберите сохранение", saves);
            restoreState(saveGameService.load(playerName, saveName));
            System.out.println("Сохранение загружено.");
        } catch (Exception e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
        }
    }

    private void offerSave(String defaultName) {
        if (readInt("Сохранить игру сейчас? (1-да, 2-нет)", 1, 2) == 1) {
            try {
                saveGameService.save(playerName, readString("Имя сохранения", defaultName), snapshotState());
                System.out.println("Сохранение выполнено.");
            } catch (IOException e) {
                System.out.println("Ошибка сохранения: " + e.getMessage());
            }
        }
    }

    private void autoSave(String saveName) {
        try {
            saveGameService.save(playerName, saveName, snapshotState());
            System.out.println("Автосохранение выполнено: " + saveName);
        } catch (IOException e) {
            System.out.println("Автосохранение не удалось: " + e.getMessage());
        }
    }

    private GameState snapshotState() {
        return new GameState(playerName, playerTeam, botTeams, selectedTrack, customTracks);
    }

    private Engineer chooseEngineer() {
        return chooseFromList("Выберите инженера", playerTeam.getEngineers());
    }

    private Engineer chooseOptionalEngineer() {
        if (playerTeam.getEngineers().isEmpty()) return null;
        System.out.println("\nВыберите инженера:");
        System.out.println("0. Без инженера");
        showList(playerTeam.getEngineers());
        int index = readInt("Номер инженера", 0, playerTeam.getEngineers().size());
        return index == 0 ? null : playerTeam.getEngineers().get(index - 1);
    }

    private Pilot choosePilot() {
        return chooseFromList("Выберите пилота", playerTeam.getPilots());
    }

    private Car chooseReadyCar() {
        List<Car> readyCars = playerTeam.getCars().stream().filter(Car::isRaceReady).collect(Collectors.toList());
        return readyCars.isEmpty() ? null : chooseFromList("Выберите болид", readyCars);
    }

    private <T extends Component> List<T> getComponentsByType(Class<T> type) {
        return playerTeam.getComponents().stream().filter(type::isInstance).map(type::cast).collect(Collectors.toList());
    }

    private <T> T chooseFromList(String title, List<T> list) {
        System.out.println("\n" + title + ":");
        showList(list);
        return list.get(readInt("Номер", 1, list.size()) - 1);
    }

    private <T> int chooseIndex(String title, List<T> list) {
        System.out.println("\n" + title + ":");
        showList(list);
        return readInt("Номер", 1, list.size()) - 1;
    }

    private void showList(List<?> list) {
        for (int i = 0; i < list.size(); i++) {
            System.out.println((i + 1) + ". " + list.get(i));
        }
    }

    private int readInt(String message, int min, int max) {
        while (true) {
            System.out.print(message + " [" + min + "-" + max + "]: ");
            try {
                int value = Integer.parseInt(scanner.nextLine());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Введите корректное число.");
        }
    }

    private double readDouble(String message, double min, double max) {
        while (true) {
            System.out.print(message + " [" + min + "-" + max + "]: ");
            try {
                double value = Double.parseDouble(scanner.nextLine());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Введите корректное число.");
        }
    }

    private String readString(String message, String defaultValue) {
        System.out.print(message + " (Enter = " + defaultValue + "): ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }
}
