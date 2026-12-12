package com.coehlrich.adventofcode.day12;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;
import com.coehlrich.adventofcode.util.Direction;
import com.coehlrich.adventofcode.util.Point2;
import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Main implements Day {

    private Map<StepsKey, Object2LongMap<Direction>> cache = new HashMap<>();
    private Char2ObjectMap<char[][]> recursive = new Char2ObjectOpenHashMap<>();
    private Char2ObjectMap<char[][]> mundane = new Char2ObjectOpenHashMap<>();

    private static final Point2 UP = new Point2(9, 0);
    private static final Point2 RIGHT = new Point2(18, 9);
    private static final Point2 DOWN = new Point2(9, 18);
    private static final Point2 LEFT = new Point2(0, 9);

//    private static final Point2 UP = new Point2(2, 0);
//    private static final Point2 RIGHT = new Point2(4, 2);
//    private static final Point2 DOWN = new Point2(2, 4);
//    private static final Point2 LEFT = new Point2(0, 2);

    private static final Set<Point2> ALL = Set.of(UP, RIGHT, DOWN, LEFT);

    @Override
    public Result execute(String input) {
        String[] rooms = input.split("\n\n\n");
        for (String room : rooms) {
            String[] sections = room.split("\n\n");
            char r = sections[0].charAt(6);
//            System.out.println(r);
            recursive.put(r, room.split("\n\n")[1].lines().map(String::toCharArray).toArray(char[][]::new));
            mundane.put(r, room.split("\n\n")[2].lines().map(String::toCharArray).toArray(char[][]::new));
        }

        return new Result(solve('T', 0, Direction.LEFT).getLong(Direction.RIGHT) - 1, "N/A");
    }

    public Object2LongMap<Direction> solve(char room, int depth, Direction d) {
        if (cache.containsKey(new StepsKey(room, depth, d))) {
            return cache.get(new StepsKey(room, depth, d));
        }

        if (depth == 9) {
            Object2LongMap<Direction> result = new Object2LongOpenHashMap<>();
            Set<Point2> current = new HashSet<>();
            Set<Point2> visited = new HashSet<>();
            current.add(switch (d) {
                case UP -> UP;
                case RIGHT -> RIGHT;
                case DOWN -> DOWN;
                case LEFT -> LEFT;
            });
            visited.addAll(current);
            char[][] map = mundane.get(room);
            for (long steps = 1; !current.isEmpty(); steps++) {
                Set<Point2> next = new HashSet<>();
                for (Point2 p : current) {
                    for (Direction nd : Direction.values()) {
                        Point2 np = nd.offset(p);
                        if (np.x() >= 0 && np.x() < map.length && np.y() >= 0 && np.y() < map.length && map[np.y()][np.x()] == '.' && visited.add(np)) {
                            if (UP.equals(np)) {
                                result.put(Direction.UP, steps + 1);
                            } else if (RIGHT.equals(np)) {
                                result.put(Direction.RIGHT, steps + 1);
                            } else if (LEFT.equals(np)) {
                                result.put(Direction.LEFT, steps + 1);
                            } else if (DOWN.equals(np)) {
                                result.put(Direction.DOWN, steps + 1);
                            } else {
                                next.add(np);
                            }
                        }
                    }
                }
                current = next;
            }
            cache.put(new StepsKey(room, depth, d), result);
            return result;
        }

        Object2LongMap<Direction> result = new Object2LongOpenHashMap<>();
        Set<State> current = new HashSet<>();
        current.add(new State(switch (d) {
            case UP -> UP;
            case RIGHT -> RIGHT;
            case DOWN -> DOWN;
            case LEFT -> LEFT;
        }, 0, d));
        char[][] map = recursive.get(room);
//        System.out.println(room);
//        System.out.println(d);
        while (!current.isEmpty()) {
            Set<State> next = new HashSet<>();
            for (State s : current) {
                Object2LongMap<Direction> directions = solve(map[s.pos.y()][s.pos.x()], depth + 1, s.d);
                for (Direction nd : directions.keySet()) {
                    Point2 np = nd.offset(s.pos);
                    long steps = s.steps + directions.getLong(nd);
                    if (UP.equals(s.pos) && nd == Direction.UP) {
                        result.putIfAbsent(Direction.UP, steps);
                    } else if (RIGHT.equals(s.pos) && nd == Direction.RIGHT) {
                        result.putIfAbsent(Direction.RIGHT, steps);
                    } else if (LEFT.equals(s.pos) && nd == Direction.LEFT) {
                        result.putIfAbsent(Direction.LEFT, steps);
                    } else if (DOWN.equals(s.pos) && nd == Direction.DOWN) {
                        result.putIfAbsent(Direction.DOWN, steps);
                    } else {
                        next.add(new State(np, steps, nd.opposite()));
                    }
                }
            }
//            System.out.println(next);
            current = next;
        }
//        System.out.println(result);
        cache.put(new StepsKey(room, depth, d), result);
        return result;
    }

    public record StepsKey(char room, int depth, Direction d) {}
    
    public record State(Point2 pos, long steps, Direction d) {
    }

}
