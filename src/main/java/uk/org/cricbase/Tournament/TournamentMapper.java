package uk.org.cricbase.Tournament;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 *
 * 
 */
@Mapper
public interface TournamentMapper {
    @Insert("""
            INSERT INTO tournaments
                (name, gender)
            VALUES 
                (#{name}, #{gender}::gender)
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertTournament(Tournament t);
    
    @Insert("""
            INSERT INTO tournament_editions
                (name, dates, tournament_id, edition, season, match_format, type, team_type)
            VALUES
                (#{e.name}, daterange(#{e.start}::date, #{e.end}::date, '[)') , #{t}, #{e.edition}, #{e.season}, #{e.format}::match_format, #{e.type}::tournament_type, #{e.teamType}::team_type)
            
            """)
    @Options(useGeneratedKeys = true, keyProperty = "e.id")
    void insertEdition(@Param("e") TournamentEdition e, @Param("t") long t);

	@Select("""
		SELECT 
			name
		FROM
			tournaments
		WHERE id = #{id}
	""")
	String findTournamentNameById(long id);

	@Results(id = "tournamentEdition", value = {
    	@Result(property = "id", column = "id", id = true),
    	@Result(property = "name", column = "name"),
    	@Result(property = "edition", column = "edition"),
    	@Result(property = "start", column = "start"),
    	@Result(property = "end", column = "end"),
    	@Result(property = "tournamentId", column = "tournament_id"),
		@Result(property = "rosters", column = "id", many=@Many(select = "uk.org.cricbase.Roster.RosterMapper.findRostersByTournamentEditionId"))
	})
	@Select("""
    	SELECT
        	id,
        	name,
        	edition,
        	lower(dates) AS start,
        	upper(dates) AS end,
        	tournament_id,
			season
    	FROM tournament_editions
    	WHERE tournament_id = #{id}
		ORDER BY start
    """)
	List<TournamentEdition> findTournamentEditionsByTournamentId(long id);

	@Select("""
		SELECT 
			id, 
			lower(dates) AS start,
			upper(dates) AS end,
			name,
			edition,
			season
		FROM 
			tournament_editions
		WHERE tournament_id = #{id}
		ORDER BY start
	""")
	List<TournamentEditionSummary> findTournamentEditionSummariesByTournamentId(long id);
	
	@Results(id = "tournamentSummaryResult", value = {
		@Result(property = "id", column = "id", id = true),
        @Result(property = "name", column = "name"),
		@Result(property = "editions", column = "id", many=@Many(select = "uk.org.cricbase.Tournament.TournamentMapper.findTournamentEditionSummariesByTournamentId"))
	})
	@Select("""
		SELECT 
			id,
			name
		FROM
			tournaments
		WHERE id = #{id}
	""")
	TournamentSummary findTournamentSummaryById(long id);
	
	@Results(id = "detailedTournamentEditionSummary", value = {
		@Result(property = "id", column = "id", id = true),
		@Result(property = "name", column = "name"),
		@Result(property = "start", column = "start"),
		@Result(property = "end", column = "end"),
		@Result(property = "edition", column = "edition"),
		@Result(property = "tournamentId", column = "tournament_id"),
		@Result(property = "season", column = "season"),
		@Result(property = "matches", column = "id", many=@Many(select = "uk.org.cricbase.Match.MatchMapper.findMatchSummariesByTournamentEditionId")),
		@Result(property = "pointsTable", column = "id", many=@Many(select = "uk.org.cricbase.Roster.RosterMapper.findPointsTableByTournamentEditionId"))
	})
	@Select("""
		SELECT
			id,
			name,
			lower(dates) AS start,
			upper(dates) AS end,
			edition,
			tournament_id,
			season
		FROM tournament_editions
		WHERE id= #{id}
	""")
	DetailedTournamentEditionSummary findDetailedTournamentEditionSummary(long id);

	@ResultMap("tournamentEdition")
	@Select("""
    	SELECT
        	id,
        	name,
        	edition,
        	lower(dates) AS start,
        	upper(dates) AS end,
        	tournament_id,
			season
    	FROM tournament_editions
    	WHERE id = #{id}
    """)
    TournamentEdition findTournamentEditionById(long id);

	@Update("""
		UPDATE tournament_editions
			SET 
				dates = daterange(#{start}::date, #{end}::date, '[]')
			WHERE id = #{tId}
	""")
    void updateTournamentEditionDates(@Param("tId") long TournamentEditionId, @Param("start") LocalDate start, @Param("end") LocalDate end);

	@ResultMap("tournamentSummaryResult")
	@Select("""
		SELECT 
			id,
			name
		FROM tournaments
	""")
    List<TournamentSummary> findAllTournamentSummaries();

	@Select("""
		SELECT id
		FROM tournament_editions
	""")
    List<Long> findAllTournamentEditionIds();

	@Results(id = "tournament", value = {
		@Result(property = "id", column = "id"),
		@Result(property = "name", column = "name"),
		@Result(property = "gender", column = "gender"),
		@Result(property = "editions", column = "id", many=@Many(select = "uk.org.cricbase.Tournament.TournamentMapper.findTournamentEditionsByTournamentId"))
	})
	@Select("""
		SELECT
			id,
			name,
			gender
		FROM 
			tournaments
		WHERE id = #{tId} 
	""")
    Optional<Tournament> findTournamentById(@Param("tId") long tournamentId);

	@Select("""
		SELECT	
			id,
			name,
			gender
		FROM tournaments
	""")
	@ResultMap("tournament")
    List<Tournament> findAllTournaments();
}
