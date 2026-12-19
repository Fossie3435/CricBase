package uk.org.cricbase.Match.DTO;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import uk.org.cricbase.Player.Player;

/**
 *
 */
public class TeamSummary {
	private long id;
    private String name;
	private String tricode;
	private List<Player> players;
    
    public TeamSummary() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    
    public List<Player> getPlayers() {
        return players;
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
    }

    public String getTricode() {
		return tricode;
	}

	public void setTricode(String tricode) {
		this.tricode = tricode;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

    public static void findUniqueNames(List<TeamSummary> teams) {
		Map<String, List<Player>> grouped = teams.stream()
			.flatMap(team -> team.getPlayers().stream())
			.filter(player -> player.getScorecardName() != null)
			.collect(Collectors.groupingBy(player -> player.getScorecardName()));

		grouped.values().stream().filter(players -> players.size() > 1)
			.forEach(players -> {
				String clash = players.get(0).getScorecardName();
				resolveClash(clash, players);
			});
    }
	private static void resolveClash(String clash, List<Player> players) {
		int index = 0;
		while (!checkClash(players)) {
			index++;
			for (Player player: players) {
				try {
					String firstName = player.getNickname().substring(0, index);
					player.setScorecardName(firstName + " " + clash);
				} catch (StringIndexOutOfBoundsException e) {
					player.setScorecardName(player.getUniqueName());
				}
			}
		}
	}

	private static boolean checkClash(List<Player> players) {
		return players.stream()
			.map(player -> player.getScorecardName())
			.distinct()
			.count() == players.size();
	}
				


}
