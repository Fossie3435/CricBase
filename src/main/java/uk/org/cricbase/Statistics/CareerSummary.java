package uk.org.cricbase.Statistics;

import java.util.List;

public record CareerSummary (
	List<BowlingStatsSummary> bowlingStats,
	List<BattingStatsSummary> battingStats
) {}
