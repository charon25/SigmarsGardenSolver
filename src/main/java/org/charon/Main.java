package org.charon;

import org.charon.models.*;

import java.io.File;
import java.util.List;
import java.util.Optional;

public class Main {

	private static final String IMAGES_FOLDER = "images/";
	private static final String MOVES_FILE = "moves.txt";

	public static void main(final String[] args) {
		if (args.length == 0) {
			System.err.println("No grid passed as arguments");
			return;
		}

		boolean drawImages = false;
		boolean saveMoves = false;
		final String gameRepresentation;
		if ("--images".equals(args[0])) {
			drawImages = true;
			gameRepresentation = args.length >= 2 ? args[1] : null;
		} else if ("--moves".equals(args[0])) {
			saveMoves = true;
			gameRepresentation = args.length >= 2 ? args[1] : null;
		} else {
			gameRepresentation = args[0];
		}

		if (gameRepresentation == null) {
			System.err.println("No grid passed as arguments");
			return;
		}

		final Game game = Game.fromStringRepresentation(gameRepresentation);
		final Optional<List<Move>> moves = Solver.solve(game.copy());
		if (moves.isEmpty()) {
			System.out.println("\nGrid is not solvable");
			System.exit(1);
			return;
		}

		if (drawImages) {
			new File(IMAGES_FOLDER).mkdir();
			Viewer.createGameImages(game, moves.get(), IMAGES_FOLDER);
			System.out.println("\nImages created in '" + IMAGES_FOLDER + "' folder");
		} else if (saveMoves) {
			Saver.saveMoves(moves.get(), MOVES_FILE);
			System.out.println("\nMoves saved in '" + MOVES_FILE + "' file");
		} else {
			System.out.println("\nGrid is solvable in " + moves.get().size() + " moves");
		}
	}
}