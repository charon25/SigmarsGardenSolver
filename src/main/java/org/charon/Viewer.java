package org.charon;

import org.charon.models.Element;
import org.charon.models.Game;
import org.charon.models.Move;
import org.jetbrains.annotations.NotNull;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class Viewer {
	private Viewer() {}

	private static final int ELEMENT_SIZE = 50;
	private static final int CIRCLE_SIZE = 40;

	public static void createGameImages(final @NotNull Game game, final @NotNull List<Move> moves, final String folder) {
		saveImage(createGameImage(game), folder, 0);
		for (int i = 0; i < moves.size(); i++) {
			game.playMove(moves.get(i));
			saveImage(createGameImage(game), folder, i + 1);
		}
	}

	private static BufferedImage createGameImage(final @NotNull Game game) {
		final BufferedImage image = new BufferedImage(
				ELEMENT_SIZE * game.getWidth() + ELEMENT_SIZE / 2,
				ELEMENT_SIZE * game.getHeight() + ELEMENT_SIZE / 2,
				BufferedImage.TYPE_INT_ARGB
		);

		final Graphics2D g = (Graphics2D) image.getGraphics();
		g.setColor(Color.WHITE);
		g.fillRect(0, 0, image.getWidth(), image.getHeight());
		game.forEachElement((x, y, element, free) -> {
			int imageX = x * ELEMENT_SIZE + ELEMENT_SIZE / 2;
			if (y % 2 == 0) imageX += ELEMENT_SIZE / 2;

			final int imageY = y * ELEMENT_SIZE + ELEMENT_SIZE / 2;

			final Color color = COLORS.get(element);
				g.setColor(free ? color : new Color(color.getRed(), color.getGreen(), color.getBlue(), 100));
			g.fillOval(imageX - CIRCLE_SIZE / 2, imageY - CIRCLE_SIZE / 2, CIRCLE_SIZE, CIRCLE_SIZE);
		});

		return image;
	}

	private static void saveImage(final @NotNull BufferedImage image, final String folder, final int index) {
		try {
			final String path = String.format("%s%02d.png", folder, index);
			ImageIO.write(image, "PNG", new File(path));
		} catch (final IOException e) {
			throw new RuntimeException(e);
		}
	}

	private static final Map<Element, Color> COLORS;
	static {
		COLORS = new EnumMap<>(Element.class);
		COLORS.put(Element.SALT, new Color(239, 228, 176));
		COLORS.put(Element.AIR, new Color(186, 222, 234));
		COLORS.put(Element.EARTH, new Color(34, 177, 76));
		COLORS.put(Element.FIRE, Color.ORANGE);
		COLORS.put(Element.WATER, Color.BLUE);
		COLORS.put(Element.MORS, new Color(20, 20, 20));
		COLORS.put(Element.VITAE, Color.PINK);
		COLORS.put(Element.QUICKSILVER, new Color(185, 122, 87));
		COLORS.put(Element.LEAD, Color.GRAY);
		COLORS.put(Element.TIN, Color.GRAY);
		COLORS.put(Element.IRON, Color.GRAY);
		COLORS.put(Element.COPPER, Color.GRAY);
		COLORS.put(Element.SILVER, Color.GRAY);
		COLORS.put(Element.GOLD, Color.YELLOW);
	}
}
