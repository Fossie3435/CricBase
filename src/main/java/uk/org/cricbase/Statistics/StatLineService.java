package uk.org.cricbase.Statistics;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import uk.org.cricbase.BattingPerformance.BattingPerformanceMapper;
import uk.org.cricbase.BattingPerformance.BattingPerformanceSummary;
import uk.org.cricbase.BowlingPerformance.BowlingPerformanceMapper;
import uk.org.cricbase.BowlingPerformance.BowlingPerformanceSummary;
import uk.org.cricbase.Match.Models.MatchFormat;
import uk.org.cricbase.Match.Models.TeamType;
import uk.org.cricbase.Player.Player;
import uk.org.cricbase.Player.PlayerService;
import uk.org.cricbase.Statistics.DTO.BattingLeaderboardEntry;
import uk.org.cricbase.Statistics.DTO.BattingStatsSummary;
import uk.org.cricbase.Statistics.DTO.BowlingLeaderboardEntry;
import uk.org.cricbase.Statistics.DTO.BowlingStatsSummary;
import uk.org.cricbase.Statistics.DTO.CareerSummary;
import uk.org.cricbase.Statistics.DTO.SeasonBowlingStatsSummary;
import uk.org.cricbase.Statistics.DTO.StatLeaderboard;
import uk.org.cricbase.Statistics.DTO.YearBattingStatsSummary;
import uk.org.cricbase.Statistics.DTO.YearBowlingStatsSummary;

@Service
public class StatLineService {
	private StatLineMapper statLineMapper;
	private PlayerService playerService;
	private BattingPerformanceMapper battingPerformanceMapper;
	private BowlingPerformanceMapper bowlingPerformanceMapper;

	public StatLineService(StatLineMapper statLineMapper, PlayerService playerService,
			BattingPerformanceMapper battingPerformanceMapper, BowlingPerformanceMapper bowlingPerformanceMapper) {
		this.statLineMapper = statLineMapper;
		this.playerService = playerService;
		this.battingPerformanceMapper = battingPerformanceMapper;
		this.bowlingPerformanceMapper = bowlingPerformanceMapper;
	}

	public void calculateStatlines(long tournamentEditionId) {
		List<Player> players = playerService.getPlayersByTournamentEdition(tournamentEditionId);
		for(Player p : players) {
			this.calculateStatlinesForPlayer(tournamentEditionId, p.getId());
		}
	}

	public void calculateStatlinesForPlayer(long tournamentEditionId, String playerId) {
		int matches = this.statLineMapper.getMatchCount(tournamentEditionId, playerId);
		if(matches == 0) {
			return;
		}
		List<BattingPerformanceSummary> battingPerformances = this.battingPerformanceMapper.getBattingPerformancesByPlayerIdAndTournamentEditionId(tournamentEditionId, playerId);
		if(battingPerformances.size() != 0) {
			BattingStatLine battingStatLine = new BattingStatLine(playerId, tournamentEditionId);
			for(BattingPerformanceSummary bp : battingPerformances) {
				battingStatLine.add(bp);
			}
			battingStatLine.setMatches(matches);
			battingStatLine.setBest(this.battingPerformanceMapper.getBestBattingPerformanceByTournamentEditionIdAndPlayerId(tournamentEditionId, playerId));
			this.statLineMapper.insertOrUpdateBattingStats(battingStatLine);
		}

		List<BowlingPerformanceSummary> bowlingPerformances = this.bowlingPerformanceMapper.getBowlingPerformancesByPlayerIdAndTournamentEditionId(tournamentEditionId, playerId);
		if(bowlingPerformances.size() != 0) {
			BowlingStatLine bowlingStatLine = new BowlingStatLine(playerId, tournamentEditionId);
			for(BowlingPerformanceSummary bp : bowlingPerformances) {
				bowlingStatLine.add(bp);
			}
			bowlingStatLine.setMatches(matches);
			bowlingStatLine.setBest(this.bowlingPerformanceMapper.getBestBowlingPerformanceByTournamentEditionIdAndPlayerId(tournamentEditionId, playerId));
			bowlingStatLine.setTenWicketHauls(this.bowlingPerformanceMapper.getTenWicketHaulCountByTournamentEditionIdAndPlayerId(tournamentEditionId, playerId));
			this.statLineMapper.insertOrUpdateBowlingStats(bowlingStatLine);	
		}
	}

    public CareerSummary getCareerStats(String playerId, MatchFormat matchFormat, TeamType teamType) {
		List<YearBattingStatsSummary> battingStats = this.statLineMapper.getYearBattingStatsSummary(playerId, matchFormat, teamType);
		BattingStatsSummary careerBatting = this.statLineMapper.getCareerBattingStats(playerId, matchFormat, teamType);

		List<YearBowlingStatsSummary> bowlingStats = this.statLineMapper.getYearBowlingStatsSummary(playerId, matchFormat, teamType);
		BowlingStatsSummary careerBowling = this.statLineMapper.getCareerBowlingStats(playerId, matchFormat, teamType);

		return new CareerSummary(bowlingStats, careerBowling, battingStats, careerBatting);
    }

    public List<StatLeaderboard> getStatLeadersForTournamentEdition(long editionId) {
   		ArrayList<StatLeaderboard> leaderboards = new ArrayList<>();
		leaderboards.add(this.getHighestRunScorersForTournamentEdition(editionId, 5));
		leaderboards.add(this.getHighestWicketTakersForTournamentEdition(editionId, 5));
		leaderboards.add(this.getHighestStrikeRatesForTournamentEdition(editionId, 5));
		leaderboards.add(this.getLowestEconomyRatesForTournamentEdition(editionId, 5));
		leaderboards.add(this.getHighestBattingAverageForTournamentEdition(editionId, 5));
		leaderboards.add(this.getLowestBowlingAverageForTournamentEdition(editionId, 5));
		return leaderboards;
	}

	public StatLeaderboard getHighestRunScorersForTournamentEdition(long editionId, int entries) {
		StatLeaderboard sb = new StatLeaderboard("Highest Run Scorers", "runs", "runs", "batting");
		sb.setEntries(this.statLineMapper.getHighestRunScorersByTournamentEditionId(editionId, entries));
		sb.setDecimalPlaces(0);
		sb.generateEntryNumbers();
		return sb;
	}	
	public StatLeaderboard getHighestWicketTakersForTournamentEdition(long editionId, int entries) {
		StatLeaderboard sb = new StatLeaderboard("Highest Wicket Takers", "wickets", "wickets", "bowling");
		sb.setEntries(this.statLineMapper.getHighestWicketTakersByTournamentEditionId(editionId, entries));
		sb.setDecimalPlaces(0);
		sb.generateEntryNumbers();
		return sb;
	}
	public StatLeaderboard getHighestStrikeRatesForTournamentEdition(long editionId, int entries) {
		StatLeaderboard sb = new StatLeaderboard("Highest Strike Rates", "strikeRate", "SR", "batting");
		sb.setEntries(this.statLineMapper.getHighestStrikeRatesByTournamentEditionId(editionId, entries));
		sb.setDecimalPlaces(0);
		sb.generateEntryNumbers();
		return sb;
	}	
	public StatLeaderboard getLowestEconomyRatesForTournamentEdition(long editionId, int entries) {
		StatLeaderboard sb = new StatLeaderboard("Lowest Economy Rates", "economyRate", "ER", "bowling");
		sb.setEntries(this.statLineMapper.getLowestEconomyRatesByTournamentEditionId(editionId, entries));
		sb.setDecimalPlaces(2);
		sb.generateEntryNumbers();
		return sb;
	}

	public StatLeaderboard getHighestBattingAverageForTournamentEdition(long editionId, int entries) {
		StatLeaderboard sb = new StatLeaderboard("Highest Batting Averages", "average", "", "batting");
		sb.setEntries(this.statLineMapper.getHighestBattingAverageByTournamentEditionId(editionId, entries));
		sb.setDecimalPlaces(2);
		sb.generateEntryNumbers();
		return sb;
	}

	public StatLeaderboard getLowestBowlingAverageForTournamentEdition(long editionId, int entries) {
		StatLeaderboard sb = new StatLeaderboard("Lowest Bowling Average", "average", "", "bowling");
		sb.setEntries(this.statLineMapper.getLowestBowlingAverageForTournamentEdition(editionId, entries));
		sb.setDecimalPlaces(2);
		sb.generateEntryNumbers();
		return sb;
	}

    public List<BattingLeaderboardEntry> getQualifiedBattingStatLinesForTournamentEdition(long editionId) {
		return this.statLineMapper.getQualifiedBattingStatsByTournamentEditionId(editionId);
    }

    public List<BowlingLeaderboardEntry> getQualifiedBowlingStatLinesForTournamentEdition(long editionId) {
		return this.statLineMapper.getQualifiedBowlingStatsByTournamentEditionId(editionId);
    }

    public List<StatLeaderboard> getStatLeadersForTournament(long tournamentId) {
   		ArrayList<StatLeaderboard> leaderboards = new ArrayList<>();
		leaderboards.add(this.getHighestRunScorersForTournament(tournamentId, 5));
		leaderboards.add(this.getHighestWicketTakersForTournament(tournamentId, 5));
	//	leaderboards.add(this.getHighestStrikeRatesForTournament(tournamentId, 5));
	//	leaderboards.add(this.getLowestEconomyRatesForTournament(tournamentId, 5));
		return leaderboards;
	}
	
	public StatLeaderboard getHighestRunScorersForTournament(long tournamentId, int entries) {
		StatLeaderboard sb = new StatLeaderboard("Highest Run Scorers", "runs", "runs", "batting");
		sb.setEntries(this.statLineMapper.getHighestRunScorersByTournamentId(tournamentId, entries));
		sb.setDecimalPlaces(0);
		sb.generateEntryNumbers();
		return sb;
	}	
	public StatLeaderboard getHighestWicketTakersForTournament(long tournamentId, int entries) {
		StatLeaderboard sb = new StatLeaderboard("Highest Wicket Takers", "wickets", "wickets", "bowling");
		sb.setEntries(this.statLineMapper.getHighestWicketTakersByTournamentId(tournamentId, entries));
		sb.setDecimalPlaces(0);
		sb.generateEntryNumbers();
		return sb;
	}
	public StatLeaderboard getHighestStrikeRatesForTournament(long tournamentId, int entries) {
		StatLeaderboard sb = new StatLeaderboard("Highest Strike Rates", "strikeRate", "SR", "batting");
		//sb.setEntries(this.statLineMapper.getHighestStrikeRatesByTournamentId(tournamentId, entries));
		sb.setDecimalPlaces(0);
		sb.generateEntryNumbers();
		return sb;
	}	
	public StatLeaderboard getLowestEconomyRatesForTournament(long tournamentId, int entries) {
		StatLeaderboard sb = new StatLeaderboard("Lowest Economy Rates", "economyRate", "ER", "bowling");
		//sb.setEntries(this.statLineMapper.getLowestEconomyRatesByTournamentId(tournamentId, entries));
		sb.setDecimalPlaces(2);
		sb.generateEntryNumbers();
		return sb;
	}
	public List<BattingLeaderboardEntry> getQualifiedBattingStatLinesForTournament(long tournamentId) {
		return this.statLineMapper.getQualifiedBattingStatsByTournamentId(tournamentId);
    }

    public List<BowlingLeaderboardEntry> getQualifiedBowlingStatLinesForTournament(long tournamentId) {
		return this.statLineMapper.getQualifiedBowlingStatsByTournamentId(tournamentId);
    }
}
