import { useEffect, useState } from "react";
import { CombinedStats } from "../types/Statline";
import BattingStatsBlock from "./BattingStatsBlock";
import BowlingStatsBlock from "./BowlingStatsBlock";
import "./StatsTable.css";

interface PlayerStatsBlockProps {
    id: string;
}

const statTypes = [
    { label: "Test", matchFormat: "FIRST_CLASS", teamType: "INTERNATIONAL" },
    { label: "ODI", matchFormat: "LIST_A", teamType: "INTERNATIONAL" },
    { label: "T20I", matchFormat: "T20", teamType: "INTERNATIONAL" },
    { label: "Franchise", matchFormat: "T20", teamType: "CLUB" },
    { label: "List A", matchFormat: "LIST_A", teamType: "CLUB" },
    { label: "First Class", matchFormat: "FIRST_CLASS", teamType: "CLUB" },
];

function PlayerStatsBlock({ id }: PlayerStatsBlockProps) {
    const [stats, setStats] = useState<CombinedStats | null>(null);
    const [selectedTab, setSelectedTab] = useState(0);
    const [loading, setLoading] = useState(true);

    const selectedStats = statTypes[selectedTab];

    useEffect(() => {
        async function getPlayer() {
            setLoading(true);

            try {
                const response = await fetch(
                    `http://localhost:8080/stats/players/${id}?matchFormat=${selectedStats.matchFormat}&teamType=${selectedStats.teamType}`
                );

                if (!response.ok) {
                    throw new Error("Failed to fetch player statistics");
                }

                const data = await response.json();
                setStats(data);
            } catch (error) {
                console.error(error);
                setStats(null);
            } finally {
                setLoading(false);
            }
        }

        getPlayer();
    }, [id, selectedTab]);

    return (
        <div className="stats">
            <div className="stats-tabs">
                {statTypes.map((tab, index) => (
                    <button
                        key={tab.label}
                        className={`stats-tab ${selectedTab === index ? "active" : ""}`}
                        onClick={() => setSelectedTab(index)}
                    >
                        {tab.label}
                    </button>
                ))}
            </div>

            {loading ? (
                <p>Loading...</p>
            ) : stats ? (
                <>
                    <BattingStatsBlock
                        battingStats={stats.battingStats}
                        careerBatting={stats.careerBatting}
                    />

                    <BowlingStatsBlock
                        bowlingStats={stats.bowlingStats}
                        careerBowling={stats.careerBowling}
                    />
                </>
            ) : (
                <p>No statistics available.</p>
            )}
        </div>
    );
}

export default PlayerStatsBlock;
