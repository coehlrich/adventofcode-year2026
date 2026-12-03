package com.coehlrich.adventofcode.day3;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;

public class Main implements Day {

    @Override
    public Result execute(String input) {
        String[] lines = input.lines().toArray(String[]::new);
        boolean[][] map = new boolean[lines.length][lines[0].length()];
        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                map[y][x] = lines[y].charAt(x) == '#';
            }
        }

        int part1 = 0;
        int part2 = 0;
        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                if (map[y][x]) {
                    for (int dx = 1; x + dx < map[y].length && y + dx < map.length; dx++) {
                        if (map[y][x + dx]
                                && map[y + dx][x]
                                && map[y + dx][x + dx]) {
                            part1++;
                        }
                        for (int dy = 0; y + dy + dx < map.length && dy <= x; dy++) {
                            if (map[y + dy][x + dx]
                                    && map[y + dy + dx][x + dx - dy]
                                    && map[y + dx][x - dy]) {
                                part2++;
                            }
                        }
                    }
                }
            }
        }
        return new Result(part1, part2);
    }

}
