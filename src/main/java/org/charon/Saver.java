package org.charon;

import org.charon.models.Move;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public final class Saver {
	private Saver() {}

	public static void saveMoves(final @NotNull List<Move> moves, final String filePath) {
		final StringBuilder sb = new StringBuilder();

		for (final Move move : moves) {
			sb.append(move.a().x() - 1).append(',').append(move.a().y() - 1)
					.append(';')
					.append(move.b().x() - 1).append(',').append(move.b().y() - 1)
					.append('\n');
		}

		try (final BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
			writer.write(sb.toString());
		} catch (final IOException e) {
			System.err.println("Unable to save moves to path '" + filePath + '\'');
			e.printStackTrace();
			return;
		}
	}
}
