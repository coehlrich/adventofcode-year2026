package com.coehlrich.adventofcode.day11;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

import java.util.HashSet;
import java.util.Set;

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

            part1 = switch (split[3]) {
                case "+" -> part1 + Long.parseLong(split[4]);
                case "-" -> Long.parseLong(split[2]) - part1;
                default -> throw new IllegalArgumentException("Unexpected value: " + split[3]);
            };
        }

        Set<Range> part2 = new HashSet<>();
        part2.add(new Range(2026, 2026));
        for (int i = lines.length - 1; i >= 0; i--) {
//            System.out.println("index: " + i);
//            System.out.println("size: " + part2.size());
            String[] split = lines[i].split(" ");
            long operand = switch (split[3]) {
                case "+" -> Long.parseLong(split[4]);
                case "-" -> Long.parseLong(split[2]);
                default -> throw new IllegalArgumentException("Unexpected value: " + split[3]);
            };
            long compare = split.length > 5 ? Long.parseLong(split[8]) : 0;
            Set<Range> newPart2 = new HashSet<>();
            for (Range range : part2) {
                Range nr = switch (split[3]) {
                    case "+" -> new Range(range.start - operand, range.end - operand);
                    case "-" -> new Range(operand - range.end, operand - range.start);
                    default -> throw new IllegalArgumentException("Unexpected value: " + split[3]);
                };
                if (split.length <= 5) {
                    newPart2.add(nr);
                } else if (split[7].equals(">")) {
                    nr = new Range(Math.max(nr.start, compare + 1), nr.end);
                    if (nr.start > nr.end) {
                        nr = null;
                    }
                    range = new Range(range.start, Math.min(range.end, compare));
                    if (range.start > range.end) {
                        range = null;
                    }

                    if (nr != null && range != null && range.end + 1 == nr.start) {
                        nr = new Range(range.start, nr.end);
                        range = null;
                    }

                    if (nr != null) {
                        newPart2.add(nr);
                    }

                    if (range != null) {
                        newPart2.add(range);
                    }
                } else if (split[7].equals("<")) {
                    nr = new Range(nr.start, Math.min(nr.end, compare - 1));
                    if (nr.start > nr.end) {
                        nr = null;
                    }
                    range = new Range(Math.max(range.start, compare), range.end);
                    if (range.start > range.end) {
                        range = null;
                    }

                    if (nr != null && range != null && nr.end + 1 == range.start) {
                        nr = new Range(nr.start, range.end);
                        range = null;
                    }

                    if (nr != null) {
                        newPart2.add(nr);
                    }

                    if (range != null) {
                        newPart2.add(range);
                    }
                }
            }
            part2 = newPart2;
        }
        return new Result(part1, part2.stream().mapToLong(Range::count).sum());
    }
    
    public record Range(long start, long end) {
        public long count() {
            return (end - start) + 1;
        }
    }

}
