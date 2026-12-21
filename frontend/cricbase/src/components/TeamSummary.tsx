import { TeamSummary } from "../types/Match";
import { getPlayerNickname } from "../utils/playerUtils";

interface TeamSummaryProps {
	team: TeamSummary;
}

function TeamSummaryComponent({team}: TeamSummaryProps) {
	return (
		<div className="TeamSummary">
			<h3>{team.name}</h3>
			{team.players.map((player) => (
				<h4><a className="playerLink" href={"/players/" + player.id}>{getPlayerNickname(player)}</a></h4>
			))}
		</div>
	)
}

export default TeamSummaryComponent
