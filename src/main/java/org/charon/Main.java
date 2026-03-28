package org.charon;

import org.charon.models.*;

public class Main {
	public static void main(final String[] args) {
		if (args.length == 0) {
			System.err.println("No grid passed as arguments");
			return;
		}

		final Game game = Game.fromStringRepresentation(args[0]);
		Solver.solve(game.copy())
				.ifPresent(moves -> Viewer.createGameImages(game, moves, "images/"));
	}
}