package uk.org.cricbase.Statistics.DTO;

public class TournamentEditionBowlingStatsSummary extends BowlingStatsSummary {
	private long tournamentEditionId;
	private String tournamentEditionName;
	private String rosterTricode;
	private long rosterId;

	public TournamentEditionBowlingStatsSummary() {
		super();
	}

	public long getTournamentEditionId() {
		return tournamentEditionId;
	}

	public void setTournamentEditionId(long tournamentEditionId) {
		this.tournamentEditionId = tournamentEditionId;
	}

	public String getRosterTricode() {
		return rosterTricode;
	}

	public void setRosterTricode(String rosterTricode) {
		this.rosterTricode = rosterTricode;
	}

	public long getRosterId() {
		return rosterId;
	}

	public void setRosterId(long rosterId) {
		this.rosterId = rosterId;
	}

	public String getTournamentEditionName() {
		return tournamentEditionName;
	}

	public void setTournamentEditionName(String tournamentEditionName) {
		this.tournamentEditionName = tournamentEditionName;
	}
}

