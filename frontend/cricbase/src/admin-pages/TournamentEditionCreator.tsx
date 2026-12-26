import { useState } from "react";

interface TournamentEditionCreatorProps {
    tournamentId: number;
}

interface Roster {
    name: string;
    tricode: string;
}

function TournamentEditionCreator({ tournamentId }: TournamentEditionCreatorProps) {
    const [season, setSeason] = useState("");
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
            season,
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
                    Season
                    <input
                        type="text"
                        value={season}
                        onChange={e => setSeason(e.target.value)}
                        required
                    />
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

