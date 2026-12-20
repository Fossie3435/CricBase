import { useState } from "react";

interface TournamentEditionAlias {
    alias: string;
    folderName: string;
    tournamentId: number;
    matchNumberStart: number | null;
    matchNumberEnd: number | null;
    requiredTeams: string[];
}

export default function TournamentAlias() {
    const [form, setForm] = useState<TournamentEditionAlias>({
        alias: "",
        folderName: "",
        tournamentId: 1,
        matchNumberStart: null,
        matchNumberEnd: null,
        requiredTeams: []
    });

    const [teamInput, setTeamInput] = useState("");
    const [error, setError] = useState("");
    const [success, setSuccess] = useState(false);
    const [loading, setLoading] = useState(false);

    function updateField<K extends keyof TournamentEditionAlias>(
        field: K,
        value: TournamentEditionAlias[K]
    ) {
        setForm(prev => ({ ...prev, [field]: value }));
    }

    function addTeam() {
        const team = teamInput.trim();

        if (!team || form.requiredTeams.includes(team)) return;

        updateField("requiredTeams", [...form.requiredTeams, team]);
        setTeamInput("");
    }

    function removeTeam(team: string) {
        updateField(
            "requiredTeams",
            form.requiredTeams.filter(t => t !== team)
        );
    }

    async function handleSubmit(e: React.FormEvent) {
        e.preventDefault();
        setLoading(true);
        setError("");
        setSuccess(false);

        try {
            const response = await fetch("http://localhost:8080/tournaments/edition/alias", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(form)
            });

            if (!response.ok) {
                throw new Error(`Request failed: ${response.status}`);
            }

            setSuccess(true);
        } catch (err) {
            setError(err instanceof Error ? err.message : "Something went wrong");
        } finally {
            setLoading(false);
        }
    }

    return (
        <main className="tournamentAlias">
            <h1>Tournament Alias</h1>

            <form onSubmit={handleSubmit}>
                <div className="formGroup">
                    <label htmlFor="alias">Alias</label>
                    <input
                        id="alias"
                        value={form.alias}
                        onChange={e => updateField("alias", e.target.value)}
                        required
                    />
                </div>

                <div className="formGroup">
                    <label htmlFor="folderName">Folder Name</label>
                    <input
                        id="folderName"
                        value={form.folderName}
                        onChange={e => updateField("folderName", e.target.value)}
                        required
                    />
                </div>

                <div className="formGroup">
                    <label htmlFor="tournamentId">Tournament ID</label>
                    <input
                        id="tournamentId"
                        type="number"
                        min="1"
                        value={form.tournamentId}
                        onChange={e => updateField("tournamentId", Number(e.target.value))}
                        required
                    />
                </div>

                <div className="formRow">
                    <div className="formGroup">
                        <label htmlFor="matchNumberStart">Match Number Start</label>
                        <input
                            id="matchNumberStart"
                            type="number"
                            value={form.matchNumberStart ?? ""}
                            onChange={e => updateField(
                                "matchNumberStart",
                                e.target.value === "" ? null : Number(e.target.value)
                            )}
                        />
                    </div>

                    <div className="formGroup">
                        <label htmlFor="matchNumberEnd">Match Number End</label>
                        <input
                            id="matchNumberEnd"
                            type="number"
                            value={form.matchNumberEnd ?? ""}
                            onChange={e => updateField(
                                "matchNumberEnd",
                                e.target.value === "" ? null : Number(e.target.value)
                            )}
                        />
                    </div>
                </div>

                <div className="formGroup">
                    <label>Required Teams</label>

                    <div className="teamInput">
                        <input
                            value={teamInput}
                            onChange={e => setTeamInput(e.target.value)}
                            placeholder="Enter team name"
                            onKeyDown={e => {
                                if (e.key === "Enter") {
                                    e.preventDefault();
                                    addTeam();
                                }
                            }}
                        />
                        <button type="button" onClick={addTeam}>
                            Add
                        </button>
                    </div>

                    <div className="teamList">
                        {form.requiredTeams.map(team => (
                            <div className="teamItem" key={team}>
                                <span>{team}</span>
                                <button
                                    type="button"
                                    onClick={() => removeTeam(team)}
                                >
                                    ×
                                </button>
                            </div>
                        ))}
                    </div>
                </div>

                {error && <p className="error">{error}</p>}
                {success && <p className="success">Alias submitted successfully.</p>}

                <button type="submit" disabled={loading}>
                    {loading ? "Submitting..." : "Create Alias"}
                </button>
            </form>
        </main>
    );
}
