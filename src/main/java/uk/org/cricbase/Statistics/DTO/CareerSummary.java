package uk.org.cricbase.Statistics.DTO;

import java.util.List;

public record CareerSummary (
	List<SeasonBowlingStatsSummary> bowlingStats,
	BowlingStatsSummary careerBowling,
	List<SeasonBattingStatsSummary> battingStats,
	BattingStatsSummary careerBatting
) {}
