import { useState } from "react";

interface TournamentEditionMatchCreatorProps {
    id: string;
}

function TournamentEditionMatchCreator({ id }: TournamentEditionMatchCreatorProps) {
    const [matchPath, setMatchPath] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState(false);

    const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();

        setLoading(true);
        setError(null);
        setSuccess(false);

        try {
            const response = await fetch(
                `http://localhost:8080/tournaments/edition/${id}`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "text/plain"
                    },
                    body: matchPath
                }
            );

            if (!response.ok) {
                throw new Error(
                    `Failed to add match (${response.status}: ${response.statusText})`
                );
            }

            setSuccess(true);
            setMatchPath("");
        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "An unexpected error occurred."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="match-creator">
            <h1>Add a match to edition {id}</h1>

            <form onSubmit={handleSubmit}>
                <div className="form-group">
                    <label htmlFor="matchPath">Match path</label>

                    <input
                        id="matchPath"
                        type="text"
                        value={matchPath}
                        onChange={(e) => setMatchPath(e.target.value)}
                        placeholder="Enter match JSON path..."
                        required
                    />
                </div>

                <button type="submit" disabled={loading}>
                    {loading ? "Adding match..." : "Add match"}
                </button>
            </form>

            {error && (
                <p className="error">{error}</p>
            )}

            {success && (
                <p className="success">Match added successfully!</p>
            )}
        </div>
    );
}

export default TournamentEditionMatchCreator;
