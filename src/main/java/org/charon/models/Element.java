package org.charon.models;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;

public enum Element {
	SALT,

	AIR,
	EARTH,
	FIRE,
	WATER,

	MORS,
	VITAE,

	QUICKSILVER,
	LEAD,
	TIN,
	IRON,
	COPPER,
	SILVER,

	GOLD
	;

	public static final Element[] CARDINAL_ELEMENTS = {AIR, EARTH, FIRE, WATER};
	public static final Element[] METALS = {LEAD, TIN, IRON, COPPER, SILVER};

	private static final EnumMap<Element, EnumSet<Element>> MATCHING;
	static {
		MATCHING = new EnumMap<>(Element.class);
		MATCHING.put(SALT, EnumSet.of(SALT, AIR, EARTH, FIRE, WATER));
		MATCHING.put(AIR, EnumSet.of(SALT, AIR));
		MATCHING.put(WATER, EnumSet.of(SALT, WATER));
		MATCHING.put(FIRE, EnumSet.of(SALT, FIRE));
		MATCHING.put(EARTH, EnumSet.of(SALT, EARTH));

		MATCHING.put(MORS, EnumSet.of(VITAE));
		MATCHING.put(VITAE, EnumSet.of(MORS));

		MATCHING.put(QUICKSILVER, EnumSet.of(LEAD, TIN, IRON, COPPER, SILVER));
		MATCHING.put(LEAD, EnumSet.of(QUICKSILVER));
		MATCHING.put(TIN, EnumSet.of(QUICKSILVER));
		MATCHING.put(IRON, EnumSet.of(QUICKSILVER));
		MATCHING.put(COPPER, EnumSet.of(QUICKSILVER));
		MATCHING.put(SILVER, EnumSet.of(QUICKSILVER));
	}

	public boolean isMatching(final @NotNull Element other) {
		return MATCHING.get(this).contains(other);
	}
}
