package org.charon.models;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class Game {

	private final @NotNull Grid<Element> m_grid;
	private final int[] m_elementCount;
	private final @NotNull LinkedList<Point> m_freePositions;

	// region ========== INIT

	public Game(final @NotNull Grid<Element> grid) {
		m_grid = grid;
		m_elementCount = countElements(grid);
		m_freePositions = getFreePositions(grid);
	}

	private int @NotNull [] countElements(final @NotNull Grid<Element> grid) {
		final int[] count = new int[Element.values().length];
		for (int y = 0; y < grid.getHeight(); y++) {
			for (int x = 0; x < grid.getWidth(); x++) {
				final Element element = grid.get(x, y);
				if (element == null) continue;

				count[element.ordinal()]++;
			}
		}

		return count;
	}

	@NotNull
	private LinkedList<Point> getFreePositions(final @NotNull Grid<Element> grid) {
		final LinkedList<Point> freePositions = new LinkedList<>();
		for (int y = 0; y < grid.getHeight(); y++) {
			for (int x = 0; x < grid.getWidth(); x++) {
				if (!grid.hasElement(x, y)) continue;

				if (getMaxConsecutiveEmpty(grid, grid.getNeighbors(x, y)) >= 3) {
					freePositions.add(new Point(x, y));
				}
			}
		}

		return freePositions;
	}

	private static int getMaxConsecutiveEmpty(final @NotNull Grid<Element> grid, final Point @NotNull [] neighbors) {
		int consecutiveEmpty = 0;
		int maxConsecutiveEmpty = 0;
		// Cycle twice to properly account for consecutive values between end and start of array
		for (int i = 0; i < 2 * Grid.NEIGHBORS_COUNT; i++) {
			final Point neighbor = neighbors[i >= Grid.NEIGHBORS_COUNT ? i - Grid.NEIGHBORS_COUNT : i];
			if (grid.hasElement(neighbor.x(), neighbor.y())) {
				maxConsecutiveEmpty = Math.max(maxConsecutiveEmpty, consecutiveEmpty);
				consecutiveEmpty = 0;
			} else {
				consecutiveEmpty++;
			}
		}

		return maxConsecutiveEmpty;
	}

	// endregion

	// region ========== HELPER

	public int getElementCount(final @NotNull Element element) {
		return m_elementCount[element.ordinal()];
	}

	public boolean isEmpty() {
		for (final int count : m_elementCount) {
			if (count != 0) return false;
		}

		return true;
	}

	public boolean isInImpossibleState() {
		int oddCountCardinals = 0;
		for (final Element element : Element.CARDINAL_ELEMENTS) {
			if (getElementCount(element) % 2 == 1) {
				oddCountCardinals++;
			}
		}

		return oddCountCardinals > getElementCount(Element.SALT);
	}

	private boolean isMetalMoveValid(final @NotNull Element metal) {
		for (final Element element : Element.METALS) {
			if (element == metal) return true;
			if (getElementCount(element) > 0) return false;
		}

		throw new IllegalArgumentException("Argument of isMetalMoveValid is not metal: " + metal);
	}

	@NotNull
	public List<Move> getLegalMoves() {
		final List<Move> moves = new ArrayList<>(m_freePositions.size());
		for (int i = 0; i < m_freePositions.size(); i++) {
			final Point pointA = m_freePositions.get(i);
			final Element elementA = m_grid.get(pointA);
			if (elementA == Element.GOLD) {
				moves.add(new Move(pointA, pointA));
				continue;
			}

			for (int j = 0; j < i; j++) {
				final Point pointB = m_freePositions.get(j);

				final Element elementB = m_grid.get(pointB);

				// Elements cannot be null as free positions point to valid positions
				if (!elementA.isMatching(elementB)) continue;
				if (elementA == Element.QUICKSILVER || elementB == Element.QUICKSILVER) {
					if (!isMetalMoveValid(elementA == Element.QUICKSILVER ? elementB : elementA)) continue;
				}
				moves.add(new Move(pointA, pointB));
			}
		}

		return moves;
	}

	// endregion
}
