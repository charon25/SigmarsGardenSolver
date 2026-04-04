package org.charon.models;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/**
 * See <a href="https://www.redblobgames.com/grids/hexagons/">this page</a>.
 */
public class Grid<T> {

	public static final int NEIGHBORS_COUNT = 6;

	private final int m_width;
	private final int m_height;
	private final Object @NotNull [][] m_grid;

	private static Point[][] s_neighbors = null;

	public Grid(final int width, final int height) {
		m_width = width;
		m_height = height;
		m_grid = new Object[height][width];
	}

	private static Point[][] precomputeNeighbors(final int width, final int height) {
		final Point[][] neighbors = new Point[width * height][];
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				neighbors[x + y * width] = computeNeighbors(x, y);
			}
		}
		return neighbors;
	}

	private static Point[] computeNeighbors(final int x, final int y) {
		if (y % 2 == 0) {
			return new Point[]{
					new Point(x - 1, y - 1),
					new Point(x, y - 1),
					new Point(x + 1, y),
					new Point(x, y + 1),
					new Point(x - 1, y + 1),
					new Point(x - 1, y),
			};
		} else {
			return new Point[]{
					new Point(x, y - 1),
					new Point(x + 1, y - 1),
					new Point(x + 1, y),
					new Point(x + 1, y + 1),
					new Point(x, y + 1),
					new Point(x - 1, y),
			};
		}
	}

	public Grid<T> copy() {
		final Grid<T> copy = new Grid<>(m_width, m_height);
		for (int y = 0; y < m_grid.length; y++) {
			System.arraycopy(m_grid[y], 0, copy.m_grid[y], 0, m_grid[y].length);
		}

		return copy;
	}

	public int getWidth() {
		return m_width;
	}

	public int getHeight() {
		return m_height;
	}

	boolean hasElement(final int x, final int y) {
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
		if (s_neighbors == null) s_neighbors = precomputeNeighbors(m_width, m_height);
		final int key = x + y * m_width;
		return s_neighbors[key];
	}

	public Point @NotNull [] getNeighbors(final @NotNull Point point) {
		return getNeighbors(point.x(), point.y());
	}

	@Override
	public boolean equals(final Object object) {
		if (this == object) return true;
		if (object == null || getClass() != object.getClass()) return false;
		final Grid<?> grid = (Grid<?>) object;
		return Arrays.deepEquals(m_grid, grid.m_grid);
	}

	@Override
	public int hashCode() {
		return Arrays.deepHashCode(m_grid);
	}
}
