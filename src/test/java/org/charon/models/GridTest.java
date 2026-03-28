package org.charon.models;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class GridTest {
	@Test
	void testGridSetAndGet() {
		final Grid<String> grid = new Grid<>(5, 5);

		grid.set(0, 0, "foo");
		assertEquals("foo", grid.get(0, 0));

		grid.set(4, 4, "foo");
		assertEquals("foo", grid.get(4, 4));
	}

	@Test
	void testGridOutOfBounds() {
		final Grid<String> grid = new Grid<>(5, 5);

		assertThrows(IndexOutOfBoundsException.class, () -> grid.get(-1, -1));
		assertThrows(IndexOutOfBoundsException.class, () -> grid.get(5, 5));
		assertThrows(IndexOutOfBoundsException.class, () -> grid.set(-1, -1, "foo"));
		assertThrows(IndexOutOfBoundsException.class, () -> grid.set(5, 5, "bar"));
	}

	@Test
	void testNeighbors() {
		final Grid<String> grid = new Grid<>(10, 10);

		final Set<Point> expected1 = Set.of(
				new Point(1, 0),
				new Point(2, 0),
				new Point(2, 1),
				new Point(2, 2),
				new Point(1, 2),
				new Point(0, 1)
		);
		assertEquals(expected1, Arrays.stream(grid.getNeighbors(1, 1)).collect(Collectors.toSet()));

		final Set<Point> expected2 = Set.of(
				new Point(1, 3),
				new Point(2, 3),
				new Point(3, 4),
				new Point(2, 5),
				new Point(1, 5),
				new Point(1, 4)
		);
		assertEquals(expected2, Arrays.stream(grid.getNeighbors(2, 4)).collect(Collectors.toSet()));
	}
}
