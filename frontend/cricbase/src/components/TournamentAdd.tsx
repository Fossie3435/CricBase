import { useState } from "react";

type TournamentType = "SERIES" | "TOURNAMENT";
type MatchFormat = "FIRST_CLASS" | "LIST_A" | "T20" | "HUNDRED_BALL";
type TeamType = "CLUB" | "INTERNATIONAL";

type Roster = {
    name: string;
    tricode: string;
    organisationId?: number | null;
};

type Edition = {
    name: string;
    season: string;
    type: TournamentType;
    matchFormat: MatchFormat;
    teamType: TeamType;
    rosters: Roster[];
};

function createEmptyEdition(): Edition {
    return {
        name: "",
        season: "",
        type: "SERIES",
        matchFormat: "T20",
        teamType: "INTERNATIONAL",
        rosters: [{ name: "", tricode: "" }]
    };
}

export default function TournamentForm() {
    const [folderName, setFolderName] = useState("");
    const [name, setName] = useState("");
    const [gender, setGender] = useState("");

    const [editions, setEditions] = useState<Edition[]>([
        createEmptyEdition()
    ]);

    function addEdition() {
        setEditions(prev => [...prev, createEmptyEdition()]);
    }

    function addEditionWithPreviousTeams() {
        setEditions(prev => {
            const previous = prev.at(-1);

            if (!previous) {
                return [createEmptyEdition()];
            }

            return [
                ...prev,
                {
                    ...previous,
                    season: "",
                    rosters: structuredClone(previous.rosters)
                }
            ];
        });
    }

    function removeEdition(editionIndex: number) {
        setEditions(prev =>
            prev.filter((_, i) => i !== editionIndex)
        );
    }

    function updateEdition<K extends keyof Edition>(
        editionIndex: number,
        field: K,
        value: Edition[K]
    ) {
        setEditions(prev =>
            prev.map((edition, i) =>
                i === editionIndex
                    ? { ...edition, [field]: value }
                    : edition
            )
        );
    }

    function addRoster(editionIndex: number) {
        setEditions(prev =>
            prev.map((edition, i) =>
                i === editionIndex
                    ? {
                        ...edition,
                        rosters: [
                            ...edition.rosters,
                            { name: "", tricode: "" }
                        ]
                    }
                    : edition
            )
        );
    }

    function removeRoster(editionIndex: number, rosterIndex: number) {
        setEditions(prev =>
            prev.map((edition, i) =>
                i === editionIndex
                    ? {
                        ...edition,
                        rosters: edition.rosters.filter(
                            (_, j) => j !== rosterIndex
                        )
                    }
                    : edition
            )
        );
    }

    function updateRoster(
        editionIndex: number,
        rosterIndex: number,
        field: keyof Roster,
        value: string | number | null
    ) {
        setEditions(prev =>
            prev.map((edition, i) =>
                i === editionIndex
                    ? {
                        ...edition,
                        rosters: edition.rosters.map((roster, j) =>
                            j === rosterIndex
                                ? { ...roster, [field]: value }
                                : roster
                        )
                    }
                    : edition
            )
        );
    }

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();

        const tournament = {
            folderName,
            name,
            gender,
            editions: editions.map(edition => ({
				...edition,
				format: edition.matchFormat,
				teamType: edition.teamType,
				matchFormat: undefined
			}))
        };

        console.log(JSON.stringify(tournament, null, 2));

        const response = await fetch("http://localhost:8080/tournaments", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(tournament)
        });

        if (!response.ok) {
            console.error("Failed to create tournament");
            return;
        }

        console.log("Tournament created");
    }

    return (
        <form onSubmit={handleSubmit}>
            <h1>Create Tournament</h1>

            <label>
                Folder Name
                <input
                    type="text"
                    value={folderName}
                    onChange={e => setFolderName(e.target.value)}
                />
            </label>

            <br />

            <label>
                Name
                <input
                    type="text"
                    value={name}
                    onChange={e => setName(e.target.value)}
                />
            </label>

            <br />

            <label>
                Gender
                <select
                    value={gender}
                    onChange={e => setGender(e.target.value)}
                >
                    <option value="">Select gender</option>
                    <option value="MALE">Men</option>
                    <option value="FEMALE">Women</option>
                    <option value="MIXED">Mixed</option>
                </select>
            </label>

            <hr />

            <h2>Editions</h2>

            {editions.map((edition, editionIndex) => (
                <fieldset key={editionIndex}>
                    <legend>
                        Edition {editionIndex + 1}
                    </legend>

                    <label>
                        Edition Name
                        <input
                            type="text"
                            value={edition.name}
                            onChange={e =>
                                updateEdition(
                                    editionIndex,
                                    "name",
                                    e.target.value
                                )
                            }
                            required
                        />
                    </label>

                    <br />

                    <label>
                        Season
                        <input
                            type="text"
                            value={edition.season}
                            onChange={e =>
                                updateEdition(
                                    editionIndex,
                                    "season",
                                    e.target.value
                                )
                            }
                            required
                        />
                    </label>

                    <br />

                    <label>
                        Type
                        <select
                            value={edition.type}
                            onChange={e =>
                                updateEdition(
                                    editionIndex,
                                    "type",
                                    e.target.value as TournamentType
                                )
                            }
                        >
                            <option value="SERIES">Series</option>
                            <option value="TOURNAMENT">Tournament</option>
                        </select>
                    </label>

                    <br />

                    <label>
                        Match Format
                        <select
                            value={edition.matchFormat}
                            onChange={e =>
                                updateEdition(
                                    editionIndex,
                                    "matchFormat",
                                    e.target.value as MatchFormat
                                )
                            }
                        >
                            <option value="FIRST_CLASS">First Class</option>
                            <option value="LIST_A">List A</option>
                            <option value="T20">T20</option>
                            <option value="HUNDRED_BALL">Hundred Ball</option>
                        </select>
                    </label>

                    <br />

                    <label>
                        Team Type
                        <select
                            value={edition.teamType}
                            onChange={e =>
                                updateEdition(
                                    editionIndex,
                                    "teamType",
                                    e.target.value as TeamType
                                )
                            }
                        >
                            <option value="CLUB">Club</option>
                            <option value="INTERNATIONAL">International</option>
                        </select>
                    </label>

                    <h3>Rosters</h3>

                    {edition.rosters.map((roster, rosterIndex) => (
                        <div key={rosterIndex}>
                            <input
                                type="text"
                                placeholder="Roster name"
                                value={roster.name}
                                onChange={e =>
                                    updateRoster(
                                        editionIndex,
                                        rosterIndex,
                                        "name",
                                        e.target.value
                                    )
                                }
                                required
                            />

                            <input
                                type="text"
                                placeholder="Tricode"
                                value={roster.tricode}
                                onChange={e =>
                                    updateRoster(
                                        editionIndex,
                                        rosterIndex,
                                        "tricode",
                                        e.target.value
                                    )
                                }
                                required
                            />

                            <input
                                type="number"
                                placeholder="Organisation ID"
                                value={roster.organisationId ?? ""}
                                onChange={e =>
                                    updateRoster(
                                        editionIndex,
                                        rosterIndex,
                                        "organisationId",
                                        e.target.value === ""
                                            ? null
                                            : Number(e.target.value)
                                    )
                                }
                            />

                            <button
                                type="button"
                                onClick={() =>
                                    removeRoster(editionIndex, rosterIndex)
                                }
                            >
                                Remove
                            </button>
                        </div>
                    ))}

                    <button
                        type="button"
                        onClick={() => addRoster(editionIndex)}
                    >
                        Add Roster
                    </button>

                    <br />

                    <button
                        type="button"
                        onClick={() => removeEdition(editionIndex)}
                        disabled={editions.length === 1}
                    >
                        Remove Edition
                    </button>
                </fieldset>
            ))}

            <br />

            <button type="button" onClick={addEdition}>
                Add Edition
            </button>

            <button type="button" onClick={addEditionWithPreviousTeams}>
                Add Edition with previous teams
            </button>

            <br />
            <br />

            <button type="submit">
                Create Tournament
            </button>
        </form>
    );
}
