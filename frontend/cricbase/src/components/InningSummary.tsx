import { DetailedInningSummary, TeamSummary } from "../types/Match"
import { calculateOvers } from "../utils/generalUtils";
import { getPlayerNickname, getPlayerOnTeam, getPlayerScorecardName} from '../utils/playerUtils'
import { getWicketString} from '../utils/wicketUtils'

interface InningSummaryProps {
	inning: DetailedInningSummary;
	teams: TeamSummary[];
}


function InningSummary({inning, teams } : InningSummaryProps) {
	let battingTeam: TeamSummary | undefined;
	let bowlingTeam: TeamSummary | undefined;
	
	if(inning.battingTeam == teams.at(0)?.name) {
		battingTeam = teams.at(0);
		bowlingTeam = teams.at(1);
	} else {
		battingTeam = teams.at(1);
		bowlingTeam = teams.at(0);
	}

	if(battingTeam == undefined || bowlingTeam == undefined) {
		return <p>Error!</p>;
	}
	return (
		<div className="detailedInningSummary">
			<h1>{battingTeam.name}</h1>
			<h4>{inning.total}{inning.wickets == 10 ? (" ao"):String  ("/" + inning.wickets)}</h4>
			<table className="battingInningStats"> 
				<tr>
					<td></td>
					<td></td>
					<td>runs</td>
					<td>balls</td>
					<td>4s</td>
					<td>6s</td>
				</tr>
				{inning.battingScorecard.map((bp) => (
					<tr>
						<td className={bp.dismissed ? "outBatterName": "notOutBatterName"}>{<a className="playerLink" href={'/players/' + bp.batterId}>{getPlayerNickname(getPlayerOnTeam(battingTeam, bp.batterId))}</a>}</td>
						<td>{getWicketString(bowlingTeam, bp.wicket) }</td>
						<td>{bp.runs}</td>
						<td>{bp.ballsFaced}</td>
						<td>{bp.fours}</td>
						<td>{bp.sixes}</td>
					</tr>
				))}
				<tr>
					<td><strong>Extras</strong></td>
					<td>{inning.wides}w {inning.noballs}nb {inning.byes}b {inning.legbyes}lb</td>
				</tr>
				<tr>
					<td><strong>Fall of Wickets</strong></td>
					<td colSpan={5}>
						{inning.fallOfWickets.map((fallOfWicket) => (
							`${fallOfWicket.wicket}-${fallOfWicket.total} (${getPlayerScorecardName(getPlayerOnTeam(battingTeam, fallOfWicket.batterId))}, ${fallOfWicket.delivery})`
						)).join(", ")}
					</td>
				</tr>

			</table>
			<table className="bowlingInningStats">
				<tr>
					<td></td>
					<td>overs</td>
					<td>runs</td>
					<td>wickets</td>
					<td>dots</td>
					<td>wides</td>
					<td>no balls</td>
				</tr>
				{inning.bowlingScorecard.map((bp) => (
					<tr>
						<td><a className="playerLink" href={'/players/' + bp.bowlerId}> { getPlayerNickname(getPlayerOnTeam(bowlingTeam, bp.bowlerId))}</a></td>
						<td>{ calculateOvers(bp.ballsBowled, 6) }</td>
						<td>{ bp.runsConceded}</td>
						<td>{ bp.wicketsTaken}</td>
						<td>{ bp.dots }</td>
						<td>{ bp.wides}</td>
						<td>{ bp.noballs}</td>
					</tr>
				))}
			</table>
			
		</div>
	)
}

export default InningSummary
