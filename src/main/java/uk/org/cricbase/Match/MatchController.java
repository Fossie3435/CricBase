package uk.org.cricbase.Match;

import java.io.File;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import uk.org.cricbase.Match.DTO.AbandonedMatchCreateRequest;
import uk.org.cricbase.Match.DTO.DetailedMatchSummary;
import uk.org.cricbase.Match.DTO.MissingMatch;

/**
 *
 */
@RestController
@RequestMapping ("/matches")
public class MatchController {
    @Autowired
    private MatchService matchService;

	@GetMapping("/missing")
	public ResponseEntity<List<MissingMatch>> getMissingMatches() {
		return ResponseEntity.ok(matchService.getMissingMatches());
	}
          
    @GetMapping ("/{id}")
    public  ResponseEntity<DetailedMatchSummary> getMatchById(@PathVariable("id") Long id) {
        return matchService.getMatchById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/test")
    public ResponseEntity<Void> testMatch() {
        long matchId = 1322356;
        matchService.addNewMatch(new File("src/main/resources/test/" + matchId + ".json"), null );

        return ResponseEntity.accepted().build();
    }
    
    @GetMapping("/testfolder")
    public ResponseEntity<Void> testMatchFolder() {
        //String folderName = "hnd_json";
		String folderName = "test";
        matchService.addNewMatchFolder("src/main/resources/" + folderName, null);
        return ResponseEntity.accepted().build();
    }

	@PostMapping("/abandoned")
	public ResponseEntity<Void> addAbandonedMatch(@RequestBody AbandonedMatchCreateRequest request) {
		matchService.createAbandonedMatch(request);
		return ResponseEntity.ok().build();
	}
    
}
