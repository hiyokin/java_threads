package game;

import model.Team;
import model.Track;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GameState implements Serializable {
    private final String playerName;
    private final Team playerTeam;
    private final List<Team> botTeams;
    private final Track selectedTrack;
    private final List<Track> customTracks;

    public GameState(String playerName, Team playerTeam, List<Team> botTeams, Track selectedTrack, List<Track> customTracks) {
        this.playerName = playerName;
        this.playerTeam = playerTeam;
        this.botTeams = new ArrayList<>(botTeams);
        this.selectedTrack = selectedTrack;
        this.customTracks = new ArrayList<>(customTracks);
    }

    public String getPlayerName() { return playerName; }
    public Team getPlayerTeam() { return playerTeam; }
    public List<Team> getBotTeams() { return new ArrayList<>(botTeams); }
    public Track getSelectedTrack() { return selectedTrack; }
    public List<Track> getCustomTracks() { return new ArrayList<>(customTracks); }
}
