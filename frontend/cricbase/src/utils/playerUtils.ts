import { Player} from '../types/Player';
import { TeamSummary } from '../types/Match'

export function getPlayerOnTeam(team: TeamSummary, playerId: string | undefined): Player  {
	const player = team.players.find((player) => player.id === playerId);

	if (player === undefined) {
		throw new Error(`Player ${playerId} not found on team ${team.name}`);
	}

	return player;
}

export function getPlayerNickname(player: Player | null): string {
	if (player == null) {
		return "unknown";
	}
	if (player.nickname != null) {
		return player.nickname;
	} 
	return player.name;
}

export function getPlayerScorecardName(player: Player | null): string {
	if (player == null) {
		return "unknown";
	}
	if (player.scorecardName != null) {
		return player.scorecardName;
	} 
	return player.name;
}


