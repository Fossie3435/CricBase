package uk.org.cricbase.Team;

import java.util.HashMap;

import uk.org.cricbase.Match.Models.Match;
import uk.org.cricbase.Player.Player;
import uk.org.cricbase.Roster.Roster;

/**
 *
 */
public class Team {
    private long id;
    
    private String name;
	private String tricode;
	private Roster roster;
    private HashMap<String, Player> players;
    
    private Match match;
    
    public Team() {
        
    }
    
    public Team(String name, Match match) {
        this.name = name;
        this.match = match;
    }
    public Player getPlayer(String player) {
        return players.getOrDefault(player, null);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public HashMap<String, Player> getPlayers() {
        return players;
    }

    public void setPlayers(HashMap<String, Player> players) {
        this.players = players;
    }

    public Match getMatch() {
        return match;
    }

    public void setMatch(Match match) {
        this.match = match;
    }

	public boolean isPlayerSub(String player) {
		return !this.players.containsKey(player);
	}

	public boolean isPlayerWicketkeeper(String player) {
		return false;
	}

	public String getTricode() {
		return tricode;
	}

	public void setTricode(String tricode) {
		this.tricode = tricode;
	}

	public Roster getRoster() {
		return roster;
	}

	public void setRoster(Roster roster) {
		this.roster = roster;
	}
}
	
