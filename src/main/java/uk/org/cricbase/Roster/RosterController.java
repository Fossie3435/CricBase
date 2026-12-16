package uk.org.cricbase.Roster;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import uk.org.cricbase.Roster.DTO.PlayerRosterCreateRequest;
import uk.org.cricbase.Roster.DTO.RosterCreateRequest;
import uk.org.cricbase.Roster.DTO.RosterSummary;
import uk.org.cricbase.Roster.DTO.RosterTournamentEditionEntry;

@RestController
@RequestMapping("/rosters")
public class RosterController {
	@Autowired
	private RosterService rosterService;
	
	@PostMapping("")
	public ResponseEntity<Void> addRoster(@RequestBody RosterCreateRequest request) {
		this.rosterService.addNewRoster(request);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/{rosterId}/players")
	public ResponseEntity<Void> addPlayers(@PathVariable("rosterId") long rosterId, @RequestBody List<PlayerRosterCreateRequest> request) {
		if(request.size() == 0) {
			return ResponseEntity.badRequest().build();
		}
		this.rosterService.addPlayersToRoster(rosterId, request);	
		return ResponseEntity.ok().build();
	}

	@GetMapping("/{rosterId}")
	public ResponseEntity<RosterSummary> getRosterById(@PathVariable("rosterId") long rosterId) {
		return ResponseEntity.ok(this.rosterService.getRosterById(rosterId));
	}

	@GetMapping("/getall")
	public ResponseEntity<List<RosterTournamentEditionEntry>> getAllRosters() {
		return ResponseEntity.ok(this.rosterService.getAllRosters());
	}

	@GetMapping("/test")
	public ResponseEntity<Void> test() {
		for(RosterTournamentEditionEntry tournamentEditionEntries: this.rosterService.getAllRosters()) {
			for(RosterSummary rosterSummary : tournamentEditionEntries.getRosterSummaries()) {
				this.rosterService.insertCappedPlayersOnRoster(rosterSummary.getId());
			}
		}
		return ResponseEntity.ok().build();
	}
}
