import { Player, getRole, getPlayerHandedness, getPlayerBowlingStyle, getBattingRole } from "../types/Player";

interface PlayerInfoProps {
	player: Player;
}

function PlayerInfo({player}: PlayerInfoProps) {
	return (
		<div className="playerInfo">
			<h3>{getRole(player)}</h3>
			<h3>{getPlayerHandedness(player)}</h3>
			<h4>Bowling: {getPlayerBowlingStyle(player)}</h4>
			<h4>Batting: {getBattingRole(player)} </h4>
		</div>
	)
}

export default PlayerInfo



