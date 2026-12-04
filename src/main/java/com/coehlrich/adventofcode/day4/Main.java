package com.coehlrich.adventofcode.day4;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;

import it.unimi.dsi.fastutil.ints.Int2CharMap;
import it.unimi.dsi.fastutil.ints.Int2CharOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;

public class Main implements Day {

    @Override
    public Result execute(String input) {
        int part1 = 0;
        String[] lines = input.lines().toArray(String[]::new);
        for (String line : lines) {
            part1 += solve(line);
        }
        return new Result(part1, solve(input.replace("\n", "")));
    }

    public int solve(String line) {
        IntList indexes = new IntArrayList();
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) != '?') {
                indexes.add(i);
            }
        }
        int length = 1;
        while (!checkPart1(length, line, indexes)) {
            length++;
        }
        return length;
    }

    public boolean checkPart1(int length, String line, IntList indexes) {
        if (indexes.isEmpty()) {
            return true;
        }

        Int2CharMap chars = new Int2CharOpenHashMap();
        for (int i : indexes) {
            if (chars.containsKey(i % length)) {
                if (chars.get(i % length) != line.charAt(i)) {
                    return false;
                }
            } else {
                chars.put(i % length, line.charAt(i));
            }
        }
        return true;
    }

}
