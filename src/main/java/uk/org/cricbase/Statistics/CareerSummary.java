package uk.org.cricbase.Statistics;

import java.util.List;

public record CareerSummary (
	List<SeasonBowlingStatsSummary> bowlingStats,
	List<SeasonBattingStatsSummary> battingStats
) {}
