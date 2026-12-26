import { BowlingStatline } from "../types/Statline";
import "./StatsTable.css";
import { getShortBowlingPeformanceSummary } from '../utils/bowlingPerformance';
import { calculateOvers } from "../utils/generalUtils";
import { useState } from "react";
import React from "react";

interface BowlingStatProps {
    bowlingStats: BowlingStatline[];
    careerBowling: BowlingStatline;
}

function BowlingStatsBlock({ bowlingStats, careerBowling }: BowlingStatProps) {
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
                <colgroup>
                    <col style={{ width: "8%" }} />
                    <col style={{ width: "10%" }} />
                    <col span={12} />
                </colgroup>

                <thead>
                    <tr>
                        <th>Year</th>
                        <th>Events</th>
                        <th>Teams</th>
                        <th>Mat</th>
                        <th>Inn</th>
                        <th>Overs</th>
                        <th>Avg</th>
                        <th>Wkts</th>
                        <th>ER</th>
                        <th>Best</th>
                        <th>Ms</th>
                        <th>Wds</th>
                        <th>NBs</th>
						<th>5ws</th>
						<th>10ws</th>
                    </tr>
                </thead>

                <tbody>
                    {bowlingStats.map((stat) => {
                        const expanded = expandedSeasons.includes(stat.year);

                        return (
                            <React.Fragment key={stat.year}>
                                {/* Season summary row */}
                                <tr
                                    className="seasonRow"
                                    onClick={() => toggleSeason(stat.year)}
                                >
                                    <td>
                                        <div className="seasonCell">
                                            <span className="expandIcon">
                                                {expanded ? "▼" : "▶"}
                                            </span>
                                            <span>{stat.year}</span>
                                        </div>
                                    </td>
                                    <td>{stat.tournamentStats.length}</td>
                                    <td>{stat.tournamentStats.at(0)?.rosterTricode}</td>
                                    <td>{stat.matches}</td>
                                    <td>{stat.innings}</td>
                                    <td>{calculateOvers(stat.ballsBowled, 6)}</td>
                                    <td>{stat.average.toFixed(2)}</td>
                                    <td>{stat.wickets}</td>
                                    <td>{stat.economyRate.toFixed(2)}</td>
                                    <td>{getShortBowlingPeformanceSummary(stat.best)}</td>
                                    <td>{stat.maidens}</td>
                                    <td>{stat.wides}</td>
                                    <td>{stat.noBalls}</td>
									<td>{stat.fiveWicketHauls}</td>
									<td>{stat.tenWicketHauls}</td>
                                </tr>

                                {/* Event rows */}
                                {expanded && stat.tournamentStats.map((event) => (
                                    <tr
                                        key={event.tournamentEditionId}
                                        className="eventRow"
                                    >
                                        <td colSpan={2}>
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
                                        <td>{calculateOvers(event.ballsBowled, 6)}</td>
                                        <td>{event.average.toFixed(2)}</td>
                                        <td>{event.wickets}</td>
                                        <td>{event.economyRate.toFixed(2)}</td>
                                        <td>{getShortBowlingPeformanceSummary(event.best)}</td>
                                        <td>{event.maidens}</td>
                                        <td>{event.wides}</td>
                                        <td>{event.noBalls}</td>
										<td>{event.fiveWicketHauls}</td>
										<td>{event.tenWicketHauls}</td>
                                    </tr>
                                ))}
                            </React.Fragment>
                        );
                    })}

                    {/* Career summary */}
                    <tr className="careerBowling">
                        <td colSpan={3}>
                            <span className="careerLabel">Career</span>
                        </td>
                        <td>{careerBowling.matches}</td>
                        <td>{careerBowling.innings}</td>
                        <td>{calculateOvers(careerBowling.ballsBowled, 6)}</td>
                        <td>{careerBowling.average.toFixed(2)}</td>
                        <td>{careerBowling.wickets}</td>
                        <td>{careerBowling.economyRate.toFixed(2)}</td>
                        <td>{getShortBowlingPeformanceSummary(careerBowling.best)}</td>
                        <td>{careerBowling.maidens}</td>
                        <td>{careerBowling.wides}</td>
                        <td>{careerBowling.noBalls}</td>
						<td>{careerBowling.fiveWicketHauls}</td>
						<td>{careerBowling.tenWicketHauls}</td>
                    </tr>
                </tbody>
            </table>
        </div>
    );
}

export default BowlingStatsBlock;
