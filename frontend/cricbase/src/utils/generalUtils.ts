export function calculateOvers(balls: number, ballsPerOver: number): string {
	var overs: string = Math.floor(balls / ballsPerOver).toString();
	
	var extraBalls = (balls % ballsPerOver);

	if (extraBalls) {
		overs += "." + extraBalls;
	}
	return overs;
}
