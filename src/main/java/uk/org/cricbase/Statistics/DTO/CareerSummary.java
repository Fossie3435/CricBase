package uk.org.cricbase.Statistics.DTO;

import java.util.List;

public record CareerSummary (
	List<YearBowlingStatsSummary> bowlingStats,
	BowlingStatsSummary careerBowling,
	List<YearBattingStatsSummary> battingStats,
	BattingStatsSummary careerBatting
) {}
