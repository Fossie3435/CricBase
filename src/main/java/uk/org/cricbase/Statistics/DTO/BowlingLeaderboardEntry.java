package uk.org.cricbase.Statistics.DTO;

import uk.org.cricbase.Player.Player;

public class BowlingLeaderboardEntry {
	private Player player;
	private BowlingStatsSummary statLine;

	public BowlingLeaderboardEntry() {}

	public Player getPlayer() {
		return player;
	}

	public void setPlayer(Player player) {
		this.player = player;
	}

	public BowlingStatsSummary getStatLine() {
		return statLine;
	}

	public void setStatLine(BowlingStatsSummary statLine) {
		this.statLine = statLine;
	}
}
