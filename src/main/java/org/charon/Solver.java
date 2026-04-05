package org.charon;

import org.charon.models.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public final class Solver {
	private Solver() {}

	public static Optional<List<Move>> solve(final @NotNull Game game) {
		final List<Move> moves = new ArrayList<>(game.necessaryMoveCount());
		final boolean solvable = exploreMoves(game, moves, new HashMap<>());
		return solvable ? Optional.of(moves) : Optional.empty();
	}

	@NotNull
	private static Boolean exploreMoves(final @NotNull Game game, final @NotNull List<Move> playedMoves,
										final @NotNull Map<Grid<Element>, Boolean> cache) {
		if (game.isEmpty()) return true;
		if (game.isInImpossibleState()) return false;
		final Boolean cachedResult = cache.get(game.getGrid());
		if (cachedResult != null) return cachedResult;

		final List<Move> legalMoves = game.getLegalMoves();
		Boolean solved = Boolean.FALSE;
		for (final Move move : legalMoves) {
			final MoveData moveData = game.playMove(move);
			playedMoves.add(move);

			if (exploreMoves(game, playedMoves, cache)) {
				solved = Boolean.TRUE;
				break;
			}

			playedMoves.removeLast();
			game.reverseMove(moveData);
		}

		cache.put(game.getGrid().copy(), solved);
		return solved;
	}
}
