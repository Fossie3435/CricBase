package uk.org.cricbase.Tournament;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import uk.org.cricbase.Match.Models.MatchFormat;
import uk.org.cricbase.Match.Models.TeamType;
import uk.org.cricbase.Roster.Roster;

/**
 *
 *
 */
public class TournamentEdition {
    private long id;
    private String name;
    private int edition;
    private LocalDate start;
    private LocalDate end;
    private Long tournamentId;
	private String season;
	private List<Roster> rosters;
	private MatchFormat format;
	private TournamentType type;
	private TeamType teamType;
    // winning roster
    // season?
   

    public TournamentEdition(String name, int edition) {
        this.name = name;
        this.edition = edition;
    }
    
    public TournamentEdition() {
		this.rosters = new ArrayList<>();
	}

	public TournamentEdition(LocalDate start, LocalDate end) {
        this.start = start;
        this.end = end;
    }
    
    public TournamentEdition(String name, int edition, LocalDate start, LocalDate end) {
        this.name = name;
        this.edition = edition;
        this.start = start;
        this.end = end;
    }
    
    public TournamentEdition(TournamentEditionCreateRequest request) {
        this.name = request.name();
		if (request.editionNumber() != null) {
        	this.edition = request.editionNumber().intValue();
		}
        this.start = request.start();
        this.end = request.end();
        this.tournamentId = request.tournamentId();
		this.season = request.season();
		this.rosters = request.getRosters();
		this.format = request.format();
		this.teamType = request.teamType();
		this.type = request.type();
    }

    public TournamentEdition(long id) {
		this.id = id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getEdition() {
        return edition;
    }

    public void setEdition(int edition) {
        this.edition = edition;
    }

    public LocalDate getStart() {
        return start;
    }

    public void setStart(LocalDate start) {
        this.start = start;
    }

    public LocalDate getEnd() {
        return end;
    }

    public void setEnd(LocalDate end) {
        this.end = end;
    }
	public Long getTournamentId() {
		return this.tournamentId;
	}
	public void setTournamentId(Long tournamentId) {
		this.tournamentId = tournamentId;
	}

	public String getSeason() {
		return season;
	}

	public void setSeason(String season) {
		this.season = season;
	}

	public List<Roster> getRosters() {
		return rosters;
	}

	public void setRosters(List<Roster> rosters) {
		this.rosters = rosters;
	}

	public MatchFormat getFormat() {
		return format;
	}

	public void setFormat(MatchFormat format) {
		this.format = format;
	}

	public TournamentType getType() {
		return type;
	}

	public void setType(TournamentType type) {
		this.type = type;
	}

	public TeamType getTeamType() {
		return teamType;
	}

	public void setTeamType(TeamType teamType) {
		this.teamType = teamType;
	}
}

