package org.charon.models;

import org.jetbrains.annotations.NotNull;

import java.util.*;

public class Game {

	private static final String ROW_SEPARATOR = ";";
	private static final String COLUMN_SEPARATOR = ",";
	private static final String NO_ELEMENT = "X";

	private final @NotNull Grid<Element> m_grid;
	private final int[] m_elementCount;
	private final @NotNull Set<Point> m_freePositions;

	// region ========== INIT

	/**
	 * This will copy the given {@link Grid} and act on the copy.
	 */
	public Game(final @NotNull Grid<Element> grid) {
		m_grid = grid.copy();
		m_elementCount = countElements(m_grid);
		m_freePositions = getFreePositions(m_grid);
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

	@NotNull
	public static Game fromStringRepresentation(final @NotNull String string) {
		final String[] rows = string.split(ROW_SEPARATOR);
		// Add +2 to includes empty rows and columns around the playing field
		final int height = rows.length + 2;
		final int width = rows[0].split(COLUMN_SEPARATOR).length + 2;

		final Grid<Element> grid = new Grid<>(width, height);
		for (int y = 0; y < rows.length; y++) {
			final String[] elements = rows[y].split(COLUMN_SEPARATOR);
			for (int x = 0; x < elements.length; x++) {
				grid.set(x + 1, y + 1, NO_ELEMENT.equals(elements[x]) ? null : Element.valueOf(elements[x]));
			}
		}

		return new Game(grid);
	}

	@NotNull
	public Game copy() {
		return new Game(m_grid);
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

	public int getWidth() {
		return m_grid.getWidth();
	}

	public int getHeight() {
		return m_grid.getHeight();
	}

	public @NotNull Grid<Element> getGrid() {
		return m_grid;
	}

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
		int totalCardinals = 0;
		for (final Element element : Element.CARDINAL_ELEMENTS) {
			final int elementCount = getElementCount(element);
			if (elementCount % 2 == 1) {
				oddCountCardinals++;
			}
			totalCardinals += elementCount;
		}

		int totalMetalCount = getElementCount(Element.METALS[0]);
		for (int i = 1; i < Element.METALS.length; i++) {
			final int count = getElementCount(Element.METALS[i]);
			if (count < getElementCount(Element.METALS[i - 1])) return true;
			totalMetalCount += count;
		}

		final int saltCount = getElementCount(Element.SALT);
		return oddCountCardinals > saltCount
				|| (totalCardinals + saltCount) % 2 == 1
				|| getElementCount(Element.MORS) != getElementCount(Element.VITAE)
				|| getElementCount(Element.QUICKSILVER) != totalMetalCount;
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
		for (final Point pointA : m_freePositions) {
			final Element elementA = m_grid.get(pointA);
			if (elementA == Element.GOLD) {
				i++;
				if (getElementCount(Element.SILVER) == 0) {
					moves.add(new Move(pointA, pointA));
				}
				continue;
			}

			int j = 0;
			for (final Point pointB : m_freePositions) {
				if (j == i) break;
				j++;

				final Element elementB = m_grid.get(pointB);

				if (!elementA.isMatching(elementB)) continue;
				if (elementA == Element.QUICKSILVER || elementB == Element.QUICKSILVER) {
					if (!isMetalMoveValid(elementA == Element.QUICKSILVER ? elementB : elementA)) continue;
				}
				moves.add(new Move(pointA, pointB));

			}
			i++;
		}

		return moves;
	}

	private static boolean isFreePosition(final @NotNull Grid<Element> grid, final int x, final int y) {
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

	public int necessaryMoveCount() {
		int size = 0;
		for (final int count : m_elementCount) {
			size += count;
		}

		return (size + 1) / 2;
	}

	public void forEachElement(final @NotNull ElementFunction function) {
		for (int y = 0; y < m_grid.getHeight(); y++) {
			for (int x = 0; x < m_grid.getWidth(); x++) {
				if (!m_grid.hasElement(x, y)) continue;

				function.apply(x, y, m_grid.get(x, y), m_freePositions.contains(new Point(x, y)));
			}
		}
	}

	public String getStringRepresentation() {
		final StringBuilder sb = new StringBuilder();
		for (int y = 1; y < getHeight() - 1; y++) {
			for (int x = 1; x < getWidth() - 1; x++) {
				final Element element = m_grid.get(x, y);
				sb.append(element == null ? NO_ELEMENT : element.name());
				sb.append(COLUMN_SEPARATOR);
			}
			sb.deleteCharAt(sb.length() - 1);
			sb.append(ROW_SEPARATOR);
		}
		sb.deleteCharAt(sb.length() - 1);
		return sb.toString();
	}

	// endregion

	@FunctionalInterface
	public interface ElementFunction {
		void apply(final int x, final int y, final @NotNull Element element, final boolean free);
	}
}
