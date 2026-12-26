package uk.org.cricbase.Tournament;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import javax.management.AttributeNotFoundException;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import uk.org.cricbase.Match.MatchService;
import uk.org.cricbase.Roster.Roster;
import uk.org.cricbase.Roster.RosterService;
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
	private final RosterService rosterService;
	private final StatLineService statLineService;
	private final PointsService pointsService;

	private ArrayList<Tournament> activeTournaments;
	private HashMap<String, TournamentEditionAlias> aliasedTournaments;

	public TournamentService(TournamentMapper tournamentMapper, 
			MatchService matchService, 
			RosterService rosterService, 
			StatLineService statLineService, 
			PointsService pointsService) {

		this.tournamentMapper = tournamentMapper;
		this.matchService = matchService;
		this.rosterService = rosterService;
		this.statLineService = statLineService;
		this.pointsService = pointsService;
		this.activeTournaments = new ArrayList<>();
		this.aliasedTournaments = new HashMap<>();
	}

	public Tournament findTournamentForNewMatch(String name, String season, String gender) {
		Gender genderTwo;
		if(gender.equals("male")) {
			genderTwo = Gender.MALE;
		} else {
			genderTwo = Gender.FEMALE;
		}
		for(Tournament t : activeTournaments) {
			if(
					t.getName().equals(name) &&
					t.getGender().equals(genderTwo)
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
            	this.insertEdition(edition, tournament); 
            }
        } catch(DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "tournament already exists");
        }
		System.out.println("Adding tournament to active list");
		this.activeTournaments.add(tournament);		

		this.matchService.addNewMatchFolder("src/main/resources/" + request.folderName(), this);
		
		this.activeTournaments.remove(tournament);

		this.updateTournamentEditionsInTournament(tournament);
        return tournament;
    }
	
	public void updateTournamentEditionsInTournament(Tournament tournament) {
		for(TournamentEdition te : tournament.getEditions()) {
			updateTournamentEdition(te);	
		}
	}

	public void updateTournamentEdition(TournamentEdition te) {
		this.updateTournamentEditionDate(te.getId());
		this.statLineService.calculateStatlines(te.getId());		
		for (Roster roster: te.getRosters()) {
			rosterService.insertCappedPlayersOnRoster(roster.getId());
		}	
	}

	public void insertEdition(TournamentEdition edition, Tournament tournament) {
		this.tournamentMapper.insertEdition(edition, tournament.getId());
				for(Roster r : edition.getRosters()) {
					r.setTournament(edition);
					this.rosterService.insertRoster(r);
				}
	}

    public void addMatchesThroughAlias(TournamentEditionAlias request) {
		this.aliasedTournaments.put(request.alias(), request);	
		this.matchService.addNewMatchFolder("src/main/resources/" + request.folderName(), this);
		this.aliasedTournaments.remove(request.alias());

		for (TournamentEdition te: this.findTournamentEditionsById(request.tournamentId())) {
			this.updateTournamentEditionDate(te.getId());
			for (Roster roster: te.getRosters()) {
				this.rosterService.insertCappedPlayersOnRoster(roster.getId());
			}
			this.statLineService.calculateStatlines(te.getId());
		}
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
			Tournament t = this.findTournamentById(tournament.getTournamentId()).orElse(null);
			if(t != null) {
				this.insertEdition(tournament, t);
			}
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

    public TournamentEdition findTournamentEditionFromAliases(String tournamentString, String season, String gender, Integer matchNumber, String teamOne, String teamTwo) {
		TournamentEditionAlias teAlias = this.aliasedTournaments.get(tournamentString);

		if (teAlias == null) {
			System.out.println("No alias found");
			return null;
		}

		if (teAlias.matchNumberStart() != null) {
			if(matchNumber == null || teAlias.matchNumberStart() > matchNumber) {
				System.out.println("Match Number less than start");
				return null;
			}
		}
		if (teAlias.matchNumberEnd() != null) {
			if(matchNumber == null || teAlias.matchNumberEnd() < matchNumber) {
				return null;
			}
		}

		if (teAlias.requiredTeams().size() > 0) {
			boolean t1Found = false;
			boolean t2Found = false;
			System.out.println("Checking teams:");
			System.out.println(teamOne);
			System.out.println(teamTwo);
			System.out.println("Required: teams");
			for (String team: teAlias.requiredTeams()) {
				if (teamOne.equals(team)) {
					System.out.println("found team one");
					t1Found = true;
				}
				if (teamTwo.equals(team)) {
					System.out.println("found team two");
					t2Found = true;
				}
			}
			if (!(t1Found && t2Found)) {
				System.out.println("did not find both teams");
				return null;
			}
		}
		Tournament t = this.findTournamentById(teAlias.tournamentId()).orElse(null);
		if (t == null) {
			System.out.println("no tournament found using id: " + teAlias.tournamentId());
			return null;	
		}	
		Gender gender2 = Gender.FEMALE;
		if (gender.equals("male")) {
			System.out.println("male");
			gender2 = Gender.MALE;
		}
		if (!t.getGender().equals(gender2)) {
			System.out.println("gender did not match");
			return null;
		}
			
		return findTournamentEditionInTournament(t, season).orElse(null);
    }

	public Optional<Tournament> findTournamentById(long tournamentId) {
		return this.tournamentMapper.findTournamentById( tournamentId);
	}
	
	public void addMatchesToEdition(TournamentEdition te, String folderName) {
		Tournament t = this.findTournamentById(te.getTournamentId()).orElse(null);
		if (t != null) {
			var temp = t.getEditions();
			t.setEditions(List.of(te));
			this.activeTournaments.add(t);

			this.matchService.addNewMatchFolder("src/main/resources/" + folderName, this);
			
			this.activeTournaments.remove(t);	
			temp.add(te);
			t.setEditions(temp);
			this.updateTournamentEditionsInTournament(t);
		} else {
			System.out.println("No tournament found!");
		}
	}

    public void updateAllStats() {
		List<Long> tournamentIds = this.tournamentMapper.findAllTournamentEditionIds();
		for (Long id : tournamentIds) {
			this.statLineService.calculateStatlines(id);
		}
    }

    public void updateRosters() {
		List<Long> tournamentEditionIds = this.tournamentMapper.findAllTournamentEditionIds();
			for (Long id : tournamentEditionIds) {
				this.rosterService.updatePlayersOnRosterByTournamentEditionId(id);
			}
    }

    public void addMatchToEdition(long tournamentEditionId, String matchPath) {
		TournamentEdition te = this.tournamentMapper.findTournamentEditionById(tournamentEditionId);
		this.matchService.addNewMatchToTournamentEdition("src/main/resources/" + matchPath, te);
		this.updateTournamentEdition(te);
    }


}
