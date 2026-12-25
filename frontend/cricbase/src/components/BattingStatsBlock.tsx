import { BattingStatline } from "../types/Statline";
import "./StatsTable.css";
import { getShortBattingPerformanceSummary } from '../utils/battingPerformance';
import { useState } from "react";
import React from "react";

interface BattingStatProps {
	battingStats: BattingStatline[]
	careerBatting: BattingStatline
}


function BattingStatsBlock( {battingStats, careerBatting} : BattingStatProps) {
	const [expandedSeasons, setExpandedSeasons] = useState<string[]>([]);
	function toggleSeason(season: string) {
		setExpandedSeasons((prev) =>
			prev.includes(season)
				? prev.filter((s) => s !== season)
				: [...prev, season]
		);
	}
	if(battingStats == null || battingStats.length == 0) {
		return <></>;
	}
	
	return (
	<div className="BattingStatsBlock">
		<h2>Batting</h2>

		<table className="stats-table">
			<colgroup>
				<col style={{ width: "8%" }} />
				<col style={{ width: "10%" }} />
				<col span={13} />
			</colgroup>
			<thead>
				<tr>
					<th>Season</th>
					<th>Events</th>
					<th>Teams</th>
					<th>Mat</th>
					<th>Inn</th>
					<th>NO</th>
					<th>Avg</th>
					<th>SR</th>
					<th>Rs</th>
					<th>Bs</th>
					<th>Best</th>
					<th>50s</th>
					<th>100s</th>
					<th>4s</th>
					<th>6s</th>
				</tr>
			</thead>

			<tbody>
    {battingStats.map((stat) => {
    const expanded = expandedSeasons.includes(stat.season);

    return (
        <React.Fragment key={stat.season}>
            {/* Season summary row */}
            <tr
                className="seasonRow"
                onClick={() => toggleSeason(stat.season)}
            >
                <td>
                    <div className="seasonCell">
						<span className="expandIcon">
							{expanded ? "▼" : "▶"}
						</span>
						<span>{stat.season}</span>
					</div>
                </td>
                <td>{stat.tournamentStats.length}</td>
                <td>{stat.tournamentStats.at(0)?.rosterTricode}</td>
                <td>{stat.matches}</td>
                <td>{stat.innings}</td>
                <td>{stat.innings - stat.dismissals}</td>
                <td>{stat.average.toFixed(2)}</td>
                <td>{stat.strikeRate.toFixed(0)}</td>
                <td>{stat.runs}</td>
                <td>{stat.ballsFaced}</td>
                <td>{getShortBattingPerformanceSummary(stat.best)}</td>
                <td>{stat.fifties}</td>
                <td>{stat.centuries}</td>
                <td>{stat.fours}</td>
                <td>{stat.sixes}</td>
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
                    <td>{event.innings - event.dismissals}</td>
                    <td>{event.average.toFixed(2)}</td>
                    <td>{event.strikeRate.toFixed(0)}</td>
                    <td>{event.runs}</td>
                    <td>{event.ballsFaced}</td>
                    <td>{getShortBattingPerformanceSummary(event.best)}</td>
                    <td>{event.fifties}</td>
                    <td>{event.centuries}</td>
                    <td>{event.fours}</td>
                    <td>{event.sixes}</td>
                </tr>
            ))}
        </React.Fragment>
    );
})}
			<tr className="careerBatting">
				<td colSpan={3}><span className="careerLabel">Career</span></td>
				<td>{careerBatting.matches}</td>
				<td>{careerBatting.innings}</td>
				<td>{careerBatting.innings-careerBatting.dismissals}</td>
				<td>{careerBatting.average.toFixed(2)}</td>
				<td>{careerBatting.strikeRate.toFixed(0)}</td>
				<td>{careerBatting.runs}</td>
				<td>{careerBatting.ballsFaced}</td>
				<td>{getShortBattingPerformanceSummary(careerBatting.best)}</td>
				<td>{careerBatting.fifties}</td>
				<td>{careerBatting.centuries}</td>
				<td>{careerBatting.fours}</td>
				<td>{careerBatting.sixes}</td>
			</tr>

</tbody>
		</table>
	</div>
	)
}

export default BattingStatsBlock
