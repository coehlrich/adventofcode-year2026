package com.coehlrich.adventofcode.day11;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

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

        LongSet part2 = new LongOpenHashSet();
        part2.add(2026);
        for (int i = lines.length - 1; i >= 0; i--) {
            System.out.println("index: " + i);
            System.out.println("size: " + part2.size());
            String[] split = lines[i].split(" ");
            long operand = split[3].equals("+") ? Long.parseLong(split[4]) : Long.parseLong(split[2]);
            long compare = split.length > 5 ? Long.parseLong(split[8]) : 0;
            LongSet newPart2 = new LongOpenHashSet();
            for (long v : part2) {
                long nv = split[3].equals("+") ? v - operand : operand - v;
                if (split.length <= 5) {
                    newPart2.add(nv);
                } else if (split[7].equals(">")) {
                    if (nv > compare) {
                        newPart2.add(nv);
                    }
                    if (v <= compare) {
                        newPart2.add(v);
                    }
                } else if (split[7].equals("<")) {
                    if (nv < compare) {
                        newPart2.add(nv);
                    }
                    if (v >= compare) {
                        newPart2.add(v);
                    }
                }
            }
            part2 = newPart2;
        }
        return new Result(part1, part2.size());
    }
    
}
