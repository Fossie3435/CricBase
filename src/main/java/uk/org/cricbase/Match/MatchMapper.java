package uk.org.cricbase.Match;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import uk.org.cricbase.BattingPerformance.BattingPerformance;
import uk.org.cricbase.BowlingPerformance.BowlingPerformance;
import uk.org.cricbase.Match.DTO.DetailedInningSummary;
import uk.org.cricbase.Match.DTO.DetailedMatchSummary;
import uk.org.cricbase.Match.DTO.InningSummary;
import uk.org.cricbase.Match.DTO.MatchSummary;
import uk.org.cricbase.Match.DTO.TeamSummary;
import uk.org.cricbase.Match.Models.Delivery;
import uk.org.cricbase.Match.Models.FallOfWicket;
import uk.org.cricbase.Match.Models.Inning;
import uk.org.cricbase.Match.Models.Match;
import uk.org.cricbase.Match.Models.Over;
import uk.org.cricbase.Match.Models.Wicket;
import uk.org.cricbase.Match.Models.WicketFielder;
import uk.org.cricbase.Player.Player;
import uk.org.cricbase.Team.Team;
import uk.org.cricbase.Tournament.TournamentEditionSummary;


/**
 *
 */
@Mapper
public interface MatchMapper {
    @Results(id = "matchSummaryResult", value = {
        @Result(property = "id", column = "id", id = true),
        @Result(property = "season", column = "season"),
        @Result(property = "format", column = "match_format"),
        @Result(property = "teamType", column = "team_type"),
        @Result(property = "matchNumber", column = "match_number"),
        @Result(property = "overs", column = "overs"),
		@Result(property = "date", column = "date"),
		@Result(property = "ballsPerOver", column = "balls_per_over"),
        @Result(property = "ground.id", column = "ground_id"),
        @Result(property = "ground.name", column = "ground_name"),
        @Result(property = "ground.city", column = "ground_city"),
		@Result(property = "tournament.id", column = "tournament_id"),
		@Result(property = "tournament.name", column = "tournament_name"),
		@Result(property = "tournament.start", column = "tournament_start"),
		@Result(property = "tournament.end", column = "tournament_end"),
		@Result(property = "tournament.edition", column = "tournament_edition_number"),
		@Result(property = "result.type", column = "result_type"),
		@Result(property = "result.winner", column = "winner_name"),
		@Result(property = "result.runsMargin", column = "runs_wm"),
		@Result(property = "result.inningsMargin", column = "innings_wm"),
		@Result(property = "result.wicketsMargin", column = "wickets_wm"),
		@Result(property = "potm.id", column = "potm_id"),
		@Result(property = "potm.name", column = "potm_name"),
		@Result(property = "potm.nickname", column = "potm_nickname"),
		@Result(property = "toss.winner", column = "toss_winner_name"),
		@Result(property = "toss.decision", column = "toss_decision"),
        @Result(property = "innings", column = "id", many=@Many(select = "uk.org.cricbase.Match.MatchMapper.findInningSummariesByMatchId"))
    })
    @Select("""
            SELECT
                m.id,
                m.season,
                m.match_format,
                m.gender,
                m.match_number,
                m.overs,
            	m.date,
				m.team_type,
				m.toss_decision,
				m.balls_per_over,
                ground_id,
                g.name AS ground_name,
                g.city AS ground_city,
				m.tournament_id,
				t.name AS tournament_name,
				lower(t.dates) AS tournament_start,
				upper(t.dates) AS tournament_end,
				t.edition AS tournament_edition_number,
				m.result_type,
				m.runs_wm,
				m.innings_wm,
				m.wickets_wm,
				w.name AS winner_name,
				p.id AS potm_id,
				p.name AS potm_name,
				p.nickname AS potm_nickname,
				tw.name AS toss_winner_name
            FROM matches m 
			LEFT JOIN grounds g ON m.ground_id = g.id
			LEFT JOIN tournament_editions t ON m.tournament_id = t.id 
			LEFT JOIN players p ON m.player_of_the_match_id = p.id
			LEFT JOIN teams w ON m.winner = w.id
			LEFT JOIN teams tw ON m.toss_winner = tw.id 
            WHERE m.id = #{id}
            """)
    MatchSummary findMatchSummaryById(long id);
   
	@ResultMap("matchSummaryResult")
	@Select("""
            SELECT
                m.id,
                m.season,
                m.match_format,
                m.gender,
                m.match_number,
                m.overs,
            	m.date,
				m.team_type,
				m.toss_decision,
				m.balls_per_over,
                ground_id,
                g.name AS ground_name,
                g.city AS ground_city,
				m.tournament_id,
				t.name AS tournament_name,
				lower(t.dates) AS tournament_start,
				upper(t.dates) AS tournament_end,
				t.edition AS tournament_edition_number,
				m.result_type,
				m.runs_wm,
				m.innings_wm,
				m.wickets_wm,
				w.name AS winner_name, 
				p.id AS potm_id,
				p.name AS potm_name,
				p.nickname AS potm_nickname,
				tw.name AS toss_winner_name
            FROM matches m 
			LEFT JOIN grounds g ON m.ground_id = g.id
			LEFT JOIN tournament_editions t ON m.tournament_id = t.id 
			LEFT JOIN players p ON m.player_of_the_match_id = p.id
			LEFT JOIN teams w ON m.winner = w.id
			LEFT JOIN teams tw ON m.toss_winner = tw.id 
            WHERE m.tournament_id = #{id}
			ORDER BY date, match_number;
            """)
   	List<MatchSummary> findMatchSummariesByTournamentEditionId(long id); 

    @Results(id = "inningSummaryResult", value = {
        @Result(property = "teamName", column = "name"),
        @Result(property = "runs", column = "total_runs"),
        @Result(property = "wickets", column = "wickets_taken")
    })
    @Select("""
            SELECT
                teams.name,
                innings.total_runs,
                innings.wickets_taken
            FROM innings
            JOIN teams ON innings.batting_team_id = teams.id
            WHERE innings.match_id = #{matchId}
			ORDER BY inning_number 
            """)
    List<InningSummary> findInningSummariesByMatchId(long matchId);
    
    @Results(id = "detailedMatchSummary", value = {
        @Result(property = "matchSummary", column = "id", one=@One(select = "uk.org.cricbase.Match.MatchMapper.findMatchSummaryById")),
        @Result(property = "innings", column = "id", many=@Many(select = "uk.org.cricbase.Match.MatchMapper.findDetailedInningSummaryByMatchId")),
        @Result(property = "teams", column = "id", many=@Many(select = "uk.org.cricbase.Match.MatchMapper.findTeamSummariesByMatchId"))
    })
    @Select("""
            SELECT id
            FROM matches
            WHERE id = #{id}
            """)
    DetailedMatchSummary findDetailedMatchSummaryById(long id);
    
    @Results(id = "detailedInningSummary", value = {
        @Result(property = "id", column = "id"),
		@Result(property = "battingTeam", column = "batting_team_name"),
		@Result(property = "bowlingTeam", column = "bowling_team_name"),
        @Result(property = "total", column = "total_runs"),
        @Result(property = "wickets", column = "wickets_taken"),
        @Result(property = "runs", column = "runs"),
        @Result(property = "byes", column = "byes"),
        @Result(property = "legbyes", column = "leg_byes"),
        @Result(property = "wides", column = "wides"),
        @Result(property = "noballs", column = "no_balls"),
        @Result(property = "penaltyRuns", column = "penaltyRuns"),
        @Result(property = "battingScorecard", column = "id", many=@Many(select = "uk.org.cricbase.BattingPerformance.BattingPerformanceMapper.findBattingPerformancesByInningId")),
        @Result(property = "bowlingScorecard", column = "id", many=@Many(select = "uk.org.cricbase.BowlingPerformance.BowlingPerformanceMapper.findBowlingPerformancesByInningId")),
        @Result(property = "fallOfWickets", column = "id", many=@Many(select = "uk.org.cricbase.Match.FallOfWicketMapper.findFallOfWicketSummariesByInningId"))
    })
    @Select("""
            SELECT
            i.id AS id,
			batting.name AS batting_team_name,
			bowling.name AS bowling_team_name,
            total_runs,
            runs,
            wickets_taken,
            byes,
            leg_byes,
            wides,
            no_balls,
            penalty_runs
            FROM innings i
			JOIN teams batting ON batting.id = i.batting_team_id
			JOIN teams bowling ON bowling.id = i.bowling_team_id
            WHERE i.match_id = #{matchId}
			ORDER BY inning_number
            """)
    List<DetailedInningSummary> findDetailedInningSummaryByMatchId(long matchId);
    
    @Results(id = "teamSummary", value = {
		@Result(property = "id", column = "id"),
        @Result(property = "name", column = "name"),
        @Result(property = "players", column = "id", many=@Many(select = "uk.org.cricbase.Player.PlayerMapper.findPlayersByTeamId"))
    })
    @Select("""
            SELECT 
            name,
            id
            FROM teams
            WHERE match_id = #{matchId}
            """)
    List<TeamSummary> findTeamSummariesByMatchId(long matchId);
    
    @Insert("""
            INSERT INTO matches
            (balls_per_over, gender, match_number, match_type_number, match_format, overs, season, team_type, ground_id, player_of_the_match_id, result_type, type, date, tournament_id) 
            VALUES
            (#{ballsPerOver}, #{gender}, #{matchNumber}, #{matchTypeNumber}, #{matchFormat}::match_format, #{overs}, #{season}, #{teamType}::team_type, #{ground.id}, #{playerOfTheMatch.id}, #{resultType}::result_type, #{matchType}::match_type, #{date}, #{tournament.id}) 
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertMatch(Match match);

    @Update("""
        UPDATE matches
        SET
            ground_id = #{ground.id}
        WHERE id = #{id}
        """)
    void updateGround(Match match);
    
    @Update("""
        UPDATE matches
        SET
            player_of_the_match_id = #{playerOfTheMatch.id}
        WHERE id = #{id}
            """)
    void updatePlayerOfTheMatch(Match match);

    @Delete("DELETE FROM users WHERE id=#{id}")
    void delete(int id);
    
    @Insert("""
            INSERT INTO Innings
            (match_id, byes, leg_byes, no_balls, penalty_runs, runs, wickets_taken, wides, batting_team_id, bowling_team_id, total_runs, inning_number, target)
            VALUES
            (#{match.id}, #{byes}, #{legbyes}, #{noballs}, #{penaltyRuns}, #{runs}, #{wicketsTaken}, #{wides}, #{battingTeam.id}, #{bowlingTeam.id}, #{totalRuns}, #{inningNumber}, #{target})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertInning(Inning inning);
    
    @Insert("""
            INSERT INTO batting_performances
            (balls_faced, batting_position, fours, runs, sixes, inning_id, batter_id, is_dismissed)
            VALUES
            (#{ballsFaced}, #{battingPosition}, #{fours},#{runs} , #{sixes}, #{inning.id}, #{batter.id}, #{dismissed})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertBattingPerformance(BattingPerformance battingPerformance);
    
    @Insert("""
            INSERT INTO bowling_performances
            (balls_bowled, bowling_position, byes, dots, fours_conceded, leg_byes, maidens, no_balls, runs_conceded, sixes_conceded, wicket_count, wides, inning_id, bowler_id)
            VALUES
            (#{ballsBowled}, #{bowlingPosition}, #{byes}, #{dots}, #{foursConceded}, #{legbyes}, #{maidens}, #{noballs}, #{runsConceded}, #{sixesConceded}, #{wicketCount}, #{wides}, #{inning.id}, #{bowler.id})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertBowlingPerformance(BowlingPerformance bowlingPerformance);
    
    @Insert("""
            INSERT INTO fall_of_wickets
            (total, delivery, wicket, inning_id, batter_id)
            VALUES
            (#{currentTotal},#{delivery}, #{wicket}, #{inning.id}, #{batterOut.id}) 
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertFallOfWicket(FallOfWicket fallOfWicket);
    
    
    @Insert("""
            INSERT INTO overs
            (byes, leg_byes, no_balls, over, penalty_runs, runs, wides, inning_id)
            VALUES
            (#{byes}, #{legbyes}, #{noballs}, #{over}, #{penaltyRuns}, #{runs}, #{wides}, #{inning.id})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertOver(Over over);
    
    @Insert("""
            INSERT INTO wickets
            (dismissal_type, batting_performance_id, bowling_performance_id, bowler_id, batter_id)
            VALUES
            (#{dismissalType}, #{battingPerformance.id}, #{bowlingPerformance.id}, #{bowler.id}, #{batter.id})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id") 
	void insertWicket(Wicket wicket); 
  
	@Insert("""
		INSERT INTO wicket_fielders
		(player_id, ordinal, is_wicketkeeper, is_substitute, wicket_id)
		VALUES
		(#{f.fielder.id}, #{f.ordinal}, #{f.isWicketkeeper}, #{f.isSubstitute}, #{w})
	""")
	void insertFielder(@Param("f") WicketFielder fielder, @Param("w") long wicket_id);

    @Insert("""
            INSERT INTO deliveries
            (byes, leg_byes, no_balls, penalty_runs, runs, total_delivery_count, wides, batting_performance_id, bowling_performance_id, over_id, wicket_id, bowler_id, batter_id, non_striker_id, delivery_count, non_striker_batting_performance_id, total, wickets)
            VALUES
            (#{byes}, #{legbyes}, #{noballs}, #{penaltyRuns}, #{runs}, #{totalDeliveryCount}, #{wides}, #{battingPerformance.id}, #{bowlingPerformance.id}, #{over.id}, #{wicket.id}, #{bowler.id}, #{batter.id}, #{nonStriker.id}, #{deliveryCount}, #{nonStrikerBattingPerformance.id}, #{total}, #{wicketsTaken} )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertDelivery(Delivery delivery);
    
    @Insert("""
            INSERT INTO teams
            (name, match_id, roster_id)
            VALUES
            (#{name}, #{match.id}, #{roster.id})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertTeam(Team team);
    
    @Select("""
            SELECT 
            id
            FROM teams
            WHERE match_id = #{matchId} AND name = #{name}
            """)
    long findTeamIdByInfo(long matchId, String name);
    
    @Insert("""
            INSERT INTO players_teams
            (player_id, team_id)
            VALUES
            (#{player.id}, #{team.id})
            """)
    void insertPlayerTeam(Player player, Team team);
    
    @Update("""
            UPDATE matches
                SET 
                    toss_decision = #{tossDecision}::toss_decision,
                    toss_winner = #{tossWinner.id}
                WHERE id = #{id}
            """)
    void updateToss(Match match);
    
    @Update("""
            UPDATE matches
                SET 
                    winner = #{winner.id},
                    runs_wm = #{runsMargin},
                    innings_wm = #{inningsMargin},
                    wickets_wm = #{wicketsMargin}
                WHERE id = #{id}
            """)
    void updateWin(Match match);
    
    @Update("""
            UPDATE matches
                SET
                    result_type = #{resultType}::result_type
                WHERE id = #{id}
            """)
    void updateResultType(Match match);

    @Update("""
            UPDATE matches
                SET
                    type = #{matchType}::match_type
            WHERE id = #{id}
            """)
    void updateMatchType(Match match);
    
    @Update("""
            UPDATE matches
                SET
                    date = #{date}
                WHERE id = #{id}
            """)
    void updateDate(Match match);

	@Select("""
			SELECT 
				date
			FROM matches
			WHERE tournament_id = #{tId}
			ORDER BY date ASC
			LIMIT 1
	""")
    LocalDate getDateOfFirstMatchByTournamentEditionId(@Param("tId") long tournamentEditionId);
	
	@Select("""
			SELECT 
				date
			FROM matches
			WHERE tournament_id = #{tId}
			ORDER BY date DESC
			LIMIT 1
	""")
    LocalDate getDateOfLastMatchByTournamentEditionId(@Param("tId") long tournamentEditionId);
	
	@Results(id = "matchForPointAllocation", value = {
        @Result(property = "id", column = "id"),
		@Result(property = "resultType", column = "result_type"),
		@Result(property = "teamOne.id", column = "team_one_id"),
		@Result(property = "teamTwo.id", column = "team_two_id"),
		@Result(property = "winner.id", column = "winner")
	})
	@Select("""
		SELECT 
			m.id AS id,
			result_type,
			t1.id AS team_one_id,
			t2.id AS team_two_id,
			winner
		FROM matches m
		JOIN teams t1 ON t1.match_id = m.id
    	JOIN teams t2 ON t2.match_id = m.id
        	AND t1.id < t2.id
    	WHERE m.id = #{mId}
	""")
    Match findMatchById(@Param("mId") long matchId);

	@Select("""
		SELECT id
		FROM matches
		WHERE tournament_id = #{tId}
		AND type = 'GROUP_STAGE'
	""")
    List<Long> findGroupStageMatchIdsByTournamentEditionId(@Param("tId") long tournamentEditionId);

	@Select("""
		SELECT 
			te.id, 
			lower(te.dates) AS start,
			upper(te.dates) AS end,
			te.name,
			te.edition,
			te.season
		FROM matches m
		JOIN tournament_editions te ON m.tournament_id = te.id
		GROUP BY te.id
		HAVING COUNT(DISTINCT m.match_number) FILTER (WHERE m.match_number > 0) 
		!= MAX(m.match_number) FILTER (WHERE m.match_number > 0)
   		AND MIN(m.match_number) FILTER (WHERE m.match_number > 0) = 1;
	""")
    List<TournamentEditionSummary> findTournamentsWithMissingMatches();

	@Select("""
		SELECT
			match_number
		FROM matches
		WHERE tournament_id = #{tId}
		AND match_number > 0
		ORDER BY match_number
	""")
    List<Integer> getMatchNumbersByTournamentEditionId(@Param("tId") long id);

	@Select("""
		SELECT EXISTS (
			SELECT 1 
			FROM matches 
			WHERE match_type_number = #{mTN}
		)
	""")
    boolean doesMatchExist(@Param("mTN") int matchTypeNumber);
}
