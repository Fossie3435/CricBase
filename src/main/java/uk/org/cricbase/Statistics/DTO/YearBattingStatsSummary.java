package uk.org.cricbase.Statistics.DTO;

import java.util.List;

public class YearBattingStatsSummary extends BattingStatsSummary {
	String year;
	List<TournamentEditionBattingStatsSummary> tournamentStats;

	public YearBattingStatsSummary() {
		super();
	}
	public List<TournamentEditionBattingStatsSummary> getTournamentStats() {
		return tournamentStats;
	}

	public void setTournamentStats(List<TournamentEditionBattingStatsSummary> tournamentStats) {
		this.tournamentStats = tournamentStats;
	}


	public String getYear() {
		return year;
	}


	public void setYear(String year) {
		this.year = year;
	}
}
