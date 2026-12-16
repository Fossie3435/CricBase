package uk.org.cricbase.Match.DTO;

import uk.org.cricbase.Match.Models.Inning;

public class InningSummary {
    private String teamName;
	private String tricode;
    private int runs;
    private int wickets;

    public InningSummary() {}
    
    public InningSummary(String teamName, int runs, int wickets, String tricode) {
        this.teamName = teamName;
		this.tricode = tricode;
        this.runs = runs;
        this.wickets = wickets;
    }
    public InningSummary(Inning inning) {
        this.teamName = inning.getTeamName();
        this.runs = inning.getTotalRuns();
        this.wickets = inning.getWicketsTaken();    
    }

    public String getTeamName() {
        return teamName;
    }

    public int getRuns() {
        return runs;
    }

    public int getWickets() {
        return wickets;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public void setRuns(int runs) {
        this.runs = runs;
    }

    public void setWickets(int wickets) {
        this.wickets = wickets;
    }

	public String getTricode() {
		return tricode;
	}

	public void setTricode(String tricode) {
		this.tricode = tricode;
	}
}
