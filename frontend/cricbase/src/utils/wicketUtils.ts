import { TeamSummary, WicketSummary } from "../types/Match";
import {  getPlayerOnTeam, getPlayerScorecardName } from "./playerUtils";

export function getWicketString(bowlingTeam: TeamSummary, wicket: WicketSummary): string {
	if(wicket == null) {
		return "not out";
	}
	switch (wicket.dismissalType) {
		case "caught":
			console.log(wicket.fielders)
			if(wicket.bowlerId == wicket.fielders[0]?.fielder) {
				return "c&b " + getPlayerScorecardName(getPlayerOnTeam(bowlingTeam, wicket.bowlerId))
			} else {
				console.log(wicket.fielders)
				console.log("Bowler ID:", wicket.bowlerId);
				console.log("Fielder ID:", wicket.fielders[0]?.fielder);
				if (wicket.fielders[0]?.substitute) {
					var fielder = "sub"; 
				} else {
					fielder = getPlayerScorecardName(getPlayerOnTeam(bowlingTeam, wicket.fielders[0]?.fielder));
				}
				var bowler = getPlayerScorecardName(getPlayerOnTeam(bowlingTeam, wicket.bowlerId));
				
				return "c " + fielder+ " b " + bowler
			}
		case "bowled":
			var bowler	= getPlayerScorecardName(getPlayerOnTeam(bowlingTeam, wicket.bowlerId))
			return "b " + bowler
		case "lbw":
			var bowler	= getPlayerScorecardName(getPlayerOnTeam(bowlingTeam, wicket.bowlerId))
			return "lbw " + bowler
		case "stumped":
			if (wicket.fielders[0]?.substitute) {
					var fielder = "sub"; 
				} else {
					fielder = getPlayerScorecardName(getPlayerOnTeam(bowlingTeam, wicket.fielders[0]?.fielder));
				}
				var bowler = getPlayerScorecardName(getPlayerOnTeam(bowlingTeam, wicket.bowlerId));
			return "st " + fielder + " b " + bowler
		case "run out":
			if(wicket.fielders.length == 0) {
			return "run out";
			}
			var fielders = wicket.fielders.map((fielder) => (fielder.substitute ? "sub": getPlayerScorecardName(getPlayerOnTeam(bowlingTeam, fielder.fielder))));
			var fieldersString = fielders[0];
			for (let i = 1; i < fielders.length; i++) {
				fieldersString+= "/"
				fieldersString+=fielders[i]	
			}
			return "run out (" + fieldersString + ")";

		case "hit wicket":
			return "hit wicket b " + getPlayerScorecardName(getPlayerOnTeam(bowlingTeam, wicket.bowlerId))
		case "retired out":
			return "retired out";
		case "retired hurt":
			return "retired hurt";
		default:
			return "out"
	}
}
