import { TeamSummary, WicketSummary } from "../types/Match";
import { getPlayerName, getPlayerOnTeam } from "./playerUtils";

export function getWicketString(bowlingTeam: TeamSummary, wicket: WicketSummary): string {
	if(wicket == null) {
		return "not out";
	}
	switch (wicket.dismissalType) {
		case "caught":
			console.log(wicket.fielders)
			if(wicket.bowlerId == wicket.fielders[0]?.fielder) {
				console.log("caught and bowled")
				return "c&b " + getPlayerOnTeam(bowlingTeam, wicket.bowlerId).scorecardName
			} else {
				console.log(wicket.fielders)
				console.log("Bowler ID:", wicket.bowlerId);
				console.log("Fielder ID:", wicket.fielders[0]?.fielder);
				if (wicket.fielders[0]?.substitute) {
					var fielder = "sub"; 
				} else {
					fielder = getPlayerName(getPlayerOnTeam(bowlingTeam, wicket.fielders[0]?.fielder));
				}
				var bowler = getPlayerName(getPlayerOnTeam(bowlingTeam, wicket.bowlerId));
				
				return "c " + fielder+ " b " + bowler
			}
		case "bowled":
			var bowler	= getPlayerName(getPlayerOnTeam(bowlingTeam, wicket.bowlerId))
			return "b " + bowler
		case "lbw":
			var bowler	= getPlayerName(getPlayerOnTeam(bowlingTeam, wicket.bowlerId))
			return "lbw " + bowler
		case "stumped":
			if (wicket.fielders[0]?.substitute) {
					var fielder = "sub"; 
				} else {
					fielder = getPlayerName(getPlayerOnTeam(bowlingTeam, wicket.fielders[0]?.fielder));
				}
				var bowler = getPlayerName(getPlayerOnTeam(bowlingTeam, wicket.bowlerId));
			return "st " + fielder + " b " + bowler
		case "run out":
			console.log(wicket.fielders)
			var fielders = wicket.fielders.map((fielder) => (fielder.substitute ? "sub": getPlayerName(getPlayerOnTeam(bowlingTeam, fielder.fielder))));
			var fieldersString = fielders[0];
			for (let i = 1; i < fielders.length; i++) {
				fieldersString+= "/"
				fieldersString+=fielders[i]	
			}
			return "run out (" + fieldersString + ")";

		case "hit wicket":
			return "hit wicket b " + getPlayerName(getPlayerOnTeam(bowlingTeam, wicket.bowlerId))
		case "retired out":
			return "retired out";
		case "retired hurt":
			return "retired hurt";
		default:
			return "out"
	}
}
