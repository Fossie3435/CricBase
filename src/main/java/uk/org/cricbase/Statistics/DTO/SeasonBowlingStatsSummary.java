package uk.org.cricbase.Statistics.DTO;

import java.util.List;

public class SeasonBowlingStatsSummary extends BowlingStatsSummary {
	String season;
	List<TournamentEditionBattingStatsSummary> tournamentStats;

	public SeasonBowlingStatsSummary() {
		super();
	}

	public String getSeason() {
		return season;
	}

	public void setSeason(String season) {
		this.season = season;
	}

	public List<TournamentEditionBattingStatsSummary> getTournamentStats() {
		return tournamentStats;
	}

	public void setTournamentStats(List<TournamentEditionBattingStatsSummary> tournamentStats) {
		this.tournamentStats = tournamentStats;
	}
}
