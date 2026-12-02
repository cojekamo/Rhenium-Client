/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.autobuild;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class BuilderPathfinder {
    private BuilderPathfinder() {
    }

    public static List<Cell> find(Cell start, Cell target, Terrain terrain, Predicate<Cell> goal, int maxVisited, int maxDistance) {
        PriorityQueue<Entry> open = new PriorityQueue<Entry>(Comparator.comparingDouble(Entry::score));
        HashMap<Cell, Double> costs = new HashMap<Cell, Double>();
        HashMap<Cell, Cell> previous = new HashMap<Cell, Cell>();
        HashSet<Cell> closed = new HashSet<Cell>();
        costs.put(start, 0.0);
        open.add(new Entry(start, start.distance(target)));
        int[][] axes = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!open.isEmpty() && closed.size() < maxVisited) {
            Cell current = ((Entry)open.remove()).cell;
            if (!closed.add(current)) continue;
            if (goal.test(current)) {
                LinkedList<Cell> route = new LinkedList<Cell>();
                Cell cursor = current;
                while (!cursor.equals(start)) {
                    route.addFirst(cursor);
                    cursor = (Cell)previous.get(cursor);
                }
                return List.copyOf(route);
            }
            for (int[] axis : axes) {
                for (int dy : new int[]{0, 1, -1}) {
                    Cell next = current.offset(axis[0], dy, axis[1]);
                    if (Math.abs(next.x - start.x) > maxDistance || Math.abs(next.z - start.z) > maxDistance || Math.abs(next.y - start.y) > 24 || closed.contains(next) || !terrain.standable(next) || dy > 0 && !terrain.headroom(current.offset(0, 1, 0)) || dy < 0 && !terrain.headroom(next.offset(0, 1, 0))) continue;
                    double cost = (Double)costs.get(current) + (dy == 0 ? 1.0 : 1.45);
                    if (cost >= costs.getOrDefault(next, Double.POSITIVE_INFINITY)) continue;
                    costs.put(next, cost);
                    previous.put(next, current);
                    open.add(new Entry(next, cost + Math.max(0.0, next.distance(target) - 4.0)));
                }
            }
        }
        return List.of();
    }

    @Environment(value=EnvType.CLIENT)
    private record Entry(Cell cell, double score) {
    }

    @Environment(value=EnvType.CLIENT)
    public record Cell(int x, int y, int z) {
        public Cell offset(int dx, int dy, int dz) {
            return new Cell(this.x + dx, this.y + dy, this.z + dz);
        }

        public double distance(Cell other) {
            return Math.sqrt((double)(this.x - other.x) * (double)(this.x - other.x) + (double)(this.y - other.y) * (double)(this.y - other.y) + (double)(this.z - other.z) * (double)(this.z - other.z));
        }
    }

    @Environment(value=EnvType.CLIENT)
    public static interface Terrain {
        public boolean standable(Cell var1);

        public boolean headroom(Cell var1);
    }
}

