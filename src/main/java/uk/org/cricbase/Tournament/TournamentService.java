package uk.org.cricbase.Tournament;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.management.AttributeNotFoundException;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import uk.org.cricbase.Match.MatchService;
import uk.org.cricbase.Roster.Roster;
import uk.org.cricbase.Roster.RosterMapper;
import uk.org.cricbase.Statistics.StatLineService;
import uk.org.cricbase.Tournament.Points.PointsService;

/**
 *
 * 
 */
@Service
public class TournamentService {
    private final TournamentMapper tournamentMapper;
    private final MatchService matchService;
	private final RosterMapper rosterMapper;
	private final StatLineService statLineService;
	private final PointsService pointsService;

	private ArrayList<Tournament> activeTournaments;

	public TournamentService(TournamentMapper tournamentMapper, 
			MatchService matchService, 
			RosterMapper rosterMapper, 
			StatLineService statLineService, 
			PointsService pointsService) {

		this.tournamentMapper = tournamentMapper;
		this.matchService = matchService;
		this.rosterMapper = rosterMapper;
		this.statLineService = statLineService;
		this.pointsService = pointsService;
		this.activeTournaments = new ArrayList<>();
	}

	public Tournament findTournamentForNewMatch(String name, String season, String gender) {
		System.out.println("Checking Tournaments...");
		for(Tournament t : activeTournaments) {
			System.out.println("Tournament: " + t.getName());
			System.out.println("Name Provided: " + name);
			if(
					t.getName().equals(name) &&
					t.getGender().equals(gender)
			) {
				return t;
			}
		}
		return null;
	}

	public Optional<TournamentEdition> findTournamentEditionInTournament(Tournament t, String season) {
		for(TournamentEdition te : t.getEditions()) {
			if(te.getSeason().equals(season)) {
				return Optional.of(te);
			}
		}
		return Optional.empty();	
	}

    public Tournament createTournament(TournamentCreateRequest request) {
        Tournament tournament = new Tournament(request);
		System.out.println(tournament.getGender());
        
        try {
            this.tournamentMapper.insertTournament(tournament);
            for(TournamentEdition edition : tournament.getEditions()) {
                this.tournamentMapper.insertEdition(edition, tournament.getId());
				for(Roster r : edition.getRosters()) {
					r.setTournament(edition);
					this.rosterMapper.insertRoster(r);
				}
            }
        } catch(DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "tournament already exists");
        }
		System.out.println("Adding tournament to active list");
		this.activeTournaments.add(tournament);		

		this.matchService.addNewMatchFolder("src/main/resources/" + request.folderName(), this);
		
		this.activeTournaments.remove(tournament);

		for(TournamentEdition te : tournament.getEditions()) {
			this.updateTournamentEditionDate(te.getId());
			this.statLineService.calculateStatlines(te.getId());
		}
        return tournament;
    }

	public String findTournamentNameById(Long tournamentId) {
		return this.tournamentMapper.findTournamentNameById(tournamentId.longValue());
	}
    
    public TournamentEdition createTournamentEdition(TournamentEditionCreateRequest request) {
        TournamentEdition tournament = new TournamentEdition(request);
		return this.createTournamentEdition(tournament);
    }

    public TournamentEdition createTournamentEdition(TournamentEdition tournament) {
		if(tournament.getTournamentId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request");
		}
		if(tournament.getName() == null) {
			tournament.setName(this.findTournamentNameById(tournament.getTournamentId()));
		}
		
		try {
			this.tournamentMapper.insertEdition(tournament, tournament.getTournamentId());
		} catch (DuplicateKeyException e) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "edition already exists");
		}
		return tournament;
    }
	public List<TournamentEdition> findTournamentEditionsById(long tournamentId) {
		return this.tournamentMapper.findTournamentEditionsByTournamentId(tournamentId);
	}

	public void addMatches(Long tournamentId, String folderName) {
		List<TournamentEdition> editions = this.findTournamentEditionsById(tournamentId);
		if(editions.size() == 0){
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot find tournament editions");
		}
		this.matchService.addNewMatchFolder(folderName, null);
	}

	public Optional<TournamentEdition> findTournamentEditionById(long id) {
		return Optional.of(this.tournamentMapper.findTournamentEditionById(id));
	}

	public Optional<TournamentSummary> getTournamentSummaryById(long tournamentId) {
		return Optional.of(this.tournamentMapper.findTournamentSummaryById(tournamentId));
	}

	public Optional<DetailedTournamentEditionSummary> getTournamentEditionSummary(long tournamentId) {
		return Optional.of(this.tournamentMapper.findDetailedTournamentEditionSummary(tournamentId));
	}
	
	public void updateTournamentEditionDate(long tournamentEditionId) {
		LocalDate start = this.matchService.getDateOfFirstMatchByTournamentEditionId(tournamentEditionId);
		LocalDate end = this.matchService.getDateOfLastMatchByTournamentEditionId(tournamentEditionId);
		
		if(start != null && end != null) {
			System.out.println("inserting dates");
			this.tournamentMapper.updateTournamentEditionDates(tournamentEditionId, start, end);
		}
	}

	public void updateTournamentDates(long tournamentId) {
		List<TournamentEdition> tournamentEditions = this.tournamentMapper.findTournamentEditionsByTournamentId(tournamentId);	
		for(TournamentEdition te : tournamentEditions) {
			System.out.println("updating tournament");
			this.updateTournamentEditionDate(te.getId());
		}
	}

    public List<TournamentSummary> getAllTournamentSummaries() {
    	return this.tournamentMapper.findAllTournamentSummaries();
	}
	
	public void updateTournamentEditionPoints(long tournamentEditionId) {
		try {
			this.pointsService.calculatePointsForTournamentEdition(tournamentEditionId);
		} catch (AttributeNotFoundException e) {
			//
		}
	}

    public void updateAllPoints() {
		List<Long> tournamentEditionIds = this.tournamentMapper.findAllTournamentEditionIds();
		for (Long id : tournamentEditionIds) {
			updateTournamentEditionPoints(id);
		}
	}


}
