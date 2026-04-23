package com.inf1nlty.woolreaper.util;

import net.minecraft.EntityPlayer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class SelectionManager {

    private static final Map<String, SelectionState> SELECTIONS = new ConcurrentHashMap<>();

    public static void setFirstPoint(EntityPlayer player, int x, int y, int z, int dimension) {
        String playerKey = getPlayerKey(player);
        if (playerKey == null) {
            return;
        }

        Point point = new Point(x, y, z, dimension);
        SELECTIONS.compute(playerKey, (key, state) ->
                state == null ? new SelectionState(point, null) : state.withFirst(point)
        );
    }

    public static void setSecondPoint(EntityPlayer player, int x, int y, int z, int dimension) {
        String playerKey = getPlayerKey(player);
        if (playerKey == null) {
            return;
        }

        Point point = new Point(x, y, z, dimension);
        SELECTIONS.compute(playerKey, (key, state) ->
                state == null ? new SelectionState(null, point) : state.withSecond(point)
        );
    }

    public static SelectionBox getSelection(EntityPlayer player) {
        SelectionState state = getState(player);
        if (state == null || state.first() == null || state.second() == null) {
            return null;
        }

        Point first = state.first();
        Point second = state.second();

        if (first.dimension() != second.dimension()) {
            return null;
        }

        int minX = Math.min(first.x(), second.x());
        int minY = Math.min(first.y(), second.y());
        int minZ = Math.min(first.z(), second.z());
        int maxX = Math.max(first.x(), second.x());
        int maxY = Math.max(first.y(), second.y());
        int maxZ = Math.max(first.z(), second.z());

        return new SelectionBox(minX, minY, minZ, maxX, maxY, maxZ, first.dimension());
    }

    public static SelectionPoint getFirstPoint(EntityPlayer player) {
        SelectionState state = getState(player);
        if (state == null || state.first() == null) {
            return null;
        }

        return toSelectionPoint(state.first());
    }

    public static SelectionPoint getSecondPoint(EntityPlayer player) {
        SelectionState state = getState(player);
        if (state == null || state.second() == null) {
            return null;
        }

        return toSelectionPoint(state.second());
    }

    private static SelectionState getState(EntityPlayer player) {
        String playerKey = getPlayerKey(player);
        if (playerKey == null) {
            return null;
        }

        return SELECTIONS.get(playerKey);
    }

    private static String getPlayerKey(EntityPlayer player) {
        if (player == null) {
            return null;
        }

        String key = player.getEntityName();
        if (key == null || key.isEmpty()) {
            return null;
        }

        return key;
    }

    private static SelectionPoint toSelectionPoint(Point point) {
        return new SelectionPoint(point.x(), point.y(), point.z(), point.dimension());
    }

    private record SelectionState(Point first, Point second) {
        private SelectionState withFirst(Point first) {
            return new SelectionState(first, this.second);
        }

        private SelectionState withSecond(Point second) {
            return new SelectionState(this.first, second);
        }
    }

    private record Point(int x, int y, int z, int dimension) {
    }

    public record SelectionBox(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, int dimension) {
    }

    public record SelectionPoint(int x, int y, int z, int dimension) {
    }
}
