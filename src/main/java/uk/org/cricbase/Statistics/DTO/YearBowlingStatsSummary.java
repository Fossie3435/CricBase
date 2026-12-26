package uk.org.cricbase.Statistics.DTO;


import java.util.List;

public class YearBowlingStatsSummary extends BowlingStatsSummary {
	String year;
	List<TournamentEditionBowlingStatsSummary> tournamentStats;

	public YearBowlingStatsSummary() {
		super();
	}

	public List<TournamentEditionBowlingStatsSummary> getTournamentStats() {
		return tournamentStats;
	}

	public void setTournamentStats(List<TournamentEditionBowlingStatsSummary> tournamentStats) {
		this.tournamentStats = tournamentStats;
	}


	public String getYear() {
		return year;
	}


	public void setYear(String year) {
		this.year = year;
	}
}
