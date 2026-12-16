package uk.org.cricbase.Tournament.Points;

public record Points(
	int teamOnePoints,
	int teamTwoPoints
) {
	public int getTotalPoints() {
		return teamOnePoints() + teamTwoPoints();
	}
}
