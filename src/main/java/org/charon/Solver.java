package org.charon;

import org.charon.models.*;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Solver {
	private Solver() {}

	public static Optional<List<Move>> solve(final @NotNull Game game) {
		final List<Move> moves = new ArrayList<>(game.necessaryMoveCount());
		final boolean solvable = exploreMoves(game, moves);
		return solvable ? Optional.of(moves) : Optional.empty();
	}

	private static boolean exploreMoves(final @NotNull Game game, final @NotNull List<Move> playedMoves) {
		if (game.isEmpty()) return true;
		if (game.isInImpossibleState()) return false;

		final List<Move> legalMoves = game.getLegalMoves();
		for (final Move move : legalMoves) {
			final MoveData moveData = game.playMove(move);
			playedMoves.add(move);

			if (exploreMoves(game, playedMoves)) return true;

			playedMoves.removeLast();
			game.reverseMove(moveData);
		}

		return false;
	}
}
