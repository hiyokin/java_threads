package model.person;

import model.Team;
import model.car.Car;

public class Participant {
    private final Team team;
    private final Car car;
    private final Pilot pilot;
    private final Engineer engineer;

    public Participant(Team team, Car car, Pilot pilot, Engineer engineer) {
        this.team = team;
        this.car = car;
        this.pilot = pilot;
        this.engineer = engineer;
    }

    public Team getTeam() {
        return team;
    }

    public Car getCar() {
        return car;
    }

    public Pilot getPilot() {
        return pilot;
    }

    public Engineer getEngineer() {
        return engineer;
    }
}
