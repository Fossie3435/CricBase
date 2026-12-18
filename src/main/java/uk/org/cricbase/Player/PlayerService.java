package uk.org.cricbase.Player;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class PlayerService {
    private final PlayerMapper playerMapper;
    
    public PlayerService(PlayerMapper playerMapper) {
        this.playerMapper = playerMapper;
    }
    
    public Optional<Player> getPlayerById(String id) {
        Player player = playerMapper.findById(id);
        if(player != null) {
            return Optional.of(player);
        } else {
            return Optional.empty();
        }
    }
    
    public void addNewPlayer(Player player) {
        playerMapper.insert(player);
    }
    
    public Optional<Player> updatePlayer(Player player) {
        if(player.getId() != null) {            
            playerMapper.update(player);
            return Optional.of(player);
        } else {
            return Optional.empty();
        }
    }

    public List<Player> searchPlayers(String search) {
    	return this.playerMapper.searchPlayers(search);
	}

	public List<Player> findActivePlayersWithoutNicknames() {
		return this.playerMapper.findActivePlayersWithoutNickname();
	}

    public void updateNickname(Player player) {
    	playerMapper.updateNickname(player);
	}

    public List<Player> getPlayersByTournamentEdition(long tournamentEditionId) {
		return this.playerMapper.findPlayersByTournamentEdition(tournamentEditionId);
    }


	public void updateBattingRoles() {
		List<String> players = this.playerMapper.findActivePlayerIds();
		for (String player: players) {
			updateBattingRole(player);
		}
	}

	public void updateBattingRole(String playerId) {
		this.playerMapper.updateBattingRole(playerId);
	}

    public List<Player> findActivePlayersWithMissingInfo() {
		return this.playerMapper.findActivePlayersWithMissingInfo();
    }

    
    
        
    
}
