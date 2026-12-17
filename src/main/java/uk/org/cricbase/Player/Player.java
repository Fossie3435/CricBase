package uk.org.cricbase.Player;

import uk.org.cricbase.Player.Enums.BattingRole;
import uk.org.cricbase.Player.Enums.BowlingStyle;
import uk.org.cricbase.Player.Enums.Handedness;
import uk.org.cricbase.Player.Enums.PlayerRole;

/**
 *
 */
public class Player {
    private String id;
    private String name;
    private String nickname;
    private String uniqueName;
    private String cricInfoId;
	private String scorecardName;
	private Handedness battingHandedness;
	private Handedness bowlingHandedness;
	private BattingRole battingRole;
	private BowlingStyle bowlingStyle;
	private PlayerRole role;
    
    public Player() {
        
    }
    public Player(String id) {
        this.id = id;
    }
    
    public Player(String id, String name, String uniqueName) {
        this.id = id;
        this.name = name;
        this.uniqueName = uniqueName;
    }
    
    public Player(String id, String name, String uniqueName, String cricInfoId) {
        this.id = id;
        this.name = name;
        this.uniqueName = uniqueName;
        this.cricInfoId = cricInfoId;
    }
    
    public Player(String id, String name, String nickname, String uniqueName, String cricInfoId) {
        this.id = id;
        this.name = name;
        this.nickname = nickname;
        this.uniqueName = uniqueName;
        this.cricInfoId = cricInfoId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUniqueName() {
        return uniqueName;
    }

    public void setUniqueName(String uniqueName) {
        this.uniqueName = uniqueName;
    }

    public String getCricInfoId() {
        return cricInfoId;
    }

    public void setCricInfoId(String cricInfoId) {
        this.cricInfoId = cricInfoId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
	public String getScorecardName() {
		return scorecardName;
	}
	public void setScorecardName(String scorecardName) {
		this.scorecardName = scorecardName;
	}
	public Handedness getBattingHandedness() {
		return battingHandedness;
	}
	public void setBattingHandedness(Handedness battingHandedness) {
		this.battingHandedness = battingHandedness;
	}
	public Handedness getBowlingHandedness() {
		return bowlingHandedness;
	}
	public void setBowlingHandedness(Handedness bowlingHandedness) {
		this.bowlingHandedness = bowlingHandedness;
	}
	public BattingRole getBattingRole() {
		return battingRole;
	}
	public void setBattingRole(BattingRole battingRole) {
		this.battingRole = battingRole;
	}
	public BowlingStyle getBowlingStyle() {
		return bowlingStyle;
	}
	public void setBowlingStyle(BowlingStyle bowlingStyle) {
		this.bowlingStyle = bowlingStyle;
	}
	public PlayerRole getRole() {
		return role;
	}
	public void setRole(PlayerRole role) {
		this.role = role;
	}
}
