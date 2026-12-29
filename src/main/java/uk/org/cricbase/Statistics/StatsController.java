package uk.org.cricbase.Statistics;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import uk.org.cricbase.Match.Models.MatchFormat;
import uk.org.cricbase.Match.Models.TeamType;
import uk.org.cricbase.Statistics.DTO.BattingLeaderboardEntry;
import uk.org.cricbase.Statistics.DTO.BowlingLeaderboardEntry;
import uk.org.cricbase.Statistics.DTO.CareerSummary;
import uk.org.cricbase.Statistics.DTO.StatLeaderboard;

@RestController
@RequestMapping("/stats")
public class StatsController {
	@Autowired
	private StatLineService statlineService;
	
	public StatsController() {}

	@GetMapping("/tournament")
	public void updateStatlinesForTournamentEdition(@RequestParam long id) {
		this.statlineService.calculateStatlines(id);
	}
	
	@GetMapping("/players/{playerId}")
	public ResponseEntity<CareerSummary> getCareerStats(@PathVariable String playerId, @RequestParam(required = false) MatchFormat matchFormat, @RequestParam(required = false) TeamType teamType) { 
		if (matchFormat == null || teamType == null) {
			return ResponseEntity.badRequest().build();
		}
		return ResponseEntity.ok(this.statlineService.getCareerStats(playerId, matchFormat, teamType));
	}	

	@GetMapping("/editions/{editionId}/leaders")
	public ResponseEntity<List<StatLeaderboard>> getTournamentEditionStatLeaderboards(@PathVariable long editionId) {
		return ResponseEntity.ok(this.statlineService.getStatLeadersForTournamentEdition(editionId));
	}

	@GetMapping("/editions/{editionId}/leaderboards/batting")
	public ResponseEntity<List<BattingLeaderboardEntry>> getTournamentEditionBattingStats(@PathVariable long editionId) {
		return ResponseEntity.ok(this.statlineService.getQualifiedBattingStatLinesForTournamentEdition(editionId));
	}

	@GetMapping("/editions/{editionId}/leaderboards/bowling")
	public ResponseEntity<List<BowlingLeaderboardEntry>> getTournamentEditionBowlingStats(@PathVariable long editionId) {
		return ResponseEntity.ok(this.statlineService.getQualifiedBowlingStatLinesForTournamentEdition(editionId));
	}

	@GetMapping("/tournaments/{tournamentId}/leaders")
	public ResponseEntity<List<StatLeaderboard>> getTournamentStatLeaderboards(@PathVariable long tournamentId) {
		return ResponseEntity.ok(this.statlineService.getStatLeadersForTournament(tournamentId));
	}

	@GetMapping("/tournaments/{tournamentId}/leaderboards/batting")
	public ResponseEntity<List<BattingLeaderboardEntry>> getTournamentBattingStats(@PathVariable long tournamentId) {
		return ResponseEntity.ok(this.statlineService.getQualifiedBattingStatLinesForTournament(tournamentId));
	}	

	@GetMapping("/tournaments/{tournamentId}/leaderboards/bowling")
	public ResponseEntity<List<BowlingLeaderboardEntry>> getTournamentBowlingStats(@PathVariable long tournamentId) {
		return ResponseEntity.ok(this.statlineService.getQualifiedBowlingStatLinesForTournament(tournamentId));
	}

	@GetMapping("/test2")
	public ResponseEntity<Void> test2() {
		this.statlineService.calculateStatlinesForPlayer(37l, "e087956b");
		return ResponseEntity.ok().build();
	}
}
