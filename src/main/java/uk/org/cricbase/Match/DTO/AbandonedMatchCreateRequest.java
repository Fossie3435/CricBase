package uk.org.cricbase.Match.DTO;

import java.time.LocalDate;

import uk.org.cricbase.Match.Models.MatchFormat;

public record AbandonedMatchCreateRequest(
	int ballsPerOver,
	String gender,
	MatchFormat matchFormat,
	String season,
	String team_type,
	int overs,
	long groundId,
	String matchType,
	LocalDate date,
	String homeTeam,
	String awayTeam,
	long tournamentId,
	int matchNumber
) {}
