package org.charon.models;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record MoveData(@NotNull Point pointA, @NotNull Element elementA, @Nullable Point pointB, @Nullable Element elementB) {
}
