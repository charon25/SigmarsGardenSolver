package org.charon.models;

import org.jetbrains.annotations.NotNull;

import java.util.*;

public class Game {

	private final @NotNull Grid<Element> m_grid;
	private final int[] m_elementCount;
	private final @NotNull Set<Point> m_freePositions;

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
	private Set<Point> getFreePositions(final @NotNull Grid<Element> grid) {
		final Set<Point> freePositions = new HashSet<>();
		for (int y = 0; y < grid.getHeight(); y++) {
			for (int x = 0; x < grid.getWidth(); x++) {
				if (isFreePosition(grid, x, y)) {
					freePositions.add(new Point(x, y));
				}
			}
		}

		return freePositions;
	}

	// endregion

	// region ========== UPDATES

	public MoveData playMove(final @NotNull Move move) {
		final Point pointA = move.a();
		final Point pointB = move.b();

		final Element elementA = m_grid.set(pointA.x(), pointA.y(), null);
		m_elementCount[elementA.ordinal()]--;
		updateFreePositionsAround(pointA);

		if (pointA.equals(pointB)) {
			return new MoveData(pointA, elementA, null, null);
		} else {
			final Element elementB = m_grid.set(pointB.x(), pointB.y(), null);

			m_elementCount[elementB.ordinal()]--;
			updateFreePositionsAround(pointB);

			return new MoveData(pointA, elementA, pointB, elementB);
		}
	}

	public void reverseMove(final @NotNull MoveData moveData) {
		final Point pointA = moveData.pointA();
		final Point pointB = moveData.pointB();

		m_grid.set(pointA.x(), pointA.y(), moveData.elementA());
		m_elementCount[moveData.elementA().ordinal()]++;
		updateFreePositionsAround(pointA);

		if (pointB != null && moveData.elementB() != null) {
			m_grid.set(pointB.x(), pointB.y(), moveData.elementB());
			m_elementCount[moveData.elementB().ordinal()]++;
			updateFreePositionsAround(pointB);
		}
	}

	private void updateFreePositionsAround(final @NotNull Point point) {
		refreshFreePositionAt(point);
		for (final Point neighbor : m_grid.getNeighbors(point)) {
			refreshFreePositionAt(neighbor);
		}
	}

	private void refreshFreePositionAt(final @NotNull Point point) {
		if (isFreePosition(m_grid, point.x(), point.y())) {
			m_freePositions.add(point);
		} else {
			m_freePositions.remove(point);
		}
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
		int i = 0;
		int j = 0;
		for (final Point pointA : m_freePositions) {
			final Element elementA = m_grid.get(pointA);
			if (elementA == Element.GOLD) {
				i++;
				moves.add(new Move(pointA, pointA));
				continue;
			}

			for (final Point pointB : m_freePositions) {
				final Element elementB = m_grid.get(pointB);

				if (!elementA.isMatching(elementB)) continue;
				if (elementA == Element.QUICKSILVER || elementB == Element.QUICKSILVER) {
					if (!isMetalMoveValid(elementA == Element.QUICKSILVER ? elementB : elementA)) continue;
				}
				moves.add(new Move(pointA, pointB));

				j++;
				if (j == i) break;
			}
			i++;
		}

		return moves;
	}

	private boolean isFreePosition(final @NotNull Grid<Element> grid, final int x, final int y) {
		if (!grid.hasElement(x, y)) return false;
		return getMaxConsecutiveEmpty(grid, grid.getNeighbors(x, y)) >= 3;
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
}
