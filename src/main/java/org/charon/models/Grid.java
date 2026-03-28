package org.charon.models;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * See <a href="https://www.redblobgames.com/grids/hexagons/">this page</a>.
 */
public class Grid<T> {

	public static final int NEIGHBORS_COUNT = 6;

	private final Object @NotNull [][] m_grid;

	public Grid(final int width, final int height) {
		m_grid = new Object[height][width];
	}

	public Grid<T> copy() {
		final Grid<T> copy = new Grid<>(getWidth(), getHeight());
		for (int y = 0; y < m_grid.length; y++) {
			for (int x = 0; x < m_grid[y].length; x++) {
				copy.m_grid[y][x] = m_grid[y][x];
			}
		}

		return copy;
	}

	public int getWidth() {
		return m_grid.length == 0 ? 0 : m_grid[0].length;
	}

	public int getHeight() {
		return m_grid.length;
	}

	boolean hasElement(final int x, final int y) {
		if (x < 0 || x >= getWidth() || y < 0 || y >= getHeight()) return false;
		return m_grid[y][x] != null;
	}

	public boolean hasElement(final @NotNull Point point) {
		return hasElement(point.x(), point.y());
	}

	@SuppressWarnings("unchecked")
	public T get(final int x, final int y) {
		return (T) m_grid[y][x];
	}

	@SuppressWarnings("unchecked")
	public T get(final @NotNull Point point) {
		return (T) m_grid[point.y()][point.x()];
	}

	/**
	 * @return the previous value at the specified position
	 */
	@SuppressWarnings("unchecked")
	public T set(final int x, final int y, final @Nullable T value) {
		final Object previous = m_grid[y][x];
		m_grid[y][x] = value;
		return (T) previous;
	}

	/**
	 * @return	an array of {@link Point} containing the coordinates of the neighbors of the given cell.
	 * 			The returned array always has length {@link Grid#NEIGHBORS_COUNT}, so it may contains value outside the array.
	 */
	public Point @NotNull [] getNeighbors(final int x, final int y) {
		if (y % 2 == 1) {
			return new Point[] {
					new Point(x, y - 1),
					new Point(x + 1, y - 1),
					new Point(x + 1, y),
					new Point(x + 1, y + 1),
					new Point(x, y + 1),
					new Point(x - 1, y),
			};
		} else {
			return new Point[] {
					new Point(x - 1, y - 1),
					new Point(x, y - 1),
					new Point(x + 1, y),
					new Point(x, y + 1),
					new Point(x - 1, y + 1),
					new Point(x - 1, y),
			};
		}
	}

	public Point @NotNull [] getNeighbors(final @NotNull Point point) {
		return getNeighbors(point.x(), point.y());
	}
}
