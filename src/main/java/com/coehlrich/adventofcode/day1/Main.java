package com.coehlrich.adventofcode.day1;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;

import java.util.Comparator;

public class Main implements Day {

    @Override
    public Result execute(String input) {
        int[] array = input.lines().mapToInt(Integer::parseInt).toArray();
        Int2IntMap map = new Int2IntOpenHashMap();
        for (int a : array) {
            map.put(a, map.get(a) + 1);
        }
        int[] sorted = map.int2IntEntrySet().stream().sorted(Comparator.comparingInt(Int2IntMap.Entry::getIntValue).reversed()).mapToInt(Int2IntMap.Entry::getIntKey).toArray();
        int length = sorted.length;
        return new Result(sorted[0] * sorted[1] * sorted[2], sorted[length - 1] * sorted[length - 2] * sorted[length - 3]);
    }

}
