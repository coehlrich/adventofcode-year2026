package com.coehlrich.adventofcode.day11;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;

public class Main implements Day {

    @Override
    public Result execute(String input) {
        String[] lines = input.lines().toArray(String[]::new);
        long part1 = 2026;
        for (String line : lines) {
            String[] split = line.split(" ");
            if (split.length > 5) {
                long cn = Long.parseLong(split[8]);
                if (split[7].equals(">") && part1 <= cn) {
                    continue;
                } else if (split[7].equals("<") && part1 >= cn) {
                    continue;
                }
            }

            if (split[3].equals("+")) {
                part1 += Long.parseLong(split[4]);
            } else if (split[3].equals("-")) {
                part1 = Long.parseLong(split[2]) - part1;
            }
        }

        return new Result(part1, 0);
    }
    
}
