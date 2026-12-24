import { BattingStatline } from "../types/Statline";
import "./StatsTable.css";
import { getShortBattingPerformanceSummary } from '../utils/battingPerformance';
import { useState } from "react";

interface BattingStatProps {
	battingStats: BattingStatline[]
}


function BattingStatsBlock( {battingStats} : BattingStatProps) {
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
			<thead>
				<tr>
					<th>Season</th>
					<th>Events</th>
					<th>Teams</th>
					<th>Matches</th>
					<th>Innings</th>
					<th>Not Outs</th>
					<th>Average</th>
					<th>Strike Rate</th>
					<th>Runs</th>
					<th>Balls</th>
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
            <>
                <tr
                    key={stat.season}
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

                {expanded && (
                    <tr className="expandedSeasonRow">
                        <td colSpan={13}>
                            <table className="stats-table eventStatsTable">
                                <thead>
                                    <tr>
                                        <th>Event</th>
                                        <th>Team</th>
                                        <th>Matches</th>
                                        <th>Innings</th>
                                        <th>Not Outs</th>
                                        <th>Average</th>
                                        <th>Strike Rate</th>
                                        <th>Runs</th>
                                        <th>Balls</th>
                                        <th>Best</th>
										<th>50s</th>
										<th>100s</th>
                                        <th>4s</th>
                                        <th>6s</th>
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
                                            <td><a href={`/rosters/${event.rosterId}`}>{event.rosterTricode}</a></td>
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
                                </tbody>
                            </table>
                        </td>
                    </tr>
                )}
            </>
        );
    })}
</tbody>
		</table>
	</div>
	)
}

export default BattingStatsBlock
