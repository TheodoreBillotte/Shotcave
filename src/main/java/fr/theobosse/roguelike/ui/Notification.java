package fr.theobosse.roguelike.ui;

import org.jetbrains.annotations.NotNull;

public record Notification(@NotNull String message, @NotNull Long startTime,
                           @NotNull Long duration) {}
