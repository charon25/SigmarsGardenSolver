package org.charon.models;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.EnumMap;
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
	;

	private static final EnumMap<Element, List<Element>> MATCHING;
	static {
		MATCHING = new EnumMap<>(Element.class);
		MATCHING.put(SALT, List.of(SALT, AIR, EARTH, FIRE, WATER));
		MATCHING.put(AIR, List.of(SALT, AIR));
		MATCHING.put(WATER, List.of(SALT, WATER));
		MATCHING.put(FIRE, List.of(SALT, FIRE));
		MATCHING.put(EARTH, List.of(SALT, EARTH));

		MATCHING.put(MORS, List.of(VITAE));
		MATCHING.put(VITAE, List.of(MORS));

		MATCHING.put(QUICKSILVER, List.of(LEAD, TIN, IRON, COPPER, SILVER));
		MATCHING.put(LEAD, List.of(QUICKSILVER));
		MATCHING.put(TIN, List.of(QUICKSILVER));
		MATCHING.put(IRON, List.of(QUICKSILVER));
		MATCHING.put(COPPER, List.of(QUICKSILVER));
		MATCHING.put(SILVER, List.of(QUICKSILVER));
	}

	@NotNull
	@Unmodifiable
	public List<Element> getMatching() {
		return MATCHING.get(this);
	}
}
