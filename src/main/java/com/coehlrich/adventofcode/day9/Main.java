package com.coehlrich.adventofcode.day9;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;
import com.coehlrich.adventofcode.util.Point2;

import java.util.*;

public class Main implements Day {

    @Override
    public Result execute(String input) {
        String[] lines = input.lines().toArray(String[]::new);
        Tile[][] grid = new Tile[lines.length][lines.length];
        for (int y = 0; y < lines.length; y++) {
            String line = lines[y];
            for (int x = 0; x < line.length(); x++) {
                grid[y][x] = switch (line.charAt(x)) {
                    case '#' -> new Tile(Type.OBSTRUCTION);
                    case '.' -> new Tile(Type.DAMAGED);
                    case '|' -> new Tile(true, false, false, true);
                    case '-' -> new Tile(false, true, true, false);
                    case 'F' -> new Tile(false, false, true, true);
                    case '7' -> new Tile(false, true, false, true);
                    case 'L' -> new Tile(true, false, true, false);
                    case 'J' -> new Tile(true, true, false, false);
                    default -> throw new RuntimeException();
                };
            }
        }

        boolean changed = true;
        while (changed) {
            changed = false;
            for (int y = 0; y < grid.length; y++) {
                for (int x = 0; x < grid[y].length; x++) {
                    if (grid[y][x].type == Type.DAMAGED) {
                        boolean above = y > 0 && grid[y - 1][x].down;
                        boolean left = x > 0 && grid[y][x - 1].right;
                        boolean right = x < grid[y].length - 1 && grid[y][x + 1].left;
                        boolean down = y < grid.length - 1 && grid[y + 1][x].top;

                        boolean nabove = y == 0 || grid[y - 1][x].type != Type.DAMAGED && !grid[y - 1][x].down;
                        boolean nleft = x == 0 || grid[y][x - 1].type != Type.DAMAGED && !grid[y][x - 1].right;
                        boolean nright = x == grid[y].length - 1 || grid[y][x + 1].type != Type.DAMAGED && !grid[y][x + 1].left;
                        boolean ndown = y == grid.length - 1 || grid[y + 1][x].type != Type.DAMAGED && !grid[y + 1][x].top;

                        int count = (above ? 1 : 0) + (left ? 1 : 0) + (right ? 1 : 0) + (down ? 1 : 0);
                        if (count == 2) {
                            grid[y][x] = new Tile(above, left, right, down);
                            changed = true;
                        }

                        count = (nabove ? 1 : 0) + (nleft ? 1 : 0) + (nright ? 1 : 0) + (ndown ? 1 : 0);
                        if (count == 2) {
                            grid[y][x] = new Tile(!nabove, !nleft, !nright, !ndown);
                            changed = true;
                        }
                    }
                }
            }
        }

        long part1 = 0;
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                Tile tile = grid[y][x];
                if (tile.type == Type.TRACE) {
                    long tilePrint = 0;
                    if (tile.top && tile.down) {
                        tilePrint = 2;
                    } else if (tile.left && tile.right) {
                        tilePrint = 3;
                    } else if (tile.right && tile.down) {
                        tilePrint = 5;
                    } else if (tile.left && tile.down) {
                        tilePrint = 7;
                    } else if (tile.top && tile.right) {
                        tilePrint = 11;
                    } else if (tile.top && tile.left) {
                        tilePrint = 13;
                    }
                    part1 += tilePrint * (1 + y + x * 1000);
                }
            }
        }

        changed = true;
        boolean missing = true;
        Map<Point2, String> exits = new HashMap<>();
        int allowedCombinations = 1;
        Set<Point2> tested = new HashSet<>();
        while (changed) {
            changed = false;
            missing = false;
            for (int y = 0; y < grid.length; y++) {
                for (int x = 0; x < grid[y].length; x++) {
                    if (grid[y][x].type == Type.DAMAGED) {
                        Iterator<String> colours = List.of("\u001b[42m", "\u001b[43m", "\u001b[45m", "\u001b[46m").iterator();
                        SearchResult search = countArea(x, y, grid);
                        int exitCount = 0;
                        List<ConnectResult> results = new ArrayList<>();
                        Set<Set<Point2>> otherAreas = new HashSet<>();
                        Set<Point2> thisExits = new HashSet<>();
                        for (Point2 exit : search.exits) {
                            ConnectResult result = connectedTo(exit.x(), exit.y(), grid);
                            if (search.area.containsAll(result.exits)) {
//                                if (!exits.containsKey(result.exits.iterator().next())) {
//                                    String colour = colours.hasNext() ? colours.next() : "\u001b[44m";
//                                    for (Point2 toColour : result.exits) {
//                                        exits.put(toColour, colour);
//                                    }
//                                }
                            } else {
//                                for (Point2 colour : result.exits) {
//                                    exits.putIfAbsent(colour, "\u001b[41m");
//                                }
                                for (Point2 otherExit : result.exits) {
                                    if (!search.area.contains(otherExit)) {
                                        otherAreas.add(countArea(otherExit.x(), otherExit.y(), grid).area);
                                    } else {
                                        thisExits.add(otherExit);
                                    }
                                }
                                results.add(result);
                                exitCount++;
                            }
                        }

                        Set<Point2> area = search.area;
//                        if (exitCount != 2 && exitCount != 0) {
//                            TotalArea total = combineAreas(area, results, grid);
//                            exitCount = total.exitCount;
//                            area = total.area;
//                        }
                        if (tested.contains(new Point2(x, y))) {
                            missing = true;
                            continue;
                        }
                        System.out.println(area.size());
                        Set<Map<Point2, Tile>> solutions = new HashSet<>();
                        bruteForce(new ArrayList<>(area), 0, otherAreas, allowedCombinations, thisExits, 1, area, solutions, grid);
                        if (solutions.size() == 1) {
                            System.out.println("success");
                            System.out.println(area.size());
                            Map<Point2, Tile> solution = solutions.iterator().next();
                            for (Map.Entry<Point2, Tile> tile : solution.entrySet()) {
                                grid[tile.getKey().y()][tile.getKey().x()] = tile.getValue();
                            }
                            changed = true;
                            success = null;
                        } else {
                            tested.addAll(area);
                            missing = true;
//                                throw new RuntimeException();
                        }
//                        for (Point2 p : search.area) {
//                            grid[p.y()][p.x()] = new Tile(Type.OBSTRUCTION);
//                        }

//                        System.out.println("Area: " + search.area.size());
//                        System.out.println("Exits: " + search.exits.size());
                    }
                }
            }
            tested = new HashSet<>();
            if (missing && !changed) {
                allowedCombinations++;
                if (allowedCombinations > 3) {
                    break;
                }
                System.out.println("Combinations: " + allowedCombinations);
            } else if (missing && changed) {
                allowedCombinations = 1;
            }
        }

        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x].type == Type.DAMAGED) {
                    Iterator<String> colours = List.of("\u001b[42m", "\u001b[43m", "\u001b[45m", "\u001b[46m").iterator();
                    SearchResult search = countArea(x, y, grid);
                    for (Point2 exit : search.exits) {
                        ConnectResult result = connectedTo(exit.x(), exit.y(), grid);
                        if (search.area.containsAll(result.exits)) {
                            if (!exits.containsKey(result.exits.iterator().next())) {
                                String colour = colours.hasNext() ? colours.next() : "\u001b[44m";
                                for (Point2 toColour : result.exits) {
                                    exits.put(toColour, colour);
                                }
                            }
                        } else {
                            for (Point2 colour : result.exits) {
                                exits.putIfAbsent(colour, "\u001b[41m");
                            }
                        }
                    }
//                    for (Point2 p : search.area) {
//                        grid[p.y()][p.x()] = new Tile(Type.OBSTRUCTION);
//                    }

//                    System.out.println("Area: " + search.area.size());
//                    System.out.println("Exits: " + search.exits.size());
                }
            }
        }

        ConnectResult connectedResult = connectedTo(0, 0, grid);
        StringBuilder text = new StringBuilder();

        String previous = null;
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
//                String colour = exits.getOrDefault(new Point2(x, y), "\u001b[40m");
                String colour = connectedResult.connected.contains(new Point2(x, y)) ? "\u001b[42m" : connectedResult.exits.contains(new Point2(x, y)) ? "\u001b[41m" : "\u001b[40m";
                if (!colour.equals(previous)) {
                    System.out.print(colour);
                    previous = colour;
                }
                Tile tile = grid[y][x];
                if (tile.type == Type.TRACE) {
                    if (tile.top && tile.down) {
                        text.append('|');
                        System.out.print('|');
                    } else if (tile.left && tile.right) {
                        text.append('-');
                        System.out.print('-');
                    } else if (tile.right && tile.down) {
                        text.append('F');
                        System.out.print('F');
                    } else if (tile.left && tile.down) {
                        text.append('7');
                        System.out.print('7');
                    } else if (tile.top && tile.right) {
                        text.append('L');
                        System.out.print('L');
                    } else if (tile.top && tile.left) {
                        text.append('J');
                        System.out.print('J');
                    }
                } else if (tile.type == Type.DAMAGED) {
                    text.append('.');
                    System.out.print('.');
                } else if (tile.type == Type.OBSTRUCTION) {
                    text.append('#');
                    System.out.print('#');
                }
            }
            text.append('\n');
            System.out.println();
        }

        System.out.print("\u001b[49m");
        System.out.println("\n\n\n\n\n\n");
        System.out.println(text);

        long part2 = 0;
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                Tile tile = grid[y][x];
                if (tile.type == Type.TRACE) {
                    long tilePrint = 0;
                    if (tile.top && tile.down) {
                        tilePrint = 2;
                    } else if (tile.left && tile.right) {
                        tilePrint = 3;
                    } else if (tile.right && tile.down) {
                        tilePrint = 5;
                    } else if (tile.left && tile.down) {
                        tilePrint = 7;
                    } else if (tile.top && tile.right) {
                        tilePrint = 11;
                    } else if (tile.top && tile.left) {
                        tilePrint = 13;
                    }
                    part2 += tilePrint * (1 + y + x * 1000);
                }
            }
        }
        return new Result(part1, part2);
    }

    public ConnectResult connectedTo(int x, int y, Tile[][] grid) {
        Set<Point2> searched = new HashSet<>();
        Set<Point2> tiles = new HashSet<>();
        Set<Point2> exits = new HashSet<>();
        tiles.add(new Point2(x, y));
        searched.addAll(tiles);
        while (!tiles.isEmpty()) {
            Set<Point2> newTiles = new HashSet<>();
            for (Point2 p : tiles) {
                if (grid[p.y()][p.x()].top && p.y() > 0) {
                    Point2 np = new Point2(p.x(), p.y() - 1);
                    if (grid[p.y() - 1][p.x()].down) {
                        if (searched.add(np)) {
                            newTiles.add(np);
                        }
                    } else {
                        exits.add(np);
                    }
                }
                if (grid[p.y()][p.x()].left && p.x() > 0) {
                    Point2 np = new Point2(p.x() - 1, p.y());
                    if (grid[p.y()][p.x() - 1].right) {
                        if (searched.add(np)) {
                            newTiles.add(np);
                        }
                    } else {
                        exits.add(np);
                    }
                }
                if (grid[p.y()][p.x()].right && p.x() < grid[p.y()].length - 1) {
                    Point2 np = new Point2(p.x() + 1, p.y());
                    if (grid[p.y()][p.x() + 1].left) {
                        if (searched.add(np)) {
                            newTiles.add(np);
                        }
                    } else {
                        exits.add(np);
                    }
                }
                if (grid[p.y()][p.x()].down && p.y() < grid.length - 1) {
                    Point2 np = new Point2(p.x(), p.y() + 1);
                    if (grid[p.y() + 1][p.x()].top) {
                        if (searched.add(np)) {
                            newTiles.add(np);
                        }
                    } else {
                        exits.add(np);
                    }
                }
            }
            tiles = newTiles;
        }
        return new ConnectResult(searched, exits);
    }

    public SearchResult countArea(int x, int y, Tile[][] grid) {
        Set<Point2> result = new HashSet<>();
        Point2 start = new Point2(x, y);
        result.add(start);
        Set<Point2> check = new HashSet<>();
        check.add(start);
        Set<Point2> exits = new HashSet<>();
        while (!check.isEmpty()) {
            Set<Point2> newCheck = new HashSet<>();
            for (Point2 p : check) {
                if (p.y() > 0 && grid[p.y() - 1][p.x()].type == Type.DAMAGED) {
                    Point2 np = new Point2(p.x(), p.y() - 1);
                    if (result.add(np)) {
                        newCheck.add(np);
                    }
                }
                if (p.x() > 0 && grid[p.y()][p.x() - 1].type == Type.DAMAGED) {
                    Point2 np = new Point2(p.x() - 1, p.y());
                    if (result.add(np)) {
                        newCheck.add(np);
                    }
                }
                if (p.x() < grid[p.y()].length - 1 && grid[p.y()][p.x() + 1].type == Type.DAMAGED) {
                    Point2 np = new Point2(p.x() + 1, p.y());
                    if (result.add(np)) {
                        newCheck.add(np);
                    }
                }
                if (p.y() < grid.length - 1 && grid[p.y() + 1][p.x()].type == Type.DAMAGED) {
                    Point2 np = new Point2(p.x(), p.y() + 1);
                    if (result.add(np)) {
                        newCheck.add(np);
                    }
                }

                if (p.y() > 0 && grid[p.y() - 1][p.x()].down) {
                    Point2 np = new Point2(p.x(), p.y() - 1);
                    exits.add(np);
                }
                if (p.x() > 0 && grid[p.y()][p.x() - 1].right) {
                    Point2 np = new Point2(p.x() - 1, p.y());
                    exits.add(np);
                }
                if (p.x() < grid[p.y()].length - 1 && grid[p.y()][p.x() + 1].left) {
                    Point2 np = new Point2(p.x() + 1, p.y());
                    exits.add(np);
                }
                if (p.y() < grid.length - 1 && grid[p.y() + 1][p.x()].top) {
                    Point2 np = new Point2(p.x(), p.y() + 1);
                    exits.add(np);
                }
            }
            check = newCheck;
        }
        return new SearchResult(result, exits);
    }

    public Tile[][] success = null;

    public void bruteForce(List<Point2> points, int index, Set<Set<Point2>> otherAreas, int allowedCombinations, Set<Point2> exits, int areas, Set<Point2> totalArea, Set<Map<Point2, Tile>> solutions, Tile[][] grid) {
        if (index >= points.size()) {
            Set<Point2> test = new HashSet<>(totalArea);
            if (!exits.isEmpty()) {
                for (Point2 p : exits) {
                    ConnectResult connected = connectedTo(p.x(), p.y(), grid);
                    test.removeAll(connected.connected);
                }
            } else {
                Point2 p = totalArea.iterator().next();
                ConnectResult connected = connectedTo(p.x(), p.y(), grid);
                test.removeAll(connected.connected);
            }
            if (!test.isEmpty()) {
                return;
            }
            Map<Point2, Tile> solution = new HashMap<>();
            for (Point2 p : points) {
                solution.put(p, grid[p.y()][p.x()]);
            }
            solutions.add(solution);
//            if (exits.size() > 2 && areas < allowedCombinations) {
//                for (Set<Point2> otherArea : otherAreas) {
//                    Set<Point2> newTotalArea = new HashSet<>(totalArea);
//                    newTotalArea.addAll(otherArea);
//                    Set<Point2> newExits = new HashSet<>();
//                    Set<Set<Point2>> newOtherAreas = new HashSet<>(otherAreas);
//                    newOtherAreas.remove(otherArea);
//                    for (Point2 exit : exits) {
//                        ConnectResult connection = connectedTo(exit.x(), exit.y(), grid);
//                        if (!newTotalArea.containsAll(connection.exits)) {
//                            newExits.add(exit);
//                        }
//                    }
//                    Point2 p = otherArea.iterator().next();
//                    SearchResult search = countArea(p.x(), p.y(), grid);
//                    for (Point2 newExit : search.exits) {
//                        ConnectResult connection = connectedTo(newExit.x(), newExit.y(), grid);
//                        if (!newTotalArea.containsAll(connection.exits)) {
//                            newExits.add(newExit);
//                            for (Point2 exit : connection.exits) {
//                                if (!otherArea.contains(exit)) {
//                                    newOtherAreas.add(countArea(exit.x(), exit.y(), grid).area);
//                                }
//                            }
//                        }
//                    }
//                    bruteForce(new ArrayList<>(otherArea), 0, newOtherAreas, allowedCombinations, newExits, areas + 1, newTotalArea, grid);
//                    if (success != null) {
//                        return;
//                    }
//                }
//            if (exits.size() <= 2) {
//                success = grid;
//            }
            return;
        }
        Point2 p = points.get(index);
        int x = p.x();
        int y = p.y();

        boolean above = y > 0 && grid[y - 1][x].down;
        boolean left = x > 0 && grid[y][x - 1].right;
        boolean right = x < grid[y].length - 1 && grid[y][x + 1].left;
        boolean down = y < grid.length - 1 && grid[y + 1][x].top;

        boolean nabove = y == 0 || grid[y - 1][x].type != Type.DAMAGED && !grid[y - 1][x].down;
        boolean nleft = x == 0 || grid[y][x - 1].type != Type.DAMAGED && !grid[y][x - 1].right;
        boolean nright = x == grid[y].length - 1 || grid[y][x + 1].type != Type.DAMAGED && !grid[y][x + 1].left;
        boolean ndown = y == grid.length - 1 || grid[y + 1][x].type != Type.DAMAGED && !grid[y + 1][x].top;

        if (!nabove && !nleft && !right && !down) {
            grid[y][x] = Tile.TOP_LEFT;
            bruteForce(points, index + 1, otherAreas, allowedCombinations, exits, areas, totalArea, solutions, grid);
            if (success != null) {
                return;
            }
        }

        if (!nabove && !left && !nright && !down) {
            grid[y][x] = Tile.TOP_RIGHT;
            bruteForce(points, index + 1, otherAreas, allowedCombinations, exits, areas, totalArea, solutions, grid);
            if (success != null) {
                return;
            }
        }

        if (!nabove && !left && !right && !ndown) {
            grid[y][x] = Tile.TOP_DOWN;
            bruteForce(points, index + 1, otherAreas, allowedCombinations, exits, areas, totalArea, solutions, grid);
            if (success != null) {
                return;
            }
        }

        if (!above && !nleft && !nright && !down) {
            grid[y][x] = Tile.LEFT_RIGHT;
            bruteForce(points, index + 1, otherAreas, allowedCombinations, exits, areas, totalArea, solutions, grid);
            if (success != null) {
                return;
            }
        }

        if (!above && !nleft && !right && !ndown) {
            grid[y][x] = Tile.LEFT_DOWN;
            bruteForce(points, index + 1, otherAreas, allowedCombinations, exits, areas, totalArea, solutions, grid);
            if (success != null) {
                return;
            }
        }

        if (!above && !left && !nright && !ndown) {
            grid[y][x] = Tile.RIGHT_DOWN;
            bruteForce(points, index + 1, otherAreas, allowedCombinations, exits, areas, totalArea, solutions, grid);
            if (success != null) {
                return;
            }
        }

        grid[y][x] = Tile.DAMAGED;
    }

    public TotalArea combineAreas(Set<Point2> area, List<ConnectResult> results, Tile[][] grid) {
        Map<Set<Point2>, TotalArea> areas = new HashMap<>();
        areas.put(area, new TotalArea(-1, area, results));
        while (!areas.isEmpty()) {
            Map<Set<Point2>, TotalArea> newAreas = new HashMap<>();
            for (TotalArea totalArea : areas.values()) {
                area = totalArea.area;
                results = totalArea.connections;
                for (ConnectResult result : results) {
                    Point2 otherArea = null;
                    for (Point2 exit : result.exits) {
                        if (!area.contains(exit)) {
                            otherArea = exit;
                            break;
                        }
                    }
                    SearchResult countOther = countArea(otherArea.x(), otherArea.y(), grid);
                    int newExitCount = 0;
                    Set<Point2> combinedArea = new HashSet<>();
                    combinedArea.addAll(area);
                    combinedArea.addAll(countOther.area);
                    List<ConnectResult> newResults = new ArrayList<>();
                    for (ConnectResult thisResult : results) {
                        if (!combinedArea.containsAll(thisResult.exits)) {
                            newResults.add(thisResult);
                            newExitCount++;
                        }
                    }

                    for (Point2 otherExit : countOther.exits) {
                        ConnectResult otherResult = connectedTo(otherExit.x(), otherExit.y(), grid);
                        if (!combinedArea.containsAll(otherResult.exits)) {
                            newResults.add(otherResult);
                            newExitCount++;
                        }
                    }
                    if (newExitCount == 2 || newExitCount == 0) {
                        return new TotalArea(newExitCount, combinedArea, newResults);
                    }
                    newAreas.put(combinedArea, new TotalArea(newExitCount, combinedArea, newResults));
                }
            }
            areas = newAreas;
        }
        throw new RuntimeException();
    }

    public Tile[][] copy(Tile[][] grid) {
        Tile[][] copy = new Tile[grid.length][grid.length];
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid.length; x++) {
                copy[y][x] = grid[y][x];
            }
        }
        return copy;
    }

    public record TotalArea(int exitCount, Set<Point2> area, List<ConnectResult> connections) {

    }

    public record ConnectResult(Set<Point2> connected, Set<Point2> exits) {
    }

    public record SearchResult(Set<Point2> area, Set<Point2> exits) {
    }

    public record Tile(Type type, boolean top, boolean left, boolean right, boolean down) {

        public static final Tile OBSTRUCTION = new Tile(Type.OBSTRUCTION);
        public static final Tile DAMAGED = new Tile(Type.DAMAGED);
        public static final Tile TOP_LEFT = new Tile(true, true, false, false);
        public static final Tile TOP_RIGHT = new Tile(true, false, true, false);
        public static final Tile TOP_DOWN = new Tile(true, false, false, true);
        public static final Tile LEFT_RIGHT = new Tile(false, true, true, false);
        public static final Tile LEFT_DOWN = new Tile(false, true, false, true);
        public static final Tile RIGHT_DOWN = new Tile(false, false, true, true);

        public Tile(Type type) {
            this(type, false, false, false, false);
        }

        public Tile(boolean top, boolean left, boolean right, boolean down) {
            this(Type.TRACE, top, left, right, down);
        }
    }

    public enum Type {
        OBSTRUCTION, DAMAGED, TRACE;
    }

}
