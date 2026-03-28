package org.charon;

import org.charon.models.*;

import java.util.List;
import java.util.Optional;

public class Main {
	public static void main(String[] args) {
		final Grid<Element> grid = new Grid<>(13, 13);

		grid.set(3, 1, Element.WATER);
		grid.set(4, 1, Element.WATER);

		grid.set(3, 2, Element.IRON);
		grid.set(4, 2, Element.AIR);
		grid.set(5, 2, Element.AIR);
		grid.set(9, 2, Element.EARTH);

		grid.set(2, 3, Element.SILVER);
		grid.set(4, 3, Element.QUICKSILVER);
		grid.set(5, 3, Element.EARTH);
		grid.set(8, 3, Element.WATER);
		grid.set(9, 3, Element.VITAE);

		grid.set(2, 4, Element.QUICKSILVER);
		grid.set(4, 4, Element.EARTH);
		grid.set(5, 4, Element.VITAE);
		grid.set(6, 4, Element.EARTH);
		grid.set(7, 4, Element.QUICKSILVER);
		grid.set(8, 4, Element.AIR);
		grid.set(10, 4, Element.MORS);

		grid.set(1, 5, Element.COPPER);
		grid.set(2, 5, Element.VITAE);
		grid.set(3, 5, Element.AIR);
		grid.set(4, 5, Element.MORS);
		grid.set(5, 5, Element.WATER);
		grid.set(7, 5, Element.MORS);
		grid.set(8, 5, Element.SALT);
		grid.set(10, 5, Element.FIRE);

		grid.set(4, 6, Element.SALT);
		grid.set(7, 6, Element.FIRE);
		grid.set(6, 6, Element.GOLD);
		grid.set(8, 6, Element.FIRE);
		grid.set(9, 6, Element.TIN);
		grid.set(10, 6, Element.FIRE);
		grid.set(11, 6, Element.QUICKSILVER);

		grid.set(4, 7, Element.SALT);
		grid.set(5, 7, Element.WATER);
		grid.set(7, 7, Element.VITAE);
		grid.set(8, 7, Element.LEAD);
		grid.set(9, 7, Element.EARTH);
		grid.set(10, 7, Element.AIR);

		grid.set(4, 8, Element.SALT);
		grid.set(5, 8, Element.QUICKSILVER);
		grid.set(6, 8, Element.EARTH);
		grid.set(7, 8, Element.WATER);

		grid.set(3, 9, Element.FIRE);
		grid.set(4, 9, Element.EARTH);
		grid.set(5, 9, Element.AIR);
		grid.set(6, 9, Element.EARTH);

		grid.set(3, 10, Element.FIRE);
		grid.set(4, 10, Element.AIR);
		grid.set(7, 10, Element.WATER);

		grid.set(3, 11, Element.MORS);
		grid.set(4, 11, Element.WATER);
		grid.set(5, 11, Element.FIRE);
		grid.set(6, 11, Element.AIR);
		grid.set(7, 11, Element.FIRE);

		final Game game = new Game(grid);
		final Optional<List<Move>> moves = Solver.solve(game);
		moves.ifPresentOrElse(m -> System.out.println("Solvable: " + m), () -> System.out.println("Unsolvable"));
	}
}