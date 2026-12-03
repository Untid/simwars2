package io.github.untid.simwars2.domain.player;

public record Boons(boolean fury) {
    public static final Boons NONE = new Boons(false);
    public static final Boons FURY = new Boons(true);
}