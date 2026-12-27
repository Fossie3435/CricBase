export interface Player {
	id: string,
	name: string,
	nickname?:string,
	uniqueName:string,
	scorecardName?:string,
	battingHandedness?: string,
	bowlingHandedness?: string,
	battingRole?:string,
	bowlingStyle?:string,
	role?: string,
}

export function getBattingRole(player: Player) {
	switch (player.battingRole) {
		case "TOP":
			return "Top-Order Batter";
		case "MIDDLE":
			return "Middle-Order Batter";
		case "LOWER":
			return "Lower-Order Batter";
		default:
			return "Unknown";
	}
}	

export function getRole(player: Player) {
	switch (player.role) {
		case "BATTER":
			if( player.battingRole !== null) {
				return getBattingRole(player);
			} else {
				return "Batter";
			}
		case "BOWLER":
			return "Bowler"
		case "ALL_ROUNDER":
			return "All-Rounder";
		case "WICKETKEEPER":
			return "Wicket-Keeper";
	}
}

function correctCase(s: string) {
return s.charAt(0) + s.slice(1).toLowerCase();

}

export function getBattingHandedness(player: Player) {
	if (player.battingHandedness == null) {
		 return "Unknown";
	} else {
		return correctCase(player.battingHandedness);
	}
}

export function getBowlingHandedness(player: Player) {
	if (player.bowlingHandedness == null) {
		return "Unknown";
	} else {
		return correctCase(player.bowlingHandedness);
	}
}

export function getPlayerHandedness(player: Player) {
	return "Bats/Bowls: " + getBattingHandedness(player) + "/" + getBowlingHandedness(player);
}

export function getPlayerBowlingStyle(player: Player): string | null {
	if(player.bowlingStyle == null) {
		return "N/A";
	}

	if(player.bowlingHandedness == null || player.bowlingHandedness == "MIXED") {
		switch (player.bowlingStyle) {
			case "FAST":
				return "Fast Bowler";
			case "FINGER":
				return "Finger Spinner";
			case "WRIST":
				return "Wrist Spinner";
			default:
				return "Unknown";
		}
	} else {
		switch (player.bowlingStyle) {
			case "FAST":
				return getBowlingHandedness(player) + "-Arm Fast";
			case "FINGER":
				if (player.bowlingHandedness == "RIGHT") {
					return "Right-Arm Off Break";
				}
				if (player.bowlingHandedness == "LEFT") {
					return "Left-Arm Orthodox";
				}
			case "WRIST":
				if (player.bowlingHandedness == "RIGHT") {
					return "Right-Arm Leg Break";
				}
				if (player.bowlingHandedness == "LEFT") {
					return "Left-Arm Unorthodox";
				}
			default:
				return "Unknown";
		}
	}
}

