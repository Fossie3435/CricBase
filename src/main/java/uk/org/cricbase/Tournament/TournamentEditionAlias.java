package uk.org.cricbase.Tournament;

import java.util.List;

public record TournamentEditionAlias(
	String alias,
	String folderName,
	long tournamentId,
	Integer matchNumberStart,
	Integer matchNumberEnd,
	List<String> requiredTeams
) {
}
