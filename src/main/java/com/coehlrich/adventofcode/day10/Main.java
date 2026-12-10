package com.coehlrich.adventofcode.day10;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;
import com.coehlrich.adventofcode.util.Point2;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import java.util.*;
import java.util.stream.Stream;

public class Main implements Day {

    @Override
    public Result execute(String input) {
        char[][][] regions = Stream.of(input.split("\n\n"))
                .map(region -> region
                        .lines()
                        .map(line -> line.toCharArray())
                        .toArray(char[][]::new))
                .toArray(char[][][]::new);

        long part1 = 1;
        long part2 = 1;
        for (int i = 0; i < regions.length; i++) {
            char[][] region = regions[i];
            List<Point2> robots = new ArrayList<>();
            Set<Point2> safe = new HashSet<>();
            for (int y = 0; y < region.length; y++) {
                for (int x = 0; x < region[y].length; x++) {
                    if (region[y][x] == '@') {
                        robots.add(new Point2(x, y));
                        region[y][x] = '.';
                    } else if (region[y][x] == 'S') {
                        safe.add(new Point2(x, y));
                        region[y][x] = '.';
                    }
                }
            }

            int steps = 0;
            record State(Point2 p, Set<Point2> path, StringBuilder string) {
            }
            Set<Point2> visited = new HashSet<>();
            Set<Point2> paths = new HashSet<>();
            for (Point2 robot : robots) {
                Set<State> visit = new HashSet<>();
                visit.add(new State(robot, Set.of(robot), new StringBuilder()));
                while (!visit.stream().map(State::p).anyMatch(safe::contains)) {
                    Set<State> nextVisit = new HashSet<>();
                    for (State next : visit) {
                        Point2 key = next.p;
                        int x = key.x();
                        int y = key.y();
                        if (region[y - 1][x] == '.') {
                            Point2 p = new Point2(x, y - 1);
                            if (visited.add(p)) {
                                Set<Point2> path = new HashSet<>(next.path);
                                path.add(p);
                                nextVisit.add(new State(p, path, new StringBuilder(next.string).append('U')));
                            }
                        }
                        if (region[y][x + 1] == '.') {
                            Point2 p = new Point2(x + 1, y);
                            if (visited.add(p)) {
                                Set<Point2> path = new HashSet<>(next.path);
                                path.add(p);
                                nextVisit.add(new State(p, path, new StringBuilder(next.string).append('R')));
                            }
                        }
                        if (region[y + 1][x] == '.') {
                            Point2 p = new Point2(x, y + 1);
                            if (visited.add(p)) {
                                Set<Point2> path = new HashSet<>(next.path);
                                path.add(p);
                                nextVisit.add(new State(p, path, new StringBuilder(next.string).append('D')));
                            }
                        }
                        if (region[y][x - 1] == '.') {
                            Point2 p = new Point2(x - 1, y);
                            if (visited.add(p)) {
                                Set<Point2> path = new HashSet<>(next.path);
                                path.add(p);
                                nextVisit.add(new State(p, path, new StringBuilder(next.string).append('L')));
                            }
                        }
                    }
                    visit = nextVisit;
                    steps++;
                }
//                for (State s : visit) {
//                    if (safe.contains(s.p)) {
//                        System.out.println("Region: " + i);
//                        System.out.println("Path: " + s.string);
//                    }
//                }
            }

            int[][] distanceToPath = new int[region.length][region[0].length];
            for (int y = 0; y < region.length; y++) {
                for (int x = 0; x < region[y].length; x++) {
                    if (safe.contains(new Point2(x, y))) {
                        distanceToPath[y][x] = 0;
                    } else {
                        distanceToPath[y][x] = -1;
                    }
                }
            }

            boolean missing = false;
            do {
                missing = false;
                for (int y = 0; y < region.length; y++) {
                    for (int x = 0; x < region[y].length; x++) {
                        if (region[y][x] == '.' && distanceToPath[y][x] == -1) {
                            if (distanceToPath[y - 1][x] != -1) {
                                distanceToPath[y][x] = distanceToPath[y - 1][x] + 1;
                                continue;
                            }

                            if (distanceToPath[y][x + 1] != -1) {
                                distanceToPath[y][x] = distanceToPath[y][x + 1] + 1;
                                continue;
                            }

                            if (distanceToPath[y][x - 1] != -1) {
                                distanceToPath[y][x] = distanceToPath[y][x - 1] + 1;
                                continue;
                            }

                            if (distanceToPath[y + 1][x] != -1) {
                                distanceToPath[y][x] = distanceToPath[y + 1][x] + 1;
                                continue;
                            }
                            missing = true;
                        }
                    }
                }
            } while (missing);

            int part2Steps = 0;
//            Set<Set<Point2>> part2Visited = new HashSet<>();
            int startDistance = 0;
            for (Point2 robot : robots) {
                startDistance = Math.max(distanceToPath[robot.y()][robot.x()], startDistance);
//                startDistance += distanceToPath[robot.y()][robot.x()];
            }
//            Set<MoveResult> visit = new HashSet<>();
//            visit.add();
            Object2IntMap<Set<Point2>> g = new Object2IntOpenHashMap<>();
            PriorityQueue<MoveResult> queue = new PriorityQueue<>(Comparator.comparingInt(result -> g.getInt(result.positions) + result.distance));
            g.put(new HashSet<>(robots), 0);
            Map<Set<Point2>, String> path = new HashMap<>();
            path.put(new HashSet<>(robots), "");
            queue.add(new MoveResult(new HashSet<>(robots), startDistance));
            while (!queue.isEmpty()) {
                MoveResult current = queue.poll();
                if (current.positions.equals(safe)) {
                    part2Steps = g.getInt(current.positions);
                    System.out.println(g.getInt(current.positions));
                    System.out.println(path.get(current.positions));
                    break;
                }

                Set<Point2> p = current.positions;

                int score = g.getInt(current.positions);
                for (char c : "URDL".toCharArray()) {
                    MoveResult next = switch (c) {
                        case 'U' -> move(p, 0, -1, region, distanceToPath, current.distance, new StringBuilder(), 'U');
                        case 'R' -> move(p, 1, 0, region, distanceToPath, current.distance, new StringBuilder(), 'R');
                        case 'D' -> move(p, 0, 1, region, distanceToPath, current.distance, new StringBuilder(), 'D');
                        case 'L' -> move(p, -1, 0, region, distanceToPath, current.distance, new StringBuilder(), 'L');
                        default -> throw new IllegalArgumentException("Unexpected value: " + c);
                    };
                    if (score + 1 < g.getOrDefault(next.positions, Integer.MAX_VALUE)) {
                        boolean inQueue = g.containsKey(next.positions);
                        g.put(next.positions, score + 1);
                        path.put(next.positions, path.get(current.positions) + c);
                        if (!inQueue) {
                            queue.add(next);
                        }
                    }
                }
            }
//            loop: while (true) {
//                Set<MoveResult> nextVisit = new HashSet<>();
//                for (MoveResult result : visit) {
//                    Set<Point2> next = result.positions;
//                    int distance = result.distance;
//                    MoveResult north = move(next, 0, -1, region, distanceToPath, distance, result.string, 'N');
//                    MoveResult east = move(next, 1, 0, region, distanceToPath, distance, result.string, 'E');
//                    MoveResult south = move(next, 0, 1, region, distanceToPath, distance, result.string, 'S');
//                    MoveResult west = move(next, -1, 0, region, distanceToPath, distance, result.string, 'W');
//
//                    boolean northCloser = north != null && north.distance + robots.size() <= north.previous;
//                    boolean eastCloser = east != null && east.distance + robots.size() <= east.previous;
//                    boolean southCloser = south != null && south.distance + robots.size() <= south.previous;
//                    boolean westCloser = west != null && west.distance + robots.size() <= west.previous;
//
//                    if (north != null && part2Visited.add(north.positions)) {
//                        if (safe.equals(north.positions)) {
//                            System.out.println(north.string);
//                            break loop;
//                        }
//                        nextVisit.add(north);
//                    }
//
//                    if (east != null && part2Visited.add(east.positions)) {
//                        if (safe.equals(east.positions)) {
//                            System.out.println(east.string);
//                            break loop;
//                        }
//                        nextVisit.add(east);
//                    }
//
//                    if (south != null && part2Visited.add(south.positions)) {
//                        if (safe.equals(south.positions)) {
//                            System.out.println(south.string);
//                            break loop;
//                        }
//                        nextVisit.add(south);
//                    }
//
//                    if (west != null && part2Visited.add(west.positions)) {
//                        if (safe.equals(west.positions)) {
//                            System.out.println(west.string);
//                            break loop;
//                        }
//                        nextVisit.add(west);
//                    }
//                }
//                visit = new HashSet<>();
//                int minDistance = Integer.MAX_VALUE;
//                for (MoveResult result : nextVisit) {
//                    minDistance = Math.min(result.distance, minDistance);
//                }
//                int add = switch (i) {
//                    case 0 -> 5;
//                    case 1 -> 100;
//                    case 2 -> 7;
//                    case 3 -> 6;
//                    case 4 -> 62;
//                    default -> -1;
//                };
//                for (MoveResult result : nextVisit) {
//                    if (result.distance <= minDistance + add) {
//                        visit.add(result);
//                    }
//                }
//                System.out.println("Size: " + visit.size());
//                System.out.println("Distance: " + minDistance);
//                if (visit.size() == 0) {
//                    return new Result(0, 0);
//                }
//                part2Steps++;
//            }
//            System.out.println("steps: " + part2Steps);
            part1 *= steps;
            part2 *= part2Steps;
//            if (i == 0) {
//                return new Result(0, 0);
//            }
        }
        return new Result(part1, part2);
    }

    public MoveResult move(Set<Point2> robots, int ox, int oy, char[][] region, int[][] distances, int previous, StringBuilder string, char c) {
        Set<Point2> result = new HashSet<>();
        int maxDistance = 0;
        int sumDistance = 0;
        int count = 0;
        for (Point2 robot : robots) {
            int x = robot.x();
            int y = robot.y();
            if (region[y + oy][x + ox] == '#') {
                maxDistance = Math.max(maxDistance, distances[robot.y()][robot.x()]);
                sumDistance += distances[robot.y()][robot.x()];
                if (distances[robot.y()][robot.x()] > 0) {
                    count++;
                }
                result.add(robot);
            } else {
                Point2 p = new Point2(x + ox, y + oy);
                maxDistance = Math.max(maxDistance, distances[p.y()][p.x()]);
                sumDistance += distances[robot.y()][robot.x()];
                if (distances[robot.y()][robot.x()] > 0) {
                    count++;
                }
                result.add(p);
            }
        }
//        if (count > robots.size() / 2) {
//            return null;
//        }
        return new MoveResult(result, maxDistance);
    }

    public record MoveResult(Set<Point2> positions, int distance) {
    }

}
