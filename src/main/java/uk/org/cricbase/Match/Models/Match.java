package uk.org.cricbase.Match.Models;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSetter;

import uk.org.cricbase.Ground.Ground;
import uk.org.cricbase.Ground.GroundService;
import uk.org.cricbase.Player.Player;
import uk.org.cricbase.Player.PlayerService;
import uk.org.cricbase.Roster.Roster;
import uk.org.cricbase.Roster.RosterService;
import uk.org.cricbase.Team.Team;
import uk.org.cricbase.Tournament.Gender;
import uk.org.cricbase.Tournament.Tournament;
import uk.org.cricbase.Tournament.TournamentEdition;
import uk.org.cricbase.Tournament.TournamentService;

/**
 *
 */
@JsonIgnoreProperties (ignoreUnknown = true)
public class Match {
    private long id;
    
    private List<Inning> innings; 
    private Integer overs;
    private MatchFormat matchFormat;
    private Gender gender;    
    private int ballsPerOver;
    private int matchNumber;
    private TeamType teamType;
    private String season;
    private LocalDate date;
   private String venue;
    private String city;
	private Integer matchTypeNumber;
    
    private Ground ground;
    
    private Team teamOne;
    private Team teamTwo;
    
    private Player playerOfTheMatch;
    
    private MatchType matchType;
    private ResultType resultType;
    private Team winner;
    
    private Integer inningsMargin; 
    private Integer runsMargin;
    private Integer ballsMargin;
    private Integer wicketsMargin;
    
    private Team tossWinner;
    private String tossDecision;
	private TournamentEdition tournament;
    // umpires
    
    private Map<String, Object> registry;
    private List<String>[] nameStrings = new List[2];

    private String playerOfTheMatchString;
    private String tossWinnerString;
    private String tournamentString;
    private String winnerString;
	private String matchFormatString;

    public Match() {
        
    }
    
    public void init(PlayerService playerService) {
        
        HashMap<String, Player> teamOnePlayers = new HashMap<>();
        HashMap<String, Player> teamTwoPlayers = new HashMap<>();
        for(int i = 0; i < nameStrings[0].size(); i++) {
			System.out.println(
    "[" + nameStrings[0].get(i) + "] -> [" +
    registry.getOrDefault(nameStrings[0].get(i), "") + "]"
);
            Player teamOnePlayer = playerService.getPlayerById( (String) registry.getOrDefault(nameStrings[0].get(i), "")).orElse(null); // should be modified to work if no player class is found
			if(teamOnePlayer == null) {
				teamOnePlayer = new Player();
				teamOnePlayer.setName(nameStrings[0].get(i));
				teamOnePlayer.setId( (String) registry.getOrDefault(nameStrings[0].get(i), null));
				playerService.addNewPlayer(teamOnePlayer);
			}
            teamOnePlayers.put(nameStrings[0].get(i), teamOnePlayer);
        }
        for(int i = 0; i < nameStrings[1].size(); i++) {
            Player teamTwoPlayer = playerService.getPlayerById((String) registry.getOrDefault(nameStrings[1].get(i), (""))).orElse(null);
			if(teamTwoPlayer == null) {
				teamTwoPlayer = new Player();
				teamTwoPlayer.setName(nameStrings[1].get(i));
				teamTwoPlayer.setId( (String) registry.getOrDefault(nameStrings[1].get(i), null));
				playerService.addNewPlayer(teamTwoPlayer);
			}
            teamTwoPlayers.put(nameStrings[1].get(i), teamTwoPlayer);            
        }
        this.teamOne.setPlayers(teamOnePlayers);
        this.teamTwo.setPlayers(teamTwoPlayers);
        
        if(teamOne.getPlayer(playerOfTheMatchString) != null) {
            this.playerOfTheMatch = teamOne.getPlayer(playerOfTheMatchString);
        } else {
            this.playerOfTheMatch = teamTwo.getPlayer(playerOfTheMatchString);
        }
        
        if(teamOne.getName().equals(tossWinnerString)) {
            tossWinner = teamOne;
        } else {
            tossWinner = teamTwo;
        }
        
        for(int i = 0; i < innings.size(); i++) {
            innings.get(i).setMatch(this);
            innings.get(i).setTeams(teamOne, teamTwo);
			innings.get(i).setInningNumber(i+1);
            innings.get(i).generatePerformances();
        }
		int netRuns = 0;
		for(int i = 0; i < innings.size() - 1; i++) {
			if(innings.get(i).getBattingTeam() == innings.get(0).getBattingTeam()) {
				netRuns += innings.get(i).getTotalRuns();
			} else {
				netRuns -= innings.get(i).getTotalRuns();
			}
		}
		innings.get(innings.size() - 1).setTarget(netRuns + 1);
    }
	public void initGround(GroundService groundService) {
        this.ground = groundService.getGroundByName(venue)
                .orElseGet(() -> groundService.addNewGround(venue, city));
	}

	public void initTournamentEdition(TournamentService tournamentService) {
		if (this.tournamentString == null) {
			return;
		}
		this.tournament = tournamentService.findTournamentEditionForNewMatch(tournamentString, season, gender).orElse(null);
		if (this.tournament == null) {
			this.tournament = tournamentService.findTournamentEditionFromAliases(tournamentString, season, gender, matchNumber, teamOne.getName(), teamTwo.getName());
		}
	}

	public void initRosters(RosterService rosterService) {
		if(this.tournament == null) {
			return;
		}
		for(Roster r: this.tournament.getRosters()) {
			if(teamOne.getName().equals(r.getName())) {
				teamOne.setRoster(r);
				System.out.println("team one roster found!");
			} else if(teamTwo.getName().equals(r.getName())) {
				teamTwo.setRoster(r);
				System.out.println("team two roster found!");
			}
		}


	}
    
    @JsonSetter("info")
    private void unpackInfo(Map<String, Object> info) {
        this.overs = (Integer) info.getOrDefault("overs", null);
        this.matchFormatString = (String) info.get("match_type");

		this.matchFormat = switch(matchFormatString) {
			case "Test", "MDM" -> MatchFormat.FIRST_CLASS;
			case "ODI", "ODM" -> MatchFormat.LIST_A;
			case "T20", "IT20" -> MatchFormat.T20;
			default -> null;
		};


        String gender = (String) info.get("gender");
		this.gender = switch(gender) {
			case "male" -> Gender.MALE;
			case "female" -> Gender.FEMALE;
			default -> null;
		};
        this.ballsPerOver = (int) info.getOrDefault("balls_per_over", 6);
        //this.dates = (List<Date>) info.get("dates");
        String teamType = (String) info.get("team_type");

		this.teamType = switch(teamType) {
			case "club" -> TeamType.CLUB;
			case "international" -> TeamType.INTERNATIONAL;
			default -> null;
		};

        this.season = String.valueOf(info.get("season"));
        
        List<String> dates = (List<String>) info.get("dates");
        this.date = LocalDate.parse(dates.get(0));
        
        this.venue = (String) info.get("venue");
        this.city = (String) info.get("city");
        
        this.teamOne = new Team();
        this.teamTwo = new Team();
      
        List<String> teamNames = (List<String>) info.get("teams");
        this.teamOne.setName(teamNames.get(0));
        this.teamTwo.setName(teamNames.get(1));
        this.teamOne.setMatch(this);
        this.teamTwo.setMatch(this);
        
        Map<String, Object> players = (Map<String, Object>) info.get("players");
        this.nameStrings[0] = (List<String>) players.get(teamNames.get(0));
        this.nameStrings[1] = (List<String>) players.get(teamNames.get(1));
        
        // getting team objects for each team
        this.registry = (Map<String, Object>) ((Map<String, Object>) info.get("registry")).get("people"); // gross

        Map<String, Object> event = (Map<String, Object>) info.get("event");
		if(event != null) {
			if(event.containsKey("match_number")) {
				this.matchNumber = (int) event.get("match_number");   
				this.matchType = MatchType.GROUP_STAGE;
			} else {
				this.matchType = MatchType.KNOCKOUT;
			}
       		this.tournamentString = (String) event.get("tournament");
			if(tournamentString == null) {
				this.tournamentString = (String) event.get("name");
			}
		}
        
        List<String> playerOfTheMatchStrings = ((List<String>) info.get("player_of_match"));
        if(playerOfTheMatchStrings != null && playerOfTheMatchStrings.size() > 0) {
            this.playerOfTheMatchString = playerOfTheMatchStrings.getFirst();
        }
        
        Map<String, Object> toss = (Map<String, Object>) info.get("toss");
		if (toss != null && toss.get("winner") != null  && toss.get("decision") != null) {
       		this.tossWinnerString = (String) toss.get("winner");
        	this.tossDecision = (String) toss.get("decision");
		}
        
        if(tossDecision.equals("field")) {
            this.tossDecision = "bowl";
        }
        Map<String, Object> outcome = (Map<String, Object>) info.get("outcome");
        if(outcome != null) {
			if(outcome.get("winner") == null) {
				switch( (String) outcome.get("result")) {
					case "tie":
						this.resultType = ResultType.TIE;
						break;
					case "no result":
						this.resultType = ResultType.NO_RESULT;
						break;
					case "draw":
						this.resultType = ResultType.DRAW;
						break;
					default:
						this.resultType = ResultType.ABANDONED;
						break;
				}
			} else {
				this.resultType = ResultType.RESULT;
				initWinner( (String) outcome.get("winner"));
				if(outcome.get("by") != null) {
					initWinMargin((Map<String, Object>) outcome.get("by"));
				}
			}

			if (info.get("match_type_number") != null) {
				this.matchTypeNumber = (Integer) info.get("match_type_number");
			}
		}
    }
    public void initWinner(String winnerString) {
        if(this.teamOne.getName().equals(winnerString)) {
            this.winner = teamOne;
        } else if(this.teamTwo.getName().equals(winnerString)) {
            this.winner = teamTwo;
        }
    }
    
    public void initWinMargin(Map<String, Object> by) {
        if(by.containsKey("innings")) {
            this.inningsMargin = Integer.valueOf( (int) by.get("innings"));
        }
        if(by.containsKey("runs")) {
            this.runsMargin = Integer.valueOf( (int) by.get("runs"));
        }
        if(by.containsKey("wickets")) {
            this.wicketsMargin = Integer.valueOf( (int) by.get("wickets"));
        }
    }
    
    public void printScorecard() {
       for(int i = 0; i < innings.size(); i++) {
           innings.get(i).printInningScorecard();
       }  
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public List<Inning> getInnings() {
        return innings;
    }

    public void setInnings(List<Inning> innings) {
        this.innings = innings;
    }

    public Ground getGround() {
        return ground;
    }

    public void setGround(Ground ground) {
        this.ground = ground;
    }


    public int getBallsPerOver() {
        return ballsPerOver;
    }

    public void setBallsPerOver(int ballsPerOver) {
        this.ballsPerOver = ballsPerOver;
    }

    public int getMatchNumber() {
        return matchNumber;
    }

    public void setMatchNumber(int matchNumber) {
        this.matchNumber = matchNumber;
    }

    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Team getTeamOne() {
        return teamOne;
    }

    public void setTeamOne(Team teamOne) {
        this.teamOne = teamOne;
    }

    public Team getTeamTwo() {
        return teamTwo;
    }

    public void setTeamTwo(Team teamTwo) {
        this.teamTwo = teamTwo;
    }
    
    public Map<String, Object> getRegistry() {
        return registry;
    }

    public void setRegistry(Map<String, Object> registry) {
        this.registry = registry;
    }

    public List<String>[] getNameStrings() {
        return nameStrings;
    }

    public void setNameStrings(List<String>[] nameStrings) {
        this.nameStrings = nameStrings;
    }

    public Player getPlayerOfTheMatch() {
        return playerOfTheMatch;
    }

    public void setPlayerOfTheMatch(Player playerOfTheMatch) {
        this.playerOfTheMatch = playerOfTheMatch;
    }

    public Team getTossWinner() {
        return tossWinner;
    }

    public void setTossWinner(Team tossWinner) {
        this.tossWinner = tossWinner;
    }

    public String getTossDecision() {
        return tossDecision;
    }

    public void setTossDecision(String tossDecision) {
        this.tossDecision = tossDecision;
    }

    public String getPlayerOfTheMatchString() {
        return playerOfTheMatchString;
    }

    public void setPlayerOfTheMatchString(String playerOfTheMatchString) {
        this.playerOfTheMatchString = playerOfTheMatchString;
    }

    public ResultType getResultType() {
        return resultType;
    }

    public void setResultType(ResultType resultType) {
        this.resultType = resultType;
    }

    public Team getWinner() {
        return winner;
    }

    public void setWinner(Team winner) {
        this.winner = winner;
    }

    public String getWinnerString() {
        return winnerString;
    }

    public void setWinnerString(String winnerString) {
        this.winnerString = winnerString;
    }

    public String getTossWinnerString() {
        return tossWinnerString;
    }

    public void setTossWinnerString(String tossWinnerString) {
        this.tossWinnerString = tossWinnerString;
    }

    public MatchType getMatchType() {
        return matchType;
    }

    public void setMatchType(MatchType matchType) {
        this.matchType = matchType;
    }

    public Integer getInningsMargin() {
        return inningsMargin;
    }

    public void setInningsMargin(Integer inningsMargin) {
        this.inningsMargin = inningsMargin;
    }

    public Integer getRunsMargin() {
        return runsMargin;
    }

    public void setRunsMargin(Integer runsMargin) {
        this.runsMargin = runsMargin;
    }

    public Integer getBallsMargin() {
        return ballsMargin;
    }

    public void setBallsMargin(Integer ballsMargin) {
        this.ballsMargin = ballsMargin;
    }

    public Integer getWicketsMargin() {
        return wicketsMargin;
    }

    public void setWicketsMargin(Integer wicketsMargin) {
        this.wicketsMargin = wicketsMargin;
    }

	public void setTournament(TournamentEdition tournament) {
		this.tournament = tournament;
	}

	public TournamentEdition getTournament() {
		return tournament;
	}

	public String getTournamentString() {
		return tournamentString;
	}

	public void setTournamentString(String tournamentString) {
		this.tournamentString = tournamentString;
	}

	public Integer getOvers() {
		return overs;
	}

	public void setOvers(Integer overs) {
		this.overs = overs;
	}

	public Integer getMatchTypeNumber() {
		return matchTypeNumber;
	}

	public void setMatchTypeNumber(Integer matchTypeNumber) {
		this.matchTypeNumber = matchTypeNumber;
	}

	public MatchFormat getMatchFormat() {
		return matchFormat;
	}

	public void setMatchFormat(MatchFormat matchFormat) {
		this.matchFormat = matchFormat;
	}

	public String getMatchFormatString() {
		return matchFormatString;
	}

	public void setMatchFormatString(String matchFormatString) {
		this.matchFormatString = matchFormatString;
	}

	public TeamType getTeamType() {
		return teamType;
	}

	public void setTeamType(TeamType teamType) {
		this.teamType = teamType;
	}

	public Gender getGender() {
		return gender;
	}

	public void setGender(Gender gender) {
		this.gender = gender;
	}
}
