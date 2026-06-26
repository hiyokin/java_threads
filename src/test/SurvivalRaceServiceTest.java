package test;

import model.Team;
import model.Track;
import model.weapon.Weapon;
import model.enums.WeaponType;
import org.junit.jupiter.api.Test;
import service.SurvivalRaceService;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class SurvivalRaceServiceTest {
    @Test
    void carMustRespectWeaponLimits() {
        var car = TestFactory.createValidCar();
        assertTrue(car.installWeapon(new Weapon("knife", WeaponType.MELEE, 10, 0.5)));
        assertTrue(car.installWeapon(new Weapon("chain", WeaponType.MELEE, 10, 0.5)));
        assertFalse(car.installWeapon(new Weapon("third", WeaponType.MELEE, 10, 0.5)));
        assertTrue(car.installWeapon(new Weapon("gun", WeaponType.RANGED, 10, 0.5)));
        assertFalse(car.installWeapon(new Weapon("secondGun", WeaponType.RANGED, 10, 0.5)));
        assertTrue(car.installWeapon(new Weapon("orb", WeaponType.MAGIC, 10, 1.0)));
        assertFalse(car.installWeapon(new Weapon("secondOrb", WeaponType.MAGIC, 10, 1.0)));
    }

    @Test
    void survivalRaceShouldReturnResultMessage() {
        Team player = TestFactory.createTeam();
        player.getCars().get(0).installWeapon(new Weapon("ram", WeaponType.MELEE, 10, 1.0));
        Team bot = TestFactory.createTeam();
        SurvivalRaceService service = new SurvivalRaceService(new Random(1));
        Scanner scanner = new Scanner(new ByteArrayInputStream("2\n1\n".getBytes()));

        String result = service.runRace(player, List.of(bot), new Track("Arena", 2.0, 0.5, 0.8), scanner);

        assertNotNull(result);
        assertFalse(result.isBlank());
    }

    @Test
    void magicAttackShouldIgnoreDistance() {
        Team player = new Team("player", 100000);
        player.addCar(TestFactory.createValidCar());
        player.addPilot(new model.person.Pilot("mage", 1000, 50, 80, 50, 70, true));
        player.addEngineer(new model.person.Engineer("eng", 1000, 80, model.enums.Specialty.MECHANIC));
        player.getCars().get(0).installWeapon(new Weapon("orb", WeaponType.MAGIC, 10, 1.0));

        Team bot1 = TestFactory.createTeam();
        bot1.setName("bot1");
        Team bot2 = TestFactory.createTeam();
        bot2.setName("bot2");

        SurvivalRaceService service = new SurvivalRaceService(new Random(1));
        Scanner scanner = new Scanner(new ByteArrayInputStream("2\n2\n2\n1\n".getBytes()));

        String result = service.runRace(player, List.of(bot1, bot2), new Track("Arena", 2.0, 0.5, 0.8), scanner);

        assertNotNull(result);
        assertFalse(result.isBlank());
    }
    @Test
    void magicAttackShouldKillTargetInOneHit() {
        Team player = new Team("player", 100000);
        player.addCar(TestFactory.createValidCar());
        player.addPilot(new model.person.Pilot("mage", 1000, 50, 80, 50, 70, true));
        player.addEngineer(new model.person.Engineer("eng", 1000, 80, model.enums.Specialty.MECHANIC));
        player.getCars().get(0).installWeapon(new Weapon("orb", WeaponType.MAGIC, 10, 1.0));

        Team bot = TestFactory.createTeam();
        bot.setName("bot");

        SurvivalRaceService service = new SurvivalRaceService(new Random(1));
        Scanner scanner = new Scanner(new ByteArrayInputStream("2\n1\n".getBytes()));

        String result = service.runRace(player, List.of(bot), new Track("Arena", 2.0, 0.5, 0.8), scanner);

        assertEquals("Победа: вы остались единственным на треке.", result);
    }
}
