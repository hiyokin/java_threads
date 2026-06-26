package service;

import game.RaceSimulator;
import model.Team;
import model.car.Car;
import model.person.Engineer;
import model.person.Pilot;

import java.util.ArrayList;
import java.util.List;

public class RacePreparationService {

    public List<RaceSimulator.Participant> buildParticipants(Team playerTeam, Car playerCar, Pilot playerPilot, Engineer playerEngineer, List<Team> botTeams) {
        List<RaceSimulator.Participant> participants = new ArrayList<>();
        participants.add(new RaceSimulator.Participant(playerTeam, playerCar, playerPilot, playerEngineer));

        for (Team bot : botTeams) {
            if (bot.getCars().isEmpty() || bot.getPilots().isEmpty()) {
                continue;
            }
            participants.add(new RaceSimulator.Participant(
                    bot,
                    bot.getCars().get(0),
                    bot.getPilots().get(0),
                    bot.getAnyEngineer()
            ));
        }
        return participants;
    }
}
