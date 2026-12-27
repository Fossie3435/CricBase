package uk.org.cricbase.Match;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import uk.org.cricbase.BattingPerformance.BattingPerformance;
import uk.org.cricbase.BowlingPerformance.BowlingPerformance;
import uk.org.cricbase.Ground.Ground;
import uk.org.cricbase.Ground.GroundService;
import uk.org.cricbase.Match.DTO.AbandonedMatchCreateRequest;
import uk.org.cricbase.Match.DTO.DetailedMatchSummary;
import uk.org.cricbase.Match.DTO.MatchSummary;
import uk.org.cricbase.Match.DTO.MissingMatch;
import uk.org.cricbase.Match.DTO.TeamSummary;
import uk.org.cricbase.Match.Models.Delivery;
import uk.org.cricbase.Match.Models.FallOfWicket;
import uk.org.cricbase.Match.Models.Inning;
import uk.org.cricbase.Match.Models.Match;
import uk.org.cricbase.Match.Models.MatchType;
import uk.org.cricbase.Match.Models.Over;
import uk.org.cricbase.Match.Models.WicketFielder;
import uk.org.cricbase.Player.PlayerService;
import uk.org.cricbase.Roster.RosterService;
import uk.org.cricbase.Team.Team;
import uk.org.cricbase.Tournament.Tournament;
import uk.org.cricbase.Tournament.TournamentEdition;
import uk.org.cricbase.Tournament.TournamentEditionSummary;
import uk.org.cricbase.Tournament.TournamentService;

/**
 *
 */
@Service
public class MatchService {
    
    private final MatchMapper matchMapper;
    private final PlayerService playerService;
    private final GroundService groundService;
	private final RosterService rosterService;
    
    
    
    public MatchService(
			MatchMapper matchMapper, 
			PlayerService playerService, 
			GroundService groundService, 
			RosterService rosterService
	) {
        this.matchMapper = matchMapper;
        this.playerService = playerService;
        this.groundService = groundService;
		this.rosterService = rosterService;
    }
    
    public Match openNewMatchFromJson(File newMatch, TournamentService tournamentService) {
		System.out.println("opening match: " + newMatch.getPath());
        Match match = new Match();
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            match = objectMapper.readValue(newMatch, Match.class);
            match.init(playerService);
			match.initGround(groundService);
			if(tournamentService != null) {
				match.initTournamentEdition(tournamentService);
				match.initRosters(rosterService);
			}
        } catch (IOException e) {
			System.out.println(newMatch.toString());
            e.printStackTrace();
        }
        System.out.println("Match Retrieved from JSON");
        return match;
    }
    
    public Stream<Match> openMatchFolderFromJson(String directory, TournamentService tournamentService) {
		System.out.println("Opening Folder: " + directory); 
        return Stream.of(new File(directory)
                .listFiles())
                .map(match -> openNewMatchFromJson(match, tournamentService));
    }
    
    
    
    public void addNewMatch(File newMatch, TournamentService tournamentService) {
        Match match = openNewMatchFromJson(newMatch, tournamentService);
		if(tournamentService != null) {
			if (match.getTournament() == null) {
				System.out.println("Import Failed! No tournament attached when expected!");
				return;
			}
			if(match.getTeamOne().getRoster() == null) {
				System.out.println("Import Failed! Roster for team one [" + match.getTeamOne().getName() + "] is not attached");
				//return;
			}
			if (match.getTeamTwo().getRoster() == null) {
				System.out.println("Import Failed! Roster for team two [" +  match.getTeamTwo().getName() + "] is not attached");
			//	return;
			}
		}
		this.insertMatch(match);
	}

	
	@Transactional
	public boolean insertMatch(Match match) {
		if(match.getMatchTypeNumber() != null) {
			if (matchMapper.doesMatchExist(match.getMatchTypeNumber())) {
				System.out.println("Match Exists!");
				return false;
			}
		}
        matchMapper.insertMatch(match);

        Team teamOne = match.getTeamOne();
        matchMapper.insertTeam(teamOne);
        teamOne.getPlayers().values()
                .forEach(playerTeam -> matchMapper.insertPlayerTeam(playerTeam, teamOne));
        
        Team teamTwo = match.getTeamTwo();
		matchMapper.insertTeam(match.getTeamTwo());
        teamTwo.getPlayers().values()
                .forEach(playerTeam -> matchMapper.insertPlayerTeam(playerTeam, teamTwo));
		
		matchMapper.updateToss(match);
		matchMapper.updateWin(match);

        for(Inning inning : match.getInnings()) {
            matchMapper.insertInning(inning);
            for(BattingPerformance battingPerformance : inning.getBattingPerformances()) {
                matchMapper.insertBattingPerformance(battingPerformance);
                //System.out.println("Saved Batting Performance @ " + battingPerformances.get(j).getId());
            }
            for(BowlingPerformance bowlingPerformance : inning.getBowlingPerformances()) {
                matchMapper.insertBowlingPerformance(bowlingPerformance);
                //System.out.println("Saved Bowling Performance @ " + bowlingPerformances.get(j).getId());
            }
            for(FallOfWicket fallOfWicket : inning.getFallOfWickets()) {
                //System.out.println(fallOfWickets.get(j).getBatterOut().getId());
                matchMapper.insertFallOfWicket(fallOfWicket);
                //System.out.println("Saved Fall Of Wicket @ " + fallOfWickets.get(j).getId());
            }
            for(Over over : inning.getOvers()) {
                matchMapper.insertOver(over);
                for(Delivery delivery : over.getDeliveries()) {
                    if(delivery.getWicket() != null) {
                        matchMapper.insertWicket(delivery.getWicket());
						for(WicketFielder fielder : delivery.getWicket().getFielders()) {
							matchMapper.insertFielder(fielder, delivery.getWicket().getId());
						}
                    }
                    matchMapper.insertDelivery(delivery);
                }
            }
        }
		System.out.printf("Inserted Match: %s Vs. %s on %s\n", match.getTeamOne().getName(), match.getTeamTwo().getName(), match.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
		return true;
    }
    public void addNewMatchFolder(String directory, TournamentService tournamentService) {
        Stream.of(new File(directory).listFiles())
			.filter(path -> path.getPath().toString().endsWith(".json"))
			.forEach(file -> addNewMatch(file, tournamentService));
    }
    
    public Optional<DetailedMatchSummary> getMatchById(Long id) {
        DetailedMatchSummary match = matchMapper.findDetailedMatchSummaryById(id);
        if(match != null) {
			TeamSummary.findUniqueNames(match.getTeams());
            return Optional.of(match);
        } else {
            return Optional.empty();
        }
    }

	public List<MatchSummary> getMatchSummariesByTournamentEditionId(long id) {
		return this.matchMapper.findMatchSummariesByTournamentEditionId(id);
	}
    
    public Optional<Match> getMatchByInfo(String tournament, String season, int matchNumber) {
  /**      Match match = matchMapper.findMatchByInfo(tournament, season, matchNumber);
        if(match != null) {
            return Optional.of(match);
        } else {
            return Optional.empty();
        } **/
		return Optional.empty();
    }
    
    public void updateMatchGround(Match match) {
        Optional<Match> matchDb = this.getMatchByInfo(match.getGender(), match.getSeason(), match.getMatchNumber());
        if(matchDb.isPresent()) {
            matchDb.get().setGround(match.getGround());
            this.matchMapper.updateGround(matchDb.get());
        }
        
    }
    
    public void updateMatchGrounds(String directory) {
        openMatchFolderFromJson(directory, null).forEach(this::updateMatchGround);
    }
    
    public void updatePlayerOfTheMatch(Match match) {
        Optional<Match> matchDb = this.getMatchByInfo(match.getGender(), match.getSeason(), match.getMatchNumber());
        if(matchDb.isPresent()) {
            matchDb.get().setPlayerOfTheMatch(match.getPlayerOfTheMatch());
            this.matchMapper.updatePlayerOfTheMatch(matchDb.get());
        }
    }
    
    public void updatePlayersOfTheMatch(String directory) {
        openMatchFolderFromJson(directory, null).forEach(this::updatePlayerOfTheMatch);
    }
    
    public void updateToss(Match match) {
        Optional<Match> matchDb = this.getMatchByInfo(match.getGender(), match.getSeason(), match.getMatchNumber());
        if(matchDb.isPresent()) {
            matchDb.get().setTossDecision(match.getTossDecision());
            matchDb.get().setTossWinner(match.getTossWinner()); 
            matchDb.get().getTossWinner().setId(this.matchMapper.findTeamIdByInfo(matchDb.get().getId(), match.getTossWinner().getName()));
            
            this.matchMapper.updateToss(matchDb.get());
        }
    }
    
    public void updateTosses(String directory) {
        openMatchFolderFromJson(directory, null).forEach(this::updateToss);
    }
    
    public void updateWin(Match match) {
        Optional<Match> matchDb = this.getMatchByInfo(match.getGender(), match.getSeason(), match.getMatchNumber());
        if(matchDb.isPresent()) {
            if(match.getWinner() != null) {
                matchDb.get().setWinner(match.getWinner());
                matchDb.get().setRunsMargin(match.getRunsMargin());
                matchDb.get().setInningsMargin(match.getInningsMargin());
                matchDb.get().setWicketsMargin(match.getWicketsMargin());

                matchDb.get().getWinner().setId(this.matchMapper.findTeamIdByInfo(matchDb.get().getId(), match.getWinner().getName()));

                this.matchMapper.updateWin(matchDb.get());
            }
        }
    }
    
    public void updateWins(String directory) {
        openMatchFolderFromJson(directory, null).forEach(this::updateWin);
    }
    
    public void updateMatchResult(Match match) {
        Optional<Match> matchDb = this.getMatchByInfo(match.getGender(), match.getSeason(), match.getMatchNumber());
        if(matchDb.isPresent()) {
            matchDb.get().setResultType(match.getResultType());
            
            this.matchMapper.updateResultType(matchDb.get());
        }
    }
    
    public void updateMatchResults(String directory) {
        openMatchFolderFromJson(directory, null).forEach(this::updateMatchResult);
    }
    
    public void updateMatchType(Match match) {
        Optional<Match> matchDb = this.getMatchByInfo(match.getGender(), match.getSeason(), match.getMatchNumber());
        if(matchDb.isPresent()) {
            matchDb.get().setMatchType(match.getMatchType());
            
            this.matchMapper.updateMatchType(matchDb.get());
        } else {
            System.out.println("Missing Match in DB!");
        }
    }
    
    public void updateMatchTypes(String directory) {
        openMatchFolderFromJson(directory, null).forEach(this::updateMatchType);
    }
    
    public void updateDate(Match match) {
        Optional<Match> matchDb = this.getMatchByInfo(match.getGender(), match.getSeason(), match.getMatchNumber());
        if(matchDb.isPresent()) {
            matchDb.get().setDate(match.getDate());
             
            this.matchMapper.updateDate(matchDb.get());
        } else {
            System.out.println("Missing Match in DB!");
        }
    }
    
    public void updateDates(String directory) {
        openMatchFolderFromJson(directory, null).forEach(this::updateDate);
    }

    public LocalDate getDateOfFirstMatchByTournamentEditionId(long tournamentEditionId) {
    	return this.matchMapper.getDateOfFirstMatchByTournamentEditionId(tournamentEditionId);
	}

	public LocalDate getDateOfLastMatchByTournamentEditionId(long tournamentEditionId) {
		return this.matchMapper.getDateOfLastMatchByTournamentEditionId(tournamentEditionId);
	}

    public List<MissingMatch> getMissingMatches() {
		ArrayList<MissingMatch> missingMatches = new ArrayList<>();
		List<TournamentEditionSummary> tournamentSummaries = this.matchMapper.findTournamentsWithMissingMatches();

		for(TournamentEditionSummary tournamentSummary : tournamentSummaries) {
			MissingMatch matches = new MissingMatch(tournamentSummary);
			List<Integer> matchNumbers = this.matchMapper.getMatchNumbersByTournamentEditionId(tournamentSummary.getId());
			ArrayList<Integer> missingMatchNumbers = new ArrayList<>();	
			int index = 0;
			for(int i = 1; i < matchNumbers.getLast(); i++) {
				if(matchNumbers.get(index) == i) {
					index++;
				} else {
					missingMatchNumbers.add(i);
				}
			}
				
			matches.setMissingMatches(missingMatchNumbers);
			missingMatches.add(matches);
		}
		return missingMatches;
    }

    public void createAbandonedMatch(AbandonedMatchCreateRequest request) {
		Match match = new Match();
		match.setBallsPerOver(request.ballsPerOver());
		match.setGender(request.gender());
		match.setMatchFormat(request.matchFormat());
		match.setOvers(request.overs());
		match.setSeason(request.season());
		if (request.team_type().equals("club")) {
			match.setTeamType(request.team_type());
		}
		// validate ground id
		Optional<Ground> ground = groundService.getGroundById(request.groundId());
		if (ground.isPresent()) {
			match.setGround(ground.get());
		} 
		// should be a switch on match type 
		match.setMatchType(MatchType.GROUP_STAGE);
		match.setDate(request.date());
		match.setTeamOne(new Team(request.homeTeam(), match));
		match.setTeamTwo(new Team(request.awayTeam(), match));
		match.setTournament(new TournamentEdition(request.tournamentId()));
		match.setMatchNumber(request.matchNumber());
		
		this.matchMapper.insertMatch(match);
		this.matchMapper.insertTeam(match.getTeamOne());
		this.matchMapper.insertTeam(match.getTeamTwo());
		
    }

    public void addNewMatchToTournamentEdition(String matchPath, TournamentEdition te) {
		Match match = openNewMatchFromJson(new File(matchPath), null);
		match.setTournament(te);
		match.initRosters(rosterService);
		this.insertMatch(match);
    }
}
