package uk.org.cricbase.Statistics;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import uk.org.cricbase.Match.Models.MatchFormat;
import uk.org.cricbase.Match.Models.TeamType;
import uk.org.cricbase.Statistics.DTO.BattingLeaderboardEntry;
import uk.org.cricbase.Statistics.DTO.BattingStatsSummary;
import uk.org.cricbase.Statistics.DTO.BowlingLeaderboardEntry;
import uk.org.cricbase.Statistics.DTO.BowlingStatsSummary;
import uk.org.cricbase.Statistics.DTO.SeasonBattingStatsSummary;
import uk.org.cricbase.Statistics.DTO.SeasonBowlingStatsSummary;
import uk.org.cricbase.Statistics.DTO.StatLeaderboardEntry;
import uk.org.cricbase.Statistics.DTO.YearBattingStatsSummary;
import uk.org.cricbase.Statistics.DTO.YearBowlingStatsSummary;

@Mapper
public interface StatLineMapper {
	@Select("""
		SELECT COUNT(*) 
		FROM Players_teams pt 
		JOIN teams t ON pt.team_id = t.id 
		JOIN matches m ON t.match_id = m.id
		WHERE m.tournament_id = #{tId} 
		AND player_id = #{pId}
	""")
    int getMatchCount(@Param("tId") long tournamentEditionId, @Param("pId") String playerId);

	@Insert("""
		INSERT INTO bowling_stats
			(bowler_id, tournament_edition_id, matches, innings, balls_bowled, runs_conceded, wickets, maidens, fours_conceded, sixes_conceded, wides, no_balls, best, five_wicket_hauls, ten_wicket_hauls)
		VALUES
			(#{bowlerId}, #{tournamentEditionId}, #{matches}, #{innings}, #{ballsBowled}, #{runsConceded}, #{wickets}, #{maidens}, #{foursConceded}, #{sixesConceded}, #{wides}, #{noBalls}, #{best.id}, #{fiveWicketHauls}, #{tenWicketHauls})
		ON CONFLICT (bowler_id, tournament_edition_id) DO UPDATE SET
			matches = EXCLUDED.matches,
			innings = EXCLUDED.innings,
			balls_bowled = EXCLUDED.balls_bowled,
			runs_conceded = EXCLUDED.runs_conceded,
			wickets = EXCLUDED.wickets,
			maidens = EXCLUDED.maidens,
			fours_conceded = EXCLUDED.fours_conceded,
			sixes_conceded = EXCLUDED.sixes_conceded,
			wides = EXCLUDED.wides,
			no_balls = EXCLUDED.no_balls,
			best = EXCLUDED.best,
			five_wicket_hauls = EXCLUDED.five_wicket_hauls,
			ten_wicket_hauls = EXCLUDED.ten_wicket_hauls
	""")
    void insertOrUpdateBowlingStats(BowlingStatLine bowlingStatLine);
	
	@Insert("""
		INSERT INTO batting_stats
			(batter_id, tournament_edition_id, runs, balls_faced, matches, innings, fours, sixes, dismissals, best, fifties, centuries)
		VALUES
			(#{batterId}, #{tournamentEditionId}, #{runsScored}, #{ballsFaced}, #{matches}, #{innings}, #{fours}, #{sixes}, #{dismissals}, #{best.id}, #{fifties}, #{centuries})
		ON CONFLICT (batter_id, tournament_edition_id) DO UPDATE SET
			matches = EXCLUDED.matches,
			innings = EXCLUDED.innings,
			runs = EXCLUDED.runs,
			balls_faced = EXCLUDED.balls_faced,
			fours = EXCLUDED.fours,
			sixes = EXCLUDED.sixes,
			dismissals = EXCLUDED.dismissals,
			best = EXCLUDED.best,
			fifties = EXCLUDED.fifties,
			centuries = EXCLUDED.centuries
	""")
    void insertOrUpdateBattingStats(BattingStatLine battingStatLine);
	
	@Select("""
    SELECT 
        bs.bowler_id,
        bs.tournament_edition_id,
        bs.matches,
        bs.innings,
        bs.balls_bowled,
        bs.runs_conceded,
        bs.wickets,
        bs.maidens,
        bs.fours_conceded,
		bs.sixes_conceded,
        bs.wides,
        bs.no_balls,
        te.id AS te_id,
        te.name AS te_name,
        lower(te.dates) AS te_start,
        upper(te.dates) AS te_end,
        te.edition AS te_edition,
		te.season AS te_season,
		bp.wicket_count AS best_wickets,
		bp.runs_conceded AS best_runs,
		(1.0 * bs.runs_conceded / NULLIF(bs.wickets, 0)) AS average,
		(6.0 * bs.runs_conceded / NULLIF(bs.balls_bowled, 0)) AS economyRate,
		r.id AS roster_id,
		r.tricode AS roster_tricode
    FROM bowling_stats bs
    JOIN tournament_editions te
        ON bs.tournament_edition_id = te.id
	JOIN players_rosters pr ON pr.player_id = #{playerId}
	JOIN rosters r ON pr.roster_id = r.id
	JOIN bowling_performances bp ON bs.best = bp.id
    WHERE bs.bowler_id = #{playerId}
	AND r.tournament_edition_id = bs.tournament_edition_id
	ORDER BY lower(te.dates)
    """)
	@ResultMap("bowlingStatsSummary") 
    List<BowlingStatsSummary> getBowlingStatsSummary(@Param("playerId") String playerId);

	@Select("""
    SELECT
        bs.runs,
        bs.balls_faced,
        bs.matches,
        bs.innings,
        bs.fours,
        bs.sixes,
        bs.dismissals,
		(100.0 * bs.runs / NULLIF(bs.balls_faced, 0)) AS strike_rate,
		COALESCE(1.0 * bs.runs / NULLIF(bs.dismissals, 0), bs.runs) AS average,
        te.id AS tournament_id,
        te.name AS tournament_name,
        lower(te.dates) AS tournament_start,
        upper(te.dates) AS tournament_end,
        te.edition AS tournament_edition,
		te.season AS tournament_season,
		bp.runs AS best_runs,
		bp.is_dismissed AS best_is_dismissed,
		r.id AS roster_id,
		r.tricode AS roster_tricode
    FROM batting_stats bs
    JOIN tournament_editions te
        ON bs.tournament_edition_id = te.id
	JOIN batting_performances bp ON bp.id = bs.best
	JOIN players_rosters pr ON pr.player_id = #{playerId}
	JOIN rosters r ON pr.roster_id = r.id
    WHERE bs.batter_id = #{playerId}
	AND r.tournament_edition_id = bs.tournament_edition_id
	ORDER BY lower(te.dates)
    """)
	@ResultMap("battingStatsSummary")
    List<BattingStatsSummary> getBattingStatsSummary(String playerId);

	@Results(id="statEntries", value = {
		@Result(property = "player.id", column = "player_id"),
		@Result(property = "player.name", column = "player_name"),
		@Result(property = "player.nickname", column = "player_nickname"),
		@Result(property = "stat", column = "stat"),
	})
	@Select("""
		SELECT 
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
			bs.runs AS stat
		FROM batting_stats bs
		JOIN players p ON bs.batter_id = p.id
		WHERE bs.tournament_edition_id = #{tId}
		ORDER BY stat DESC
		LIMIT #{entries}
	""")
    List<StatLeaderboardEntry> getHighestRunScorersByTournamentEditionId(@Param("tId")long editionId,@Param("entries") int entries);
	@ResultMap("statEntries")
	@Select("""
		SELECT 
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
			bs.wickets AS stat
		FROM bowling_stats bs
		JOIN players p ON bs.bowler_id = p.id
		WHERE bs.tournament_edition_id = #{tId}
		ORDER BY stat DESC
		LIMIT #{entries}
	""")
    List<StatLeaderboardEntry> getHighestWicketTakersByTournamentEditionId(@Param("tId")long editionId,@Param("entries") int entries);	
	@ResultMap("statEntries")
	@Select("""
		SELECT 
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
			(100.0 * bs.runs / NULLIF(bs.balls_faced, 0)) AS stat
		FROM batting_stats bs
		JOIN players p ON bs.batter_id = p.id
		WHERE bs.tournament_edition_id = #{tId}
		AND bs.balls_faced > 36 
		ORDER BY stat DESC
		LIMIT #{entries}
	""")
    List<StatLeaderboardEntry> getHighestStrikeRatesByTournamentEditionId(@Param("tId")long editionId,@Param("entries") int entries);
	@ResultMap("statEntries")
	@Select("""
		SELECT 
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
			(6.0 * bs.runs_conceded / NULLIF(bs.balls_bowled, 0)) AS stat
		FROM bowling_stats bs
		JOIN players p ON bs.bowler_id = p.id
		WHERE bs.tournament_edition_id = #{tId}
		AND bs.balls_bowled > 80
		ORDER BY stat ASC
		LIMIT #{entries}
	""")
    List<StatLeaderboardEntry> getLowestEconomyRatesByTournamentEditionId(@Param("tId")long editionId,@Param("entries") int entries);

	@ResultMap("battingLeaderboardEntry")
	@Select("""
		SELECT
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
		    bs.runs,
        	bs.balls_faced,
        	bs.matches,
        	bs.innings,
        	bs.fours,
        	bs.sixes,
        	bs.dismissals,
			(100.0 * bs.runs / NULLIF(bs.balls_faced, 0)) AS strike_rate,
			COALESCE(1.0 * bs.runs / NULLIF(bs.dismissals,0), bs.runs) AS average,
			bp.runs AS best_runs,
			bp.is_dismissed AS best_is_dismissed,
        	te.id AS tournament_id,
        	te.name AS tournament_name,
        	lower(te.dates) AS tournament_start,
        	upper(te.dates) AS tournament_end,
        	te.edition AS tournament_edition,
			te.season AS tournament_season
    	FROM batting_stats bs
    	JOIN tournament_editions te
        ON bs.tournament_edition_id = te.id
		JOIN players p ON p.id = bs.batter_id
		JOIN batting_performances bp ON bs.best = bp.id
    	WHERE bs.tournament_edition_id = #{tId} AND bs.balls_faced > 36
	""")
    List<BattingLeaderboardEntry> getQualifiedBattingStatsByTournamentEditionId(@Param("tId") long editionId);

	@ResultMap("bowlingLeaderboardEntry")
	@Select("""
		SELECT
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
	        bs.tournament_edition_id,
	        bs.matches,
    	    bs.innings,
        	bs.balls_bowled,
        	bs.runs_conceded,
        	bs.wickets,
        	bs.maidens,
        	bs.fours_conceded,
			bs.sixes_conceded,
        	bs.wides,
        	bs.no_balls,
        	te.id AS te_id,
        	te.name AS te_name,
        	lower(te.dates) AS te_start,
        	upper(te.dates) AS te_end,
        	te.edition AS te_edition,
			te.season AS te_season,
			bp.wicket_count AS best_wickets,
			bp.runs_conceded AS best_runs,
			(1.0 * bs.runs_conceded / NULLIF(bs.wickets, 0)) AS average,
			(5.0 * bs.runs_conceded / NULLIF(bs.balls_bowled, 0)) AS economyRate
    	FROM bowling_stats bs
    	JOIN tournament_editions te
        ON bs.tournament_edition_id = te.id
		JOIN bowling_performances bp ON bs.best = bp.id
		JOIN players p ON p.id = bs.bowler_id
		WHERE bs.tournament_edition_id = #{tId} AND bs.balls_bowled > 80
	""")
	List<BowlingLeaderboardEntry> getQualifiedBowlingStatsByTournamentEditionId(@Param("tId") long editionId);
	
	@ResultMap("statEntries")
	@Select("""
		SELECT 
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
			COALESCE(1.0 * bs.runs / NULLIF(bs.dismissals, 0), bs.runs) AS stat
		FROM batting_stats bs
		JOIN players p ON bs.batter_id = p.id
		WHERE bs.tournament_edition_id = #{tId}
		AND bs.balls_faced > 36
		ORDER BY stat DESC
		LIMIT #{entries}
	""")
    List<StatLeaderboardEntry> getHighestBattingAverageByTournamentEditionId(@Param("tId") long editionId,@Param("entries") int entries);

	@ResultMap("statEntries")
	@Select("""
		SELECT 
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
			COALESCE(1.0 * bs.runs_conceded / NULLIF(bs.wickets, 0), bs.runs_conceded) AS stat
		FROM bowling_stats bs
		JOIN players p ON bs.bowler_id = p.id
		WHERE bs.tournament_edition_id = #{tId}
		AND bs.balls_bowled > 80
		ORDER BY stat ASC
		LIMIT #{entries}
	""")
    List<StatLeaderboardEntry> getLowestBowlingAverageForTournamentEdition(@Param("tId") long editionId,@Param("entries") int entries);
    
	@ResultMap("statEntries")
	@Select("""
		SELECT 
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
			SUM(bs.runs) AS stat
		FROM batting_stats bs
		JOIN players p ON bs.batter_id = p.id
		JOIN tournament_editions te ON bs.tournament_edition_id = te.id
		WHERE te.tournament_id = #{tId}
		GROUP BY p.id
		ORDER BY stat DESC
		LIMIT #{entries}
	""")
	List<StatLeaderboardEntry> getHighestRunScorersByTournamentId(@Param("tId") long tournamentId,@Param("entries") int entries);

	@ResultMap("statEntries")
	@Select("""
		SELECT 
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
			SUM(bs.wickets) AS stat
		FROM bowling_stats bs
		JOIN players p ON bs.bowler_id = p.id
		JOIN tournament_editions te ON bs.tournament_edition_id = te.id
		WHERE te.tournament_id = #{tId}
		GROUP BY p.id
		ORDER BY stat DESC
		LIMIT #{entries}
	""")
    List<StatLeaderboardEntry> getHighestWicketTakersByTournamentId(@Param("tId") long tournamentId,@Param("entries") int entries);
	@ResultMap("battingLeaderboardEntry")
	@Select("""
		WITH best_batting_performances AS (
			SELECT 
				bs.batter_id,
				bp.runs,
				bp.is_dismissed,
				ROW_NUMBER() OVER (
					PARTITION BY bs.batter_id
					ORDER BY 
						bp.runs DESC,
						bp.is_dismissed ASC
				) AS rn
			FROM batting_stats bs 
			JOIN batting_performances bp ON bs.best = bp.id
			JOIN tournament_editions te ON bs.tournament_edition_id = te.id
			WHERE te.tournament_id = #{tId}
		)
		SELECT 
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
		    SUM(bs.runs) AS runs,
        	SUM(bs.balls_faced) AS balls_faced,
        	SUM(bs.matches) AS matches,
        	SUM(bs.innings) AS innings,
        	SUM(bs.fours) AS fours,
        	SUM(bs.sixes) AS sixes,
        	SUM(bs.dismissals) AS dismissals,
			(100.0 * SUM(bs.runs) / NULLIF(SUM(bs.balls_faced), 0)) AS strike_rate,
			COALESCE(1.0 * SUM(bs.runs) / NULLIF(SUM(bs.dismissals),0), SUM(bs.runs)) AS average,
			bbp.runs AS best_runs,
			bbp.is_dismissed AS best_is_dismissed,
			t.id AS tournament_id,
        	t.name AS tournament_name
		FROM batting_stats bs
		JOIN players p ON bs.batter_id = p.id
		JOIN tournament_editions te ON bs.tournament_edition_id = te.id
		JOIN tournaments t ON te.tournament_id = t.id
		JOIN best_batting_performances bbp ON bs.batter_id = bbp.batter_id 
		AND bbp.rn = 1
		WHERE t.id = #{tId}
		GROUP BY p.id, p.name, p.nickname, t.id, t.name, bbp.runs, bbp.is_dismissed
	""")
    List<BattingLeaderboardEntry> getQualifiedBattingStatsByTournamentId(@Param("tId") long tournamentId);

	@ResultMap("bowlingLeaderboardEntry")
	@Select("""
		WITH best_bowling_performances AS (
			SELECT 
				bs.bowler_id,
				bp.wicket_count,
				bp.runs_conceded,
				ROW_NUMBER() OVER (
					PARTITION BY bs.bowler_id
					ORDER BY 
						bp.wicket_count DESC,
						bp.runs_conceded ASC
				) AS rn
			FROM bowling_stats bs 
			JOIN bowling_performances bp ON bs.best = bp.id
			JOIN tournament_editions te ON bs.tournament_edition_id = te.id
			WHERE te.tournament_id = #{tId}
		)
		SELECT 
			p.id AS player_id,
			p.name AS player_name,
			p.nickname AS player_nickname,
			SUM(bs.matches) AS matches,
    	    SUM(bs.innings) AS innings,
        	SUM(bs.balls_bowled) AS balls_bowled,
        	SUM(bs.runs_conceded) AS runs_conceded,
        	SUM(bs.wickets) AS wickets,
        	SUM(bs.maidens) AS maidens,
        	SUM(bs.fours_conceded) AS fours_conceded,
			SUM(bs.sixes_conceded) AS sixes_conceded,
        	SUM(bs.wides) AS wides,
        	SUM(bs.no_balls) AS no_balls,
			(1.0 * SUM(bs.runs_conceded) / NULLIF(SUM(bs.wickets), 0)) AS average,
			(6.0 * SUM(bs.runs_conceded) / NULLIF(SUM(bs.balls_bowled), 0)) AS economyRate,
			bbp.wicket_count AS best_wickets,
			bbp.runs_conceded AS best_runs,
			t.id AS tournament_id,
        	t.name AS tournament_name
		FROM bowling_stats bs
		JOIN players p ON bs.bowler_id = p.id
		JOIN best_bowling_performances bbp ON bs.bowler_id = bbp.bowler_id
		AND bbp.rn = 1
		JOIN tournament_editions te ON bs.tournament_edition_id = te.id
		JOIN tournaments t ON te.tournament_id = t.id
		WHERE t.id = #{tId}
		GROUP BY p.id, p.name, p.nickname, t.id, t.name, bbp.wicket_count, bbp.runs_conceded
	""")
    List<BowlingLeaderboardEntry> getQualifiedBowlingStatsByTournamentId(long tournamentId);

	@Select("""
		WITH tournament_stats AS (
			SELECT
				te.season,
				te.id AS tournament_edition_id,
				te.name AS tournament_edition_name,
				te.dates AS tournament_edition_dates,

				r.id AS roster_id,
				r.tricode AS roster_tricode,

				bs.runs AS runs,
				bs.balls_faced AS balls_faced,
				bs.matches AS matches,
				bs.innings AS innings,
				bs.fours AS fours,
				bs.sixes AS sixes,
				bs.dismissals AS dismissals,
				bp.runs AS best_runs,
				bp.is_dismissed AS best_is_dismissed,
				bs.fifties AS fifties,
				bs.centuries AS centuries,

				100.0 * bs.runs
					/ NULLIF(bs.balls_faced, 0) AS strike_rate,

				COALESCE(
					1.0 * bs.runs
						/ NULLIF(bs.dismissals, 0),
					bs.runs
				) AS average

			FROM batting_stats bs
			JOIN tournament_editions te
				ON te.id = bs.tournament_edition_id
			JOIN players_rosters pr ON pr.player_id = bs.batter_id 
			JOIN rosters r ON pr.roster_id = r.id AND r.tournament_edition_id = te.id
			JOIN batting_performances bp
				ON bs.best = bp.id

			WHERE bs.batter_id = #{playerId}
		),	season_stats AS (
			SELECT
				season,

				SUM(runs) AS runs,
				SUM(balls_faced) AS balls_faced,
				SUM(matches) AS matches,
				SUM(innings) AS innings,
				SUM(fours) AS fours,
				SUM(sixes) AS sixes,
				SUM(dismissals) AS dismissals,
				SUM(fifties) AS fifties,
				SUM(centuries) AS centuries,

				100.0 * SUM(runs)
					/ NULLIF(SUM(balls_faced), 0) AS strike_rate,

				COALESCE(
					1.0 * SUM(runs)
						/ NULLIF(SUM(dismissals), 0),
					SUM(runs)
				) AS average

			FROM batting_stats bs 
			JOIN tournament_editions te ON bs.tournament_edition_id = te.id
			
			WHERE bs.batter_id = #{playerId}
			GROUP BY season
		), best_performance AS (
			SELECT 
				bs.tournament_edition_id,
				te.season,
				bp.*,
			RANK() OVER (
            	PARTITION BY te.season 
            	ORDER BY bp.runs DESC, bp.is_dismissed ASC
        	) AS rank 
			FROM 
				batting_stats bs
			JOIN batting_performances bp ON bs.best = bp.id
			JOIN tournament_editions te ON bs.tournament_edition_id = te.id
			WHERE bs.batter_id = #{playerId}
		)
		SELECT
			ss.season,

			ss.runs,
			ss.balls_faced,
			ss.matches,
			ss.innings,
			ss.fours,
			ss.sixes,
			ss.dismissals,
			ss.strike_rate,
			ss.average,
			ss.fifties,
			ss.centuries,
			
			sb.runs AS best_runs,
			sb.is_dismissed AS best_is_dismissed,

			ts.tournament_edition_id,
			ts.tournament_edition_name,
			ts.roster_id,
			ts.roster_tricode,

			ts.runs AS tournament_runs,
			ts.balls_faced AS tournament_balls_faced,
			ts.matches AS tournament_matches,
			ts.innings AS tournament_innings,
			ts.fours AS tournament_fours,
			ts.sixes AS tournament_sixes,
			ts.dismissals AS tournament_dismissals,
			ts.fifties AS tournament_fifties,
			ts.centuries AS tournament_centuries,
			ts.strike_rate AS tournament_strike_rate,
			ts.average AS tournament_average,
			ts.best_runs AS tournament_best_runs,
			ts.best_is_dismissed AS tournament_best_is_dismissed
		FROM season_stats ss
		LEFT JOIN best_performance sb
			ON ss.season = sb.season
			AND sb.rank = 1
		JOIN tournament_stats ts
			ON ts.season = ss.season
		ORDER BY
			ss.season ASC,
			lower (ts.tournament_edition_dates) ASC
		""")
	@ResultMap("seasonBattingStatsSummary")
    List<SeasonBattingStatsSummary> getSeasonBattingStatsSummary(@Param("playerId") String playerId);

	@Select("""
		WITH tournament_stats AS (
			SELECT
				te.season,
				te.id AS tournament_edition_id,
				te.name AS tournament_edition_name,
				te.dates AS tournament_edition_dates,

				r.id AS roster_id,
				r.tricode AS roster_tricode,

				bs.runs_conceded AS runs_conceded,
				bs.balls_bowled AS balls_bowled,
				bs.matches AS matches,
				bs.innings AS innings,
				bs.wickets AS wickets,
				bs.maidens AS maidens,
				bs.fours_conceded AS fours_conceded,
				bs.sixes_conceded AS sixes_conceded,
				bs.wides AS wides,
				bs.no_balls AS no_balls,

				bp.wicket_count AS best_wickets,
				bp.runs_conceded AS best_runs,

				(1.0 * bs.runs_conceded
					/ NULLIF(bs.wickets, 0)) AS average,

				(6.0 * bs.runs_conceded
					/ NULLIF(bs.balls_bowled, 0)) AS economy_rate

			FROM bowling_stats bs
			JOIN tournament_editions te
				ON te.id = bs.tournament_edition_id
			JOIN players_rosters pr
				ON pr.player_id = bs.bowler_id
			JOIN rosters r
				ON pr.roster_id = r.id
				AND r.tournament_edition_id = te.id
			JOIN bowling_performances bp
				ON bs.best = bp.id

			WHERE bs.bowler_id = #{playerId}
		),
		season_stats AS (
			SELECT
				te.season,

				SUM(bs.runs_conceded) AS runs_conceded,
				SUM(bs.balls_bowled) AS balls_bowled,
				SUM(bs.matches) AS matches,
				SUM(bs.innings) AS innings,
				SUM(bs.wickets) AS wickets,
				SUM(bs.maidens) AS maidens,
				SUM(bs.fours_conceded) AS fours_conceded,
				SUM(bs.sixes_conceded) AS sixes_conceded,
				SUM(bs.wides) AS wides,
				SUM(bs.no_balls) AS no_balls,

				(1.0 * SUM(bs.runs_conceded)
					/ NULLIF(SUM(bs.wickets), 0)) AS average,

				(6.0 * SUM(bs.runs_conceded)
					/ NULLIF(SUM(bs.balls_bowled), 0)) AS economy_rate

			FROM bowling_stats bs
			JOIN tournament_editions te
				ON bs.tournament_edition_id = te.id

			WHERE bs.bowler_id = #{playerId}
			GROUP BY te.season
		),
		best_performance AS (
			SELECT
				bs.tournament_edition_id,
				te.season,
				bp.*,

				RANK() OVER (
					PARTITION BY te.season
					ORDER BY bp.wicket_count DESC, bp.runs_conceded ASC
				) AS rank

			FROM bowling_stats bs
			JOIN bowling_performances bp
				ON bs.best = bp.id
			JOIN tournament_editions te
				ON bs.tournament_edition_id = te.id

			WHERE bs.bowler_id = #{playerId}
		)
		SELECT
			ss.season,

			ss.runs_conceded,
			ss.balls_bowled,
			ss.matches,
			ss.innings,
			ss.wickets,
			ss.maidens,
			ss.fours_conceded,
			ss.sixes_conceded,
			ss.wides,
			ss.no_balls,
			ss.average,
			ss.economy_rate,

			sb.wicket_count AS best_wickets,
			sb.runs_conceded AS best_runs,

			ts.tournament_edition_id,
			ts.tournament_edition_name,
			ts.roster_id,
			ts.roster_tricode,

			ts.runs_conceded AS tournament_runs_conceded,
			ts.balls_bowled AS tournament_balls_bowled,
			ts.matches AS tournament_matches,
			ts.innings AS tournament_innings,
			ts.wickets AS tournament_wickets,
			ts.maidens AS tournament_maidens,
			ts.fours_conceded AS tournament_fours_conceded,
			ts.sixes_conceded AS tournament_sixes_conceded,
			ts.wides AS tournament_wides,
			ts.no_balls AS tournament_no_balls,
			ts.average AS tournament_average,
			ts.economy_rate AS tournament_economy_rate,
			ts.best_wickets AS tournament_best_wickets,
			ts.best_runs AS tournament_best_runs

		FROM season_stats ss
		LEFT JOIN best_performance sb
			ON ss.season = sb.season
			AND sb.rank = 1
		JOIN tournament_stats ts
			ON ts.season = ss.season

		ORDER BY
			ss.season ASC,
			lower(ts.tournament_edition_dates) ASC
		""")
	@ResultMap("seasonBowlingStatsSummary")
    List<SeasonBowlingStatsSummary> getSeasonBowlingStatsSummary(@Param("playerId") String playerId);
	
	@ResultMap("battingStatsSummary")
	@Select(""" 
		WITH best_performance AS (
			SELECT 
				bp.*,
			RANK() OVER (
            	ORDER BY bp.runs DESC, bp.is_dismissed ASC
        	) AS rank 
			FROM 
				batting_stats bs
			JOIN batting_performances bp ON bs.best = bp.id
			JOIN tournament_editions te ON bs.tournament_edition_id = te.id
			WHERE bs.batter_id = #{playerId}
				AND te.team_type = #{teamType}::team_type
				AND te.match_format = #{matchFormat}::match_format
		)
		SELECT
			SUM(bs.matches) AS matches,
			SUM(bs.innings) AS innings,
			SUM(bs.runs) AS runs,
			SUM(bs.balls_faced) AS balls_faced,
			SUM(bs.fours) AS fours,
			SUM(bs.sixes) AS sixes,
			SUM(bs.centuries) AS centuries,
			SUM(bs.fifties) AS fifties,
			SUM(bs.dismissals) AS dismissals,
			100.0 * SUM(bs.runs)
				/ NULLIF(SUM(bs.balls_faced), 0) AS strike_rate,
			COALESCE(
				1.0 * SUM(bs.runs)
					/ NULLIF(SUM(bs.dismissals), 0),
				SUM(bs.runs)
			) AS average,
			bp.runs AS best_runs,
			bp.is_dismissed AS best_is_dismissed
		FROM batting_stats bs
		JOIN tournament_editions te
			ON te.id = bs.tournament_edition_id
		JOIN best_performance bp
			ON rank = 1
		WHERE bs.batter_id = #{playerId}
				AND te.team_type = #{teamType}::team_type
				AND te.match_format = #{matchFormat}::match_format
		GROUP BY
			bp.runs,
			bp.is_dismissed
	""") 
    BattingStatsSummary getCareerBattingStats(@Param("playerId") String playerId, @Param("matchFormat") MatchFormat matchFormat, @Param("teamType") TeamType teamType);

	@Select("""
		WITH tournament_stats AS (
			SELECT
				LEFT(te.season, 4) AS season,
				te.id AS tournament_edition_id,
				te.name AS tournament_edition_name,
				te.dates AS tournament_edition_dates,

				r.id AS roster_id,
				r.tricode AS roster_tricode,

				bs.runs AS runs,
				bs.balls_faced AS balls_faced,
				bs.matches AS matches,
				bs.innings AS innings,
				bs.fours AS fours,
				bs.sixes AS sixes,
				bs.dismissals AS dismissals,
				bp.runs AS best_runs,
				bp.is_dismissed AS best_is_dismissed,
				bs.fifties AS fifties,
				bs.centuries AS centuries,

				100.0 * bs.runs
					/ NULLIF(bs.balls_faced, 0) AS strike_rate,

				COALESCE(
					1.0 * bs.runs
						/ NULLIF(bs.dismissals, 0),
					bs.runs
				) AS average

			FROM batting_stats bs
			JOIN tournament_editions te
				ON te.id = bs.tournament_edition_id
			JOIN players_rosters pr ON pr.player_id = bs.batter_id 
			JOIN rosters r ON pr.roster_id = r.id AND r.tournament_edition_id = te.id
			JOIN batting_performances bp
				ON bs.best = bp.id

			WHERE bs.batter_id = #{playerId}
				AND te.team_type = #{teamType}::team_type
				AND te.match_format = #{matchFormat}::match_format
		),	season_stats AS (
			SELECT
				LEFT(te.season, 4) AS season,

				SUM(runs) AS runs,
				SUM(balls_faced) AS balls_faced,
				SUM(matches) AS matches,
				SUM(innings) AS innings,
				SUM(fours) AS fours,
				SUM(sixes) AS sixes,
				SUM(dismissals) AS dismissals,
				SUM(fifties) AS fifties,
				SUM(centuries) AS centuries,

				100.0 * SUM(runs)
					/ NULLIF(SUM(balls_faced), 0) AS strike_rate,

				COALESCE(
					1.0 * SUM(runs)
						/ NULLIF(SUM(dismissals), 0),
					SUM(runs)
				) AS average

			FROM batting_stats bs 
			JOIN tournament_editions te ON bs.tournament_edition_id = te.id
			
			WHERE bs.batter_id = #{playerId}
				AND te.team_type = #{teamType}::team_type
				AND te.match_format = #{matchFormat}::match_format
			GROUP BY LEFT(te.season, 4)
		), best_performance AS (
			SELECT 
				bs.tournament_edition_id,
				LEFT(te.season, 4) AS season,
				bp.*,
			RANK() OVER (
            	PARTITION BY LEFT(te.season, 4)
				ORDER BY bp.runs DESC, bp.is_dismissed ASC
        	) AS rank 
			FROM 
				batting_stats bs
			JOIN batting_performances bp ON bs.best = bp.id
			JOIN tournament_editions te ON bs.tournament_edition_id = te.id
			WHERE bs.batter_id = #{playerId} 
				AND te.team_type = #{teamType}::team_type
				AND te.match_format = #{matchFormat}::match_format
		)
		SELECT
			ss.season AS year,

			ss.runs,
			ss.balls_faced,
			ss.matches,
			ss.innings,
			ss.fours,
			ss.sixes,
			ss.dismissals,
			ss.strike_rate,
			ss.average,
			ss.fifties,
			ss.centuries,
			
			sb.runs AS best_runs,
			sb.is_dismissed AS best_is_dismissed,

			ts.tournament_edition_id,
			ts.tournament_edition_name,
			ts.roster_id,
			ts.roster_tricode,

			ts.runs AS tournament_runs,
			ts.balls_faced AS tournament_balls_faced,
			ts.matches AS tournament_matches,
			ts.innings AS tournament_innings,
			ts.fours AS tournament_fours,
			ts.sixes AS tournament_sixes,
			ts.dismissals AS tournament_dismissals,
			ts.fifties AS tournament_fifties,
			ts.centuries AS tournament_centuries,
			ts.strike_rate AS tournament_strike_rate,
			ts.average AS tournament_average,
			ts.best_runs AS tournament_best_runs,
			ts.best_is_dismissed AS tournament_best_is_dismissed
		FROM season_stats ss
		LEFT JOIN best_performance sb
			ON ss.season = sb.season
			AND sb.rank = 1
		JOIN tournament_stats ts
			ON ts.season = ss.season
		ORDER BY
			lower (ts.tournament_edition_dates) ASC
		""")
	@ResultMap("yearBattingStatsSummary")
    List<YearBattingStatsSummary> getYearBattingStatsSummary(@Param("playerId") String playerId, @Param("matchFormat") MatchFormat matchFormat, @Param("teamType") TeamType teamType);

	@Select("""
		WITH tournament_stats AS (
			SELECT
				LEFT(te.season, 4) AS season,
				te.id AS tournament_edition_id,
				te.name AS tournament_edition_name,
				te.dates AS tournament_edition_dates,

				r.id AS roster_id,
				r.tricode AS roster_tricode,

				bs.runs_conceded AS runs_conceded,
				bs.balls_bowled AS balls_bowled,
				bs.matches AS matches,
				bs.innings AS innings,
				bs.wickets AS wickets,
				bs.maidens AS maidens,
				bs.fours_conceded AS fours_conceded,
				bs.sixes_conceded AS sixes_conceded,
				bs.wides AS wides,
				bs.no_balls AS no_balls,

				bp.wicket_count AS best_wickets,
				bp.runs_conceded AS best_runs,
				bs.five_wicket_hauls AS five_wicket_hauls,
				bs.ten_wicket_hauls AS ten_wicket_hauls,

				1.0 * bs.runs_conceded
					/ NULLIF(bs.wickets, 0) AS average,

				6.0 * bs.runs_conceded
					/ NULLIF(bs.balls_bowled, 0) AS economy_rate

			FROM bowling_stats bs
			JOIN tournament_editions te
				ON te.id = bs.tournament_edition_id
			JOIN players_rosters pr
				ON pr.player_id = bs.bowler_id
			JOIN rosters r
				ON pr.roster_id = r.id
				AND r.tournament_edition_id = te.id
			JOIN bowling_performances bp
				ON bs.best = bp.id

			WHERE bs.bowler_id = #{playerId}
				AND te.team_type = #{teamType}::team_type
				AND te.match_format = #{matchFormat}::match_format
		),
		season_stats AS (
			SELECT
				LEFT(te.season, 4) AS season,

				SUM(bs.runs_conceded) AS runs_conceded,
				SUM(bs.balls_bowled) AS balls_bowled,
				SUM(bs.matches) AS matches,
				SUM(bs.innings) AS innings,
				SUM(bs.wickets) AS wickets,
				SUM(bs.maidens) AS maidens,
				SUM(bs.fours_conceded) AS fours_conceded,
				SUM(bs.sixes_conceded) AS sixes_conceded,
				SUM(bs.wides) AS wides,
				SUM(bs.no_balls) AS no_balls,
				SUM(bs.five_wicket_hauls) AS five_wicket_hauls,
				SUM(bs.ten_wicket_hauls) AS ten_wicket_hauls,

				1.0 * SUM(bs.runs_conceded)
					/ NULLIF(SUM(bs.wickets), 0) AS average,

				6.0 * SUM(bs.runs_conceded)
					/ NULLIF(SUM(bs.balls_bowled), 0) AS economy_rate

			FROM bowling_stats bs
			JOIN tournament_editions te
				ON bs.tournament_edition_id = te.id

			WHERE bs.bowler_id = #{playerId}
				AND te.team_type = #{teamType}::team_type
				AND te.match_format = #{matchFormat}::match_format
			GROUP BY LEFT(te.season, 4)
		),
		best_performance AS (
			SELECT
				bs.tournament_edition_id,
				LEFT(te.season, 4) AS season,
				bp.*,

				RANK() OVER (
					PARTITION BY LEFT(te.season, 4)
					ORDER BY bp.wicket_count DESC, bp.runs_conceded ASC
				) AS rank

			FROM bowling_stats bs
			JOIN bowling_performances bp
				ON bs.best = bp.id
			JOIN tournament_editions te
				ON bs.tournament_edition_id = te.id

			WHERE bs.bowler_id = #{playerId}
				AND te.team_type = #{teamType}::team_type
				AND te.match_format = #{matchFormat}::match_format
		)
		SELECT
			ss.season AS year,

			ss.runs_conceded,
			ss.balls_bowled,
			ss.matches,
			ss.innings,
			ss.wickets,
			ss.maidens,
			ss.fours_conceded,
			ss.sixes_conceded,
			ss.wides,
			ss.no_balls,
			ss.average,
			ss.economy_rate,
			ss.five_wicket_hauls,
			ss.ten_wicket_hauls,

			sb.wicket_count AS best_wickets,
			sb.runs_conceded AS best_runs,

			ts.tournament_edition_id,
			ts.tournament_edition_name,
			ts.roster_id,
			ts.roster_tricode,

			ts.runs_conceded AS tournament_runs_conceded,
			ts.balls_bowled AS tournament_balls_bowled,
			ts.matches AS tournament_matches,
			ts.innings AS tournament_innings,
			ts.wickets AS tournament_wickets,
			ts.maidens AS tournament_maidens,
			ts.fours_conceded AS tournament_fours_conceded,
			ts.sixes_conceded AS tournament_sixes_conceded,
			ts.wides AS tournament_wides,
			ts.no_balls AS tournament_no_balls,
			ts.average AS tournament_average,
			ts.economy_rate AS tournament_economy_rate,
			ts.best_wickets AS tournament_best_wickets,
			ts.best_runs AS tournament_best_runs,
			ts.five_wicket_hauls AS tournament_five_wicket_hauls,
			ts.ten_wicket_hauls AS tournament_ten_wicket_hauls
		FROM season_stats ss
		LEFT JOIN best_performance sb
			ON ss.season = sb.season
			AND sb.rank = 1
		JOIN tournament_stats ts
			ON ts.season = ss.season

		ORDER BY
			lower(ts.tournament_edition_dates) ASC
	""")
	@ResultMap("yearBowlingStatsSummary")
    List<YearBowlingStatsSummary> getYearBowlingStatsSummary(@Param("playerId") String playerId, @Param("matchFormat") MatchFormat matchFormat, @Param("teamType") TeamType teamType);

	@ResultMap("bowlingStatsSummary")
	@Select("""
		WITH best_performance AS (
			SELECT
				bp.*,
				RANK() OVER (
					ORDER BY bp.wicket_count DESC, bp.runs_conceded ASC
				) AS rank
			FROM bowling_stats bs
			JOIN bowling_performances bp
				ON bs.best = bp.id
			JOIN tournament_editions te
				ON bs.tournament_edition_id = te.id
			WHERE bs.bowler_id = #{playerId}
				AND te.team_type = #{teamType}::team_type
				AND te.match_format = #{matchFormat}::match_format
		)
		SELECT
			SUM(bs.matches) AS matches,
			SUM(bs.innings) AS innings,
			SUM(bs.runs_conceded) AS runs_conceded,
			SUM(bs.balls_bowled) AS balls_bowled,
			SUM(bs.wickets) AS wickets,
			SUM(bs.maidens) AS maidens,
			SUM(bs.fours_conceded) AS fours_conceded,
			SUM(bs.sixes_conceded) AS sixes_conceded,
			SUM(bs.wides) AS wides,
			SUM(bs.no_balls) AS no_balls,
			SUM(bs.five_wicket_hauls) AS five_wicket_hauls,
			SUM(bs.ten_wicket_hauls) AS ten_wicket_hauls,

			COALESCE(
				1.0 * SUM(bs.runs_conceded)
					/ NULLIF(SUM(bs.wickets), 0),
				SUM(bs.runs_conceded)
			) AS average,

			6.0 * SUM(bs.runs_conceded)
				/ NULLIF(SUM(bs.balls_bowled), 0) AS economy_rate,

			bp.wicket_count AS best_wickets,
			bp.runs_conceded AS best_runs

		FROM bowling_stats bs
		JOIN best_performance bp
			ON bp.rank = 1
		JOIN tournament_editions te
			ON te.id = bs.tournament_edition_id
		WHERE bs.bowler_id = #{playerId}
				AND te.team_type = #{teamType}::team_type
				AND te.match_format = #{matchFormat}::match_format
		GROUP BY
			bp.wicket_count,
			bp.runs_conceded
	""")
    BowlingStatsSummary getCareerBowlingStats(String playerId, @Param("matchFormat") MatchFormat matchFormat, @Param("teamType") TeamType teamType);
}
