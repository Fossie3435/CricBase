import { BattingPerformanceSummary, BowlingPerformanceSummary } from "./Match";
import { Player } from "./Player";

export interface CombinedStats {
	battingStats: BattingStatline[];
	careerBatting: BattingStatline;
	bowlingStats: BowlingStatline[];
	careerBowling: BowlingStatline;
}

export interface BattingLeaderboardEntry {
	player: Player;
	statLine: BattingStatline;
}

export interface BattingStatline {
	year: string;
	tournamentStats: EventBattingStatline[];
	matches: number;
	innings: number;
	runs: number;
	ballsFaced: number;
	fours: number;
	sixes: number;
	dismissals: number;
	strikeRate: number;
	average: number;
	best: BattingPerformanceSummary;
	fifties: number;
	centuries: number;
}

export interface EventBattingStatline {
	tournamentEditionId: number;
	tournamentEditionName: string;
	rosterTricode: string;
	rosterId: number;
	matches: number;
	innings: number;
	runs: number;
	ballsFaced: number;
	fours: number;
	sixes: number;
	dismissals: number;
	strikeRate: number;
	average: number;
	best: BattingPerformanceSummary;
	fifties: number;
	centuries: number;
}

export interface BowlingLeaderboardEntry {
	player: Player;
	statLine: BowlingStatline;
}

export interface BowlingStatline {
	year: string;
	tournamentStats: EventBowlingStatline[];
	matches: number;
	innings: number;
	ballsBowled: number;
	runsConceded: number;
	wickets: number;
	maidens: number;
	foursConceded: number;
	sixesConceded: number;
	wides: number;
	noBalls: number;
	economyRate: number;
	average: number;
	best: BowlingPerformanceSummary;
	fiveWicketHauls: number;
	tenWicketHauls: number;
}

export interface EventBowlingStatline {
	tournamentEditionId: number;
	tournamentEditionName: string;
	rosterTricode: string;
	rosterId: number;
	matches: number;
	innings: number;
	ballsBowled: number;
	runsConceded: number;
	wickets: number;
	maidens: number;
	foursConceded: number;
	sixesConceded: number;
	wides: number;
	noBalls: number;
	economyRate: number;
	average: number;
	best: BowlingPerformanceSummary;	
	fiveWicketHauls: number;
	tenWicketHauls: number;
}
