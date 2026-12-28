package uk.org.cricbase.Tournament;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import uk.org.cricbase.Match.Models.MatchFormat;
import uk.org.cricbase.Match.Models.TeamType;
import uk.org.cricbase.Roster.Roster;
import uk.org.cricbase.Roster.DTO.RosterCreateRequest;

/**
 *
 */
public record TournamentEditionCreateRequest(
    Long tournamentId,
    Integer editionNumber,
    LocalDate start,
    LocalDate end,
    String name,
	String season,
	MatchFormat format,
	TournamentType type,
	TeamType teamType,
	List<RosterCreateRequest> rosters
) {
	public List<Roster> getRosters() {
		ArrayList<Roster> rosters = new ArrayList<>();
		for(RosterCreateRequest rcr : rosters()) {
			rosters.add(rcr.createRoster());
		}
		return rosters;
	}
}

