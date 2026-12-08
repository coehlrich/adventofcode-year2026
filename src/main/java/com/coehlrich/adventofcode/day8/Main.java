package com.coehlrich.adventofcode.day8;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;

public class Main implements Day {

    @Override
    public Result execute(String input) {
        String[] lines = input.lines().toArray(String[]::new);
        String seed = lines[0].replace("Seed: ", "");
        int part1start = Integer.parseInt(lines[1].replace("Password start: ", ""));
        int length = Integer.parseInt(lines[2].replace("Password length: ", ""));

        StringBuilder part1 = new StringBuilder();
        for (int i = 0; i < length; i++) {
            part1.append(getChar(part1start + i, seed));
        }

        long part2Start = part1start + 100000000000000L;
        System.out.println((Math.sqrt(8 * part2Start + 1) - 1) / 2);
        StringBuilder part2 = new StringBuilder();
        for (long i = 0; i < length; i++) {
            part2.append(getChar(part2Start + i, seed));
        }
        return new Result(part1, part2);
    }

    private char getChar(long i, String seed) {
        // https://en.wikipedia.org/wiki/Triangular_number
        if (i <= seed.length()) {
            return seed.charAt((int) i - 1);
        }

        i -= seed.length();
        long n = (long) Math.ceil((Math.sqrt(8 * i + 1) - 1) / 2);
        long pn = n - 1;

        long end = (n * n + n) / 2;
        long start = (pn * pn + pn) / 2;
        long length = end - start;
        i = (length - (i - start));

//        System.out.println(start);
//        System.out.println(end);
        return getChar(n + i, seed);
    }

}
