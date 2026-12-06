package com.coehlrich.adventofcode.day6;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;
import com.coehlrich.adventofcode.util.Point2;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Main implements Day {

    @Override
    public Result execute(String input) {
        Int2ObjectMap<IntSet> connected = new Int2ObjectOpenHashMap<>();
        for (String line : input.lines().toList()) {
            String[] parts = line.split("-");
            int key = Integer.parseInt(parts[0]);
            IntSet values = new IntOpenHashSet(Stream.of(parts[1].split(",")).mapToInt(Integer::parseInt).toArray());
            connected.computeIfAbsent(key, _ -> new IntOpenHashSet()).addAll(values);
            for (int value : values) {
                connected.computeIfAbsent(value, _ -> new IntOpenHashSet()).add(key);
            }
        }

        IntSet corners = new IntOpenHashSet();
        IntSet edges = new IntOpenHashSet();
        for (Int2ObjectMap.Entry<IntSet> entry : connected.int2ObjectEntrySet()) {
            if (entry.getValue().size() == 2) {
                corners.add(entry.getIntKey());
            } else if (entry.getValue().size() == 3) {
                edges.add(entry.getIntKey());
            }
        }

        int center = (int) Math.sqrt(connected.size()) / 2;
        int firstCorner = corners.intIterator().nextInt();
        List<EdgeSearchResult> edgeSearches = new ArrayList<>();
        for (int neighbour : connected.get(firstCorner)) {
            edgeSearches.add(followEdges(neighbour, firstCorner, 1, center, corners, edges, connected));
        }
        EdgeSearchResult first = edgeSearches.get(0);
        EdgeSearchResult second = edgeSearches.get(1);
        EdgeSearchResult third = null;
        for (int neighbour : connected.get(first.corner)) {
            EdgeSearchResult result = followEdges(neighbour, first.corner, 1, center, corners, edges, connected);
            if (result.corner != firstCorner) {
                third = result;
                break;
            }
        }

        IntSet foundPos = new IntOpenHashSet();
        IntSet firstSet = new IntOpenHashSet();
        firstSet.add(second.center);
        IntSet secondSet = new IntOpenHashSet();
        secondSet.add(third.center);
        int result = -1;
        while (result == -1) {
            IntSet nextFirstSet = new IntOpenHashSet();
            for (int value : firstSet) {
                for (int next : connected.get(value)) {
                    if (!edges.contains(next) && foundPos.add(next)) {
                        nextFirstSet.add(next);
                    }
                }
            }
            firstSet = nextFirstSet;

            IntSet nextSecondSet = new IntOpenHashSet();
            for (int value : secondSet) {
                for (int next : connected.get(value)) {
                    if (nextFirstSet.contains(next)) {
                        result = next;
                    }
                    if (!edges.contains(next) && foundPos.add(next)) {
                        nextSecondSet.add(next);
                    }
                }
            }
            secondSet = nextSecondSet;
        }

        int size = (int) Math.sqrt(connected.size());
        int[][] grid = new int[size][size];

        Int2ObjectMap<Point2> positions = new Int2ObjectOpenHashMap<>();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (y == 0 && x == 0) {
                    grid[0][0] = firstCorner;
                } else if (y == 0 && x == 1) {
                    grid[0][1] = connected.get(firstCorner).intIterator().nextInt();
                } else if (y == 0) {
                    for (int light : connected.get(grid[0][x - 1])) {
                        if ((edges.contains(light) || corners.contains(light)) && light != grid[0][x - 2]) {
                            grid[0][x] = light;
                        }
                    }
                } else if (x == 0) {
                    for (int light : connected.get(grid[y - 1][0])) {
                        if ((edges.contains(light) || corners.contains(light)) && light != (y == 1 ? grid[0][1] : grid[y - 2][0])) {
                            grid[y][0] = light;
                        }
                    }
                } else {
                    for (int light : connected.get(grid[y - 1][x])) {
                        if (!positions.containsKey(light)) {
                            grid[y][x] = light;
                        }
                    }
                }
                positions.put(grid[y][x], new Point2(x, y));
            }
        }

        Point2 p1 = positions.get(1);
        Point2 p2 = positions.get(2);
        Point2 p3 = positions.get(3);
        Point2 p2026 = positions.get(2026);

//        int diff = 1;
        int diff = 18;
        if (Math.abs(p2.x() - p1.x()) != diff) {
            System.out.println("rotated");
            p1 = new Point2(size - p1.y() - 1, p1.x());
            p2 = new Point2(size - p2.y() - 1, p2.x());
            p3 = new Point2(size - p3.y() - 1, p3.x());
            p2026 = new Point2(size - p2026.y() - 1, p2026.x());
        }

        if (p1.x() < p2.x()) {
            System.out.println("flipped x");
            p1 = new Point2(size - p1.x() - 1, p1.y());
            p2 = new Point2(size - p2.x() - 1, p2.y());
            p3 = new Point2(size - p3.x() - 1, p3.y());
            p2026 = new Point2(size - p2026.x() - 1, p2026.y());
        }

        if (p1.y() > p2.y()) {
            System.out.println("flipped y");
            p1 = new Point2(p1.x(), size - p1.y() - 1);
            p2 = new Point2(p2.x(), size - p2.y() - 1);
            p3 = new Point2(p3.x(), size - p3.y() - 1);
            p2026 = new Point2(p2026.x(), size - p2026.y() - 1);
        }
//        System.out.println(p1);
//        System.out.println(p2);
//        System.out.println(p3);
//        System.out.println(p2026);

//        int baseX = 11;
//        int baseY = 20;

        int baseX = 47;
        int baseY = 30;
        Point2 part2 = new Point2((p2026.x() - p1.x()) + baseX, (p2026.y() - p1.y()) + baseY);
        return new Result(result, part2.x() + "," + part2.y());
    }

    public EdgeSearchResult followEdges(int value, int previous, int position, int centerPosition, IntSet corners, IntSet edges, Int2ObjectMap<IntSet> connected) {
        EdgeSearchResult result = null;
        for (int next : connected.get(value)) {
            if (previous != next) {
                if (corners.contains(next)) {
                    result = new EdgeSearchResult(0, next);
                    break;
                } else if (edges.contains(next)) {
                    result = followEdges(next, value, position + 1, centerPosition, corners, edges, connected);
                    break;
                }
            }
        }
        if (position == centerPosition) {
            return new EdgeSearchResult(value, result.corner);
        } else {
            return result;
        }
    }

    public record EdgeSearchResult(int center, int corner) {
    }

}
