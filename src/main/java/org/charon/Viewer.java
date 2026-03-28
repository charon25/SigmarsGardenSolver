package org.charon;

import org.charon.models.Element;
import org.charon.models.Game;
import org.charon.models.Move;
import org.charon.models.Point;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class Viewer {
	private Viewer() {}

	private static final int RGB_ONLY = 0x00FFFFFF;
	private static final int ALPHA_ONLY = 0xFF000000;
	private static final int MID_ALPHA = 0x77000000;

	private static final Map<Element, BufferedImage> SPRITES = new EnumMap<>(Element.class);
	private static final Map<Element, BufferedImage> TRANSPARENT_SPRITES = new EnumMap<>(Element.class);

	private static final String HIGHLIGHT_SPRITE_NAME = "highlight";
	private static BufferedImage s_highlight = null;

	private static final int ELEMENT_SIZE = 50;
	private static final int CIRCLE_SIZE = 40;

	private static void loadSprites() {
		for (final Element element : Element.values()) {
			final BufferedImage image = loadImage(element.name());
			if (image == null) return;

			SPRITES.put(element, image);
			TRANSPARENT_SPRITES.put(element, getTransparentImage(image));
		}

		s_highlight = loadImage(HIGHLIGHT_SPRITE_NAME);
	}

	@Nullable
	private static BufferedImage loadImage(final String name) {
		final URL resource = Thread.currentThread().getContextClassLoader().getResource(name + ".png");
		if (resource == null) {
			System.err.println("Could not load resource '" + name + ".png'");
			System.exit(1);
			return null;
		}

		try {
			return ImageIO.read(resource);
		} catch (final IOException e) {
			System.err.println("Could not load resource '" + name + ".png'");
			e.printStackTrace();
			System.exit(1);
			return null;
		}
	}

	private static BufferedImage getTransparentImage(final BufferedImage image) {
		final int[] pixels = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
		for (int i = 0; i < pixels.length; i++) {
			final int color = pixels[i];
			if ((color & ALPHA_ONLY) == 0) continue;
			pixels[i] = (color & RGB_ONLY) | MID_ALPHA;
		}
		final BufferedImage copy = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
		copy.setRGB(0, 0, copy.getWidth(), copy.getHeight(), pixels, 0, copy.getWidth());
		return copy;
	}

	public static void createGameImages(final @NotNull Game game, final @NotNull List<Move> moves, final String folder) {
		loadSprites();

		saveImage(createGameImage(game, moves.get(0)), folder, 0);
		for (int i = 0; i < moves.size(); i++) {
			game.playMove(moves.get(i));
			saveImage(createGameImage(game, i < moves.size() - 1 ? moves.get(i + 1) : null), folder, i + 1);
		}
	}

	private static BufferedImage createGameImage(final @NotNull Game game, final @Nullable Move move) {
		final BufferedImage image = new BufferedImage(
				ELEMENT_SIZE * game.getWidth() + ELEMENT_SIZE / 2,
				ELEMENT_SIZE * game.getHeight() + ELEMENT_SIZE / 2,
				BufferedImage.TYPE_INT_ARGB
		);

		final Graphics2D g = (Graphics2D) image.getGraphics();
		g.setColor(Color.WHITE);
		g.fillRect(0, 0, image.getWidth(), image.getHeight());
		game.forEachElement((x, y, element, free) -> {
			final BufferedImage sprite = (free ? SPRITES : TRANSPARENT_SPRITES).get(element);
			final Point imagePoint = getImageCoordinates(x, y);
			g.drawImage(sprite, imagePoint.x(), imagePoint.y(), null);
		});

		if (move != null) {
			final Point imagePointA = getImageCoordinates(move.a().x(), move.a().y());
			g.drawImage(s_highlight, imagePointA.x(), imagePointA.y(), null);

			if (!move.a().equals(move.b())) {
				final Point imagePointB = getImageCoordinates(move.b().x(), move.b().y());
				g.drawImage(s_highlight, imagePointB.x(), imagePointB.y(), null);
			}
		}

		return image;
	}

	private static Point getImageCoordinates(final int x, final int y) {
		return new Point(
				x * ELEMENT_SIZE + ELEMENT_SIZE / 2 + (y % 2 == 0 ? ELEMENT_SIZE / 2 : 0) - CIRCLE_SIZE / 2,
				y * ELEMENT_SIZE + ELEMENT_SIZE / 2 - CIRCLE_SIZE / 2
		);
	}

	private static void saveImage(final @NotNull BufferedImage image, final String folder, final int index) {
		try {
			final String path = String.format("%s%02d.png", folder, index);
			ImageIO.write(image, "PNG", new File(path));
		} catch (final IOException e) {
			throw new RuntimeException(e);
		}
	}
}
