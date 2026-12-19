package uk.org.cricbase.Tournament;

import java.util.List;

/**
 *
 * 
 */
public class Tournament {
    private long id;
    private String name;
	private String gender;
    private List<TournamentEdition> editions;
    
    public Tournament(TournamentCreateRequest request) {
        this.name = request.name();
		this.gender = request.gender();
        this.editions = request.getEditions();  
    }

    public Tournament() {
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

    public List<TournamentEdition> getEditions() {
        return editions;
    }

    public void setEditions(List<TournamentEdition> editions) {
        this.editions = editions;
    }
    
    public void addEdition(TournamentEdition edition) {
        this.editions.add(edition);
    }

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}
}
