import { useState } from "react";

interface TournamentEditionCreatorProps {
    tournamentId: number;
}

interface Roster {
    name: string;
    tricode: string;
}

type MatchFormat = "FIRST_CLASS" | "LIST_A" | "T20" | "HUNDRED_BALL";
type TournamentType = "SERIES" | "TOURNAMENT";
type TeamType = "CLUB" | "INTERNATIONAL";

function TournamentEditionCreator({ tournamentId }: TournamentEditionCreatorProps) {
    const [name, setName] = useState("");
    const [season, setSeason] = useState("");
    const [format, setFormat] = useState<MatchFormat>("T20");
    const [type, setType] = useState<TournamentType>("SERIES");
    const [teamType, setTeamType] = useState<TeamType>("INTERNATIONAL");

    const [rosters, setRosters] = useState<Roster[]>([
        { name: "", tricode: "" }
    ]);

    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    function updateRoster(index: number, field: keyof Roster, value: string) {
        setRosters(prev =>
            prev.map((roster, i) =>
                i === index ? { ...roster, [field]: value } : roster
            )
        );
    }

    function addRoster() {
        setRosters(prev => [...prev, { name: "", tricode: "" }]);
    }

    function removeRoster(index: number) {
        setRosters(prev => prev.filter((_, i) => i !== index));
    }

    async function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setLoading(true);
        setError("");

        const request = {
            tournamentId,
            name,
            season,
            format,
            type,
            teamType,
            rosters
        };

        try {
            const response = await fetch(
                "http://localhost:8080/tournaments/edition",
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(request)
                }
            );

            if (!response.ok) {
                throw new Error(`Request failed: ${response.status}`);
            }

            alert("Tournament edition created!");
        } catch (err) {
            setError(err instanceof Error ? err.message : "An error occurred");
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="tournamentEditionCreator">
            <h1>Add a tournament edition: {tournamentId}</h1>

            <form onSubmit={handleSubmit}>
                <label>
                    Name
                    <input
                        type="text"
                        value={name}
                        onChange={e => setName(e.target.value)}
                        required
                    />
                </label>

                <label>
                    Season
                    <input
                        type="text"
                        value={season}
                        onChange={e => setSeason(e.target.value)}
                        required
                    />
                </label>

                <label>
                    Match Format
                    <select
                        value={format}
                        onChange={e => setFormat(e.target.value as MatchFormat)}
                        required
                    >
                        <option value="FIRST_CLASS">First Class</option>
                        <option value="LIST_A">List A</option>
                        <option value="T20">T20</option>
                        <option value="HUNDRED_BALL">Hundred Ball</option>
                    </select>
                </label>

                <label>
                    Type
                    <select
                        value={type}
                        onChange={e => setType(e.target.value as TournamentType)}
                        required
                    >
                        <option value="SERIES">Series</option>
                        <option value="TOURNAMENT">Tournament</option>
                    </select>
                </label>

                <label>
                    Team Type
                    <select
                        value={teamType}
                        onChange={e => setTeamType(e.target.value as TeamType)}
                        required
                    >
                        <option value="CLUB">Club</option>
                        <option value="INTERNATIONAL">International</option>
                    </select>
                </label>

                <h2>Rosters</h2>

                {rosters.map((roster, index) => (
                    <div key={index} className="rosterForm">
                        <h3>Roster {index + 1}</h3>

                        <label>
                            Name
                            <input
                                type="text"
                                value={roster.name}
                                onChange={e =>
                                    updateRoster(index, "name", e.target.value)
                                }
                                required
                            />
                        </label>

                        <label>
                            Tricode
                            <input
                                type="text"
                                value={roster.tricode}
                                onChange={e =>
                                    updateRoster(index, "tricode", e.target.value)
                                }
                                required
                            />
                        </label>

                        <button
                            type="button"
                            onClick={() => removeRoster(index)}
                            disabled={rosters.length === 1}
                        >
                            Remove roster
                        </button>
                    </div>
                ))}

                <button type="button" onClick={addRoster}>
                    Add roster
                </button>

                {error && <p className="error">{error}</p>}

                <button type="submit" disabled={loading}>
                    {loading ? "Creating..." : "Create edition"}
                </button>
            </form>
        </div>
    );
}

export default TournamentEditionCreator;
