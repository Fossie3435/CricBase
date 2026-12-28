package uk.org.cricbase.Tournament;

import java.util.ArrayList;
import java.util.List;

/**
 *
 */
public record TournamentCreateRequest (
	String folderName,
    String name,
	Gender gender,
    List<TournamentEditionCreateRequest> editions
) {
    public List<TournamentEdition> getEditions() {
        ArrayList<TournamentEdition> editions = new ArrayList<>();
        for(int i = 0; i < this.editions.size(); i++) {
            editions.add(getEdition(i));
        }
        return editions;
    }
    public TournamentEdition getEdition(int index) {
        TournamentEditionCreateRequest edition = this.editions.get(index);
        TournamentEdition tournamentEdition = new TournamentEdition(edition.start(), edition.end());
       
        
        if(edition.name() == null) {
            tournamentEdition.setName(this.name);
        } else {
            tournamentEdition.setName(edition.name());
        }
        
        if(edition.editionNumber() == null) {
            tournamentEdition.setEdition(index+1);
        } else {
            tournamentEdition.setEdition(edition.editionNumber().intValue());
        }    
		
		tournamentEdition.setSeason(edition.season());
		tournamentEdition.setRosters(edition.getRosters());
		tournamentEdition.setFormat(edition.format());
		tournamentEdition.setType(edition.type());
		tournamentEdition.setTeamType(edition.teamType());

        return tournamentEdition;
    }

}
