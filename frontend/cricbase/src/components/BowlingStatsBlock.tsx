import { BowlingStatline } from "../types/Statline";
import "./StatsTable.css";
import { getShortBowlingPeformanceSummary } from '../utils/bowlingPerformance';
import { useState } from "react";
import React from "react";

interface BowlingStatProps {
    bowlingStats: BowlingStatline[]
}

function BowlingStatsBlock({ bowlingStats }: BowlingStatProps) {
    const [expandedSeasons, setExpandedSeasons] = useState<string[]>([]);

    function toggleSeason(season: string) {
        setExpandedSeasons((prev) =>
            prev.includes(season)
                ? prev.filter((s) => s !== season)
                : [...prev, season]
        );
    }

    if (bowlingStats == null || bowlingStats.length === 0) {
        return <></>;
    }

    return (
        <div className="BowlingStatsBlock">
            <h2>Bowling</h2>

            <table className="stats-table">
                <thead>
                    <tr>
                        <th>Season</th>
                        <th>Events</th>
                        <th>Teams</th>
                        <th>Matches</th>
                        <th>Innings</th>
                        <th>Economy</th>
                        <th>Average</th>
                        <th>Wickets</th>
                        <th>Balls</th>
                        <th>Runs</th>
                        <th>Best</th>
                        <th>Maidens</th>
                        <th>4s</th>
                        <th>Wides</th>
                        <th>No Balls</th>
                    </tr>
                </thead>

                <tbody>
                    {bowlingStats.map((stat) => {
                        const expanded = expandedSeasons.includes(stat.season);

                        return (
                            <React.Fragment key={stat.season}>
                                <tr
                                    className="seasonRow"
                                    onClick={() => toggleSeason(stat.season)}
                                >
                                    <td>
                                        {expanded ? "▼" : "▶"} {stat.season}
                                    </td>
                                    <td>{stat.tournamentStats.length}</td>
                                    <td>{stat.tournamentStats.at(0)?.rosterTricode}</td>
                                    <td>{stat.matches}</td>
                                    <td>{stat.innings}</td>
                                    <td>{stat.economyRate.toFixed(2)}</td>
                                    <td>{stat.average.toFixed(2)}</td>
                                    <td>{stat.wickets}</td>
                                    <td>{stat.ballsBowled}</td>
                                    <td>{stat.runsConceded}</td>
                                    <td>{getShortBowlingPeformanceSummary(stat.best)}</td>
                                    <td>{stat.maidens}</td>
                                    <td>{stat.foursConceded}</td>
                                    <td>{stat.wides}</td>
                                    <td>{stat.noBalls}</td>
                                </tr>

                                {expanded && (
                                    <tr className="expandedSeasonRow">
                                        <td colSpan={15}>
                                            <table className="stats-table eventStatsTable">
                                                <thead>
                                                    <tr>
                                                        <th>Event</th>
                                                        <th>Team</th>
                                                        <th>Matches</th>
                                                        <th>Innings</th>
                                                        <th>Economy</th>
                                                        <th>Average</th>
                                                        <th>Wickets</th>
                                                        <th>Balls</th>
                                                        <th>Runs</th>
                                                        <th>Best</th>
                                                        <th>Maidens</th>
                                                        <th>4s</th>
                                                        <th>Wides</th>
                                                        <th>No Balls</th>
                                                    </tr>
                                                </thead>

                                                <tbody>
                                                    {stat.tournamentStats.map((event) => (
                                                        <tr key={event.tournamentEditionId}>
                                                            <td>
                                                                <span className="eventName">
                                                                    {event.tournamentEditionName}
                                                                </span>
                                                            </td>
                                                            <td>
                                                                <a href={`/rosters/${event.rosterId}`}>
                                                                    {event.rosterTricode}
                                                                </a>
                                                            </td>
                                                            <td>{event.matches}</td>
                                                            <td>{event.innings}</td>
                                                            <td>{event.economyRate.toFixed(2)}</td>
                                                            <td>{event.average.toFixed(2)}</td>
                                                            <td>{event.wickets}</td>
                                                            <td>{event.ballsBowled}</td>
                                                            <td>{event.runsConceded}</td>
                                                            <td>{getShortBowlingPeformanceSummary(event.best)}</td>
                                                            <td>{event.maidens}</td>
                                                            <td>{event.foursConceded}</td>
                                                            <td>{event.wides}</td>
                                                            <td>{event.noBalls}</td>
                                                        </tr>
                                                    ))}
                                                </tbody>
                                            </table>
                                        </td>
                                    </tr>
                                )}
                            </React.Fragment>
                        );
                    })}
                </tbody>
            </table>
        </div>
    );
}

export default BowlingStatsBlock;
