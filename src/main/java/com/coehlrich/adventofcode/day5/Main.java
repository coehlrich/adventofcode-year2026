package com.coehlrich.adventofcode.day5;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;

import java.util.ArrayList;
import java.util.List;

public class Main implements Day {

    @Override
    public Result execute(String input) {
        List<Int2IntFunction> operations = new ArrayList<>();
        input = input.replace("\n", "");
        for (String operationS : input.split(" ")) {
            operationS = operationS.substring(1, operationS.length() - 1);
            if (operationS.matches("\\d+")) {
                int n = Integer.parseInt(operationS);
                operations.add(value -> value * 10 + n);
            } else if (operationS.matches("\\*\\d+")) {
                int n = Integer.parseInt(operationS.substring(1));
                operations.add(value -> value * n);
            } else if (operationS.matches("/\\d+")) {
                int n = Integer.parseInt(operationS.substring(1));
                operations.add(value -> value / n);
            } else if (operationS.matches("\\d+->\\d+")) {
                String[] parts = operationS.split("->");
                operations.add(value -> Integer.parseInt(Integer.toString(value).replace(parts[0], parts[1])));
            } else if (operationS.equals("oct")) {
                operations.add(value -> Integer.parseInt(Integer.toOctalString(value)));
            } else if (operationS.equals("bksp")) {
                operations.add(value -> value >= 10 ? value / 10 : 0);
            }
        }
        IntSet values = new IntOpenHashSet();
        values.add(0);

        int part1 = 0;
        boolean changed = true;
        for (int i = 0; changed; i++) {
            if (i == 3) {
                part1 = values.intStream().sum();
            }
            changed = false;
            IntSet newValues = new IntOpenHashSet(values);
            for (int value : values) {
                for (Int2IntFunction op : operations) {
                    int newValue = op.applyAsInt(value);
                    if (newValue < 10000 && newValues.add(newValue)) {
                        changed = true;
                    }
                }
            }
            values = newValues;
        }
        return new Result(part1, values.intStream().sum());
    }

}
