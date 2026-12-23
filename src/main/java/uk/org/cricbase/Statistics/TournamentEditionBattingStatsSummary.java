package uk.org.cricbase.Statistics;

public class TournamentEditionBattingStatsSummary extends BattingStatsSummary {
	private long tournamentEditionId;
	private String rosterTricode;
	private long rosterId;

	public TournamentEditionBattingStatsSummary() {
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
}

