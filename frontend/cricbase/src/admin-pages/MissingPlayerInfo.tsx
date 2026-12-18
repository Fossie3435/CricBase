import { useEffect, useState } from "react" 
import { Player } from "../types/Player";

function MissingPlayerInfo() {
	const [players, setPlayers] = useState<Player[]>([])
	
	useEffect(() => {
		async function getMissingPlayerInfo() {
			const response = await fetch(
			`http://localhost:8080/players/missinginfo`);
			const data = await response.json();
			console.log(data);
			setPlayers(data);
		}
		getMissingPlayerInfo()
	});

	async function handleSubmit(event: React.FormEvent<HTMLFormElement>, player: Player) {
        event.preventDefault();

        const formData = new FormData(event.currentTarget);

        player.battingHandedness = formData.get("battingHandedness") as string;
		player.bowlingHandedness = formData.get("bowlingHandedness") as string;
		player.bowlingStyle = formData.get("bowlingStyle") as string;
        player.role = formData.get("role") as string;
		
		console.log("Submitting Player:");
        console.log(player);
		
		const response = await fetch(
        `http://localhost:8080/players/${player.id}`,
        {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(player)
        }
		);

		if (!response.ok) {
			console.error("Failed to update player profile");
			return;
		} else {
			console.log("Sucessfully Updated Players!");
		}
	}

	
	return (
    <>
        <h1>Players with Missing Info</h1>
        <div>
            {players.map((player) => (
                <div key={player.id}>
                    <h2>{player.name} {player.nickname}</h2>

                    <form id={`playerProfileForm-${player.id}`}>
                        <label htmlFor={`battingHandedness-${player.id}`}>
                            Batting Handedness
                        </label>
                        <select
                            id={`battingHandedness-${player.id}`}
                            name="battingHandedness"
                            defaultValue={player.battingHandedness ?? ""}
                        >
                            <option value="">Select batting handedness</option>
                            <option value="RIGHT">Right-handed</option>
                            <option value="LEFT">Left-handed</option>
                        </select>

                        <label htmlFor={`bowlingHandedness-${player.id}`}>
                            Bowling Handedness
                        </label>
                        <select
                            id={`bowlingHandedness-${player.id}`}
                            name="bowlingHandedness"
                            defaultValue={player.bowlingHandedness ?? ""}
                        >
                            <option value="">Select bowling handedness</option>
                            <option value="RIGHT">Right-arm</option>
                            <option value="LEFT">Left-arm</option>
                            <option value="MIXED">Both</option>
                        </select>

                        <label htmlFor={`bowlingStyle-${player.id}`}>
                            Bowling Style
                        </label>
                        <select
                            id={`bowlingStyle-${player.id}`}
                            name="bowlingStyle"
                            defaultValue={player.bowlingStyle ?? ""}
                        >
                            <option value="">Select bowling style</option>
                            <option value="FAST">Fast</option>
                            <option value="FINGER">Finger Spin</option>
                            <option value="WRIST">Wrist Spin</option>
                        </select>

                        <label htmlFor={`role-${player.id}`}>
                            Player Role
                        </label>
                        <select
                            id={`role-${player.id}`}
                            name="role"
                            defaultValue={player.role ?? ""}
                        >
                            <option value="">Select player role</option>
                            <option value="BATTER">Batter</option>
                            <option value="BOWLER">Bowler</option>
                            <option value="ALL_ROUNDER">All-rounder</option>
                            <option value="WICKET_KEEPER">Wicket-keeper</option>
                        </select>

                        <button type="submit">Save Profile</button>
                    </form>
                </div>
            ))}
        </div>
    </>
);
}

export default MissingPlayerInfo;
