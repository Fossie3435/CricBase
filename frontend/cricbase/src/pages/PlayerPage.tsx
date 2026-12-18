import { useParams } from "react-router-dom"
import { getBattingRole, getBowlingHandedness, getPlayerBowlingStyle, getPlayerHandedness, getRole, Player } from "../types/Player";
import  PlayerStatsBlock  from "../components/PlayerStatsBlock";
import { useState, useEffect } from "react";

function PlayerPage() {
	const { id } = useParams<{id: string}>();

	const [player, setPlayer] = useState<Player | null>(null);
	
	useEffect(() => {
		async function getPlayer() {
			const response = await fetch(
				`http://localhost:8080/players/${id}`
			);
			const data = await response.json();
			
			setPlayer(data)
		}

		getPlayer()
	}, [id]);
	if(!id) {
		return <p>Invalid Player ID </p>;
	}
	if(!player) {
		return <p>Loading...</p>;
	}
	console.log(player);
	return ( 
		<div className="playerPage">
			<h1>{player.nickname}</h1>
			<h3><i>{player.name}</i></h3>
			<h3>{getRole(player)}</h3>
			<h3>{getPlayerHandedness(player)}</h3>
			<h4>Bowling: {getPlayerBowlingStyle(player)}</h4>
			<h4>Batting: {getBattingRole(player)} </h4>
			<PlayerStatsBlock id={id}/>
		</div>
	)
}

export default PlayerPage
