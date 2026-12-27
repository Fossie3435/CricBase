package uk.org.cricbase.Tournament;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 *
 */
@RestController
@RequestMapping ("/tournaments")
public class TournamentController {
    @Autowired
    private TournamentService tournamentService;
    
    @PostMapping
    public ResponseEntity<Void> addNewTournament(@RequestBody TournamentCreateRequest request) {
        this.tournamentService.createTournament(request);
        return ResponseEntity.ok().build();
        
    }
    
    @PostMapping("/edition")
    public ResponseEntity<Void> addNewEdition(@RequestBody TournamentEditionCreateRequest request) {
        TournamentEdition te = this.tournamentService.createTournamentEdition(request);
		this.tournamentService.addMatchesToEdition(te, "test");
        return ResponseEntity.ok().build();
    }

	@GetMapping("/{tournamentId}/update")
	public ResponseEntity<Void> updateTournamentEdition(@PathVariable long tournamentId) {
		Tournament t = this.tournamentService.findTournamentById(tournamentId).orElse(null);
		if(t != null) {
			this.tournamentService.updateTournamentEditionsInTournament(t);
		}
		return ResponseEntity.ok().build();
	}



	@PostMapping("/edition/alias")
	public ResponseEntity<Void> addEditionAlias(@RequestBody TournamentEditionAlias request) {
		this.tournamentService.addMatchesThroughAlias(request);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/{tournamentId}/matches")
	public ResponseEntity<Void> addNewGroup(@PathVariable Long tournamentId) {
		System.out.println("src/main/resources/" + "hnd_json");
		String folderName = "hnd_json";
		this.tournamentService.addMatches(tournamentId, "src/main/resources/" + folderName);
		return ResponseEntity.ok().build();
	}

	@GetMapping("/{tournamentId}")
	public ResponseEntity<TournamentSummary> getTournamentById(@PathVariable long tournamentId) {
		return tournamentService.getTournamentSummaryById(tournamentId)
			.map(ResponseEntity::ok)
			.orElse(ResponseEntity.notFound().build());
	}

	@GetMapping("/edition/{tournamentEditionId}")
	public ResponseEntity<DetailedTournamentEditionSummary> getDetailedTournamentEditionSummary(@PathVariable long tournamentEditionId) {
		return tournamentService.getTournamentEditionSummary(tournamentEditionId)
			.map(ResponseEntity::ok)
			.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping("/edition/{tournamentEditionId}")
	public ResponseEntity<Void> addMatchToTournamentEdition(@PathVariable long tournamentEditionId, @RequestBody String matchPath) {
		this.tournamentService.addMatchToEdition(tournamentEditionId, matchPath);
		return ResponseEntity.ok().build();
	}
	
	@GetMapping("/updatedates")
	public ResponseEntity<Void> updateDates() {
		System.out.println("test");
		this.tournamentService.updateTournamentDates(1);
		this.tournamentService.updateTournamentDates(4);
		return ResponseEntity.ok().build();
	}

	@GetMapping("")
	public ResponseEntity<List<TournamentSummary>> getAllTournamentSummaries() {
		return ResponseEntity.ok(tournamentService.getAllTournamentSummaries());	
	}

	@GetMapping("/edition/{tournamentEditionId}/updatepoints")
	public ResponseEntity<Void> updatePointsForTournamentEdition(@PathVariable long tournamentEditionId) {
		tournamentService.updateTournamentEditionPoints(tournamentEditionId);
		return ResponseEntity.ok().build();
	}

	@GetMapping("/updatepoints")
	public ResponseEntity<Void> updateAllPoints() {
		tournamentService.updateAllPoints();
		return ResponseEntity.ok().build();
	}

	@GetMapping("/updatestats")
	public ResponseEntity<Void> updateAllStats() {
		this.tournamentService.updateRosters();
		this.tournamentService.updateAllStats();
		return ResponseEntity.ok().build();
	}

	@GetMapping("/fill")
	public ResponseEntity<Void> fillMatches() {
		this.tournamentService.addAdditionalGames();
		this.tournamentService.addExtraAliases();
		//this.tournamentService.addMatchesToExistingTournaments();
		return ResponseEntity.ok().build();
	}
}
