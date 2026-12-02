package com.coehlrich.adventofcode.day2;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;
import it.unimi.dsi.fastutil.chars.Char2LongMap;
import it.unimi.dsi.fastutil.chars.Char2LongOpenHashMap;

import java.util.stream.Collectors;

public class Main implements Day {

    @Override
    public Result execute(String input) {
        input = input.replace("\n", "");
        int part1 = 0;
        String roygbv = "roygbvroygbv";
        for (char c : input.toCharArray()) {
            int start = part1 % 6;
            part1 += roygbv.indexOf(c, start + 1) - start;
        }

        Char2LongMap count = new Char2LongOpenHashMap(input.chars().mapToObj(Integer::valueOf).collect(Collectors.groupingBy(i -> (char) i.intValue(), Collectors.counting())));
        long part2 = 0;
        part2 += count.get('r') * 6;
        count.remove('r');
        for (char c : "vbgyo".toCharArray()) {
            if (count.containsKey(c)) {
                int start = (int) (part2 % 6);
                int value = roygbv.indexOf(c, start + 1) - start;
                part2 += value;
                part2 += (count.get(c) - 1) * 6;
                count.remove(c);
            }
        }
        return new Result(part1, part2);
    }

}
