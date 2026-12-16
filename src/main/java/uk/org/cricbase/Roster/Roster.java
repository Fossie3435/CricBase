package uk.org.cricbase.Roster;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import uk.org.cricbase.Player.Player;
import uk.org.cricbase.Roster.DTO.PlayerRosterContainer;
import uk.org.cricbase.Tournament.TournamentEdition;

//
public class Roster {
	private long id;

	private List<PlayerRosterContainer> players = new ArrayList<>();
	private String name;
	private String tricode;
	private TournamentEdition tournament;
	private Organisation organisation;
	// organisation
	
	public Roster() {}
	
	public Roster(String name, TournamentEdition tournament) {
		this.name = name;
		this.tournament = tournament;
	}

	public void addPlayer(Player player, LocalDate start, LocalDate end) {
		this.players.add(new PlayerRosterContainer(this, player, start, end));		
	}

	public void addPlayer(PlayerRosterContainer player) {
		this.players.add(player);
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public List<PlayerRosterContainer> getPlayers() {
		return players;
	}

	public void setPlayers(List<PlayerRosterContainer> players) {
		this.players = players;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public TournamentEdition getTournament() {
		return tournament;
	}

	public void setTournament(TournamentEdition tournament) {
		this.tournament = tournament;
	}

    public void setDefaultDates(LocalDate start, LocalDate end) {
		for(PlayerRosterContainer p : this.players) {
			if(p.getStart() == null) {
				p.setStart(start);
			}
			if(p.getEnd() == null) {
				p.setEnd(end);
			}
		}
    }

	public String getTricode() {
		return tricode;
	}

	public void setTricode(String tricode) {
		this.tricode = tricode;
	}

	public Organisation getOrganisation() {
		return organisation;
	}

	public void setOrganisation(Organisation organisation) {
		this.organisation = organisation;
	}
}

