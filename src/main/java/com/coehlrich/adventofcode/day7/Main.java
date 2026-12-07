package com.coehlrich.adventofcode.day7;

import com.coehlrich.adventofcode.Day;
import com.coehlrich.adventofcode.Result;
import com.coehlrich.adventofcode.util.Point2;

import java.util.*;
import java.util.function.Supplier;
import java.util.regex.Pattern;

public class Main implements Day {

    private static final Pattern EXACT = Pattern.compile("[A-Z]+ is at \\d+,\\d+");
    private static final Pattern OFFSET = Pattern.compile("[A-Z]+ is (-|\\+)\\d+,(-|\\+)\\d+ from [A-Z]+");
    private static final Pattern MIDDLE = Pattern.compile("[A-Z]+ is between [A-Z]+ and [A-Z]+");

    private final Map<String, Supplier<Point2>> things = new HashMap<>();
    private final Map<String, Point2> cache = new HashMap<>();

    @Override
    public Result execute(String input) {
        List<String> lines = new ArrayList<>(input.lines().toList());
        List<String> placed = new ArrayList<>();
        Map<String, Set<String>> thingLines = new HashMap<>();
        for (String line : lines) {
            String[] split = line.split(" ");
            if (EXACT.matcher(line).matches()) {
                String[] coords = split[3].split(",");
                Point2 pos = new Point2(Integer.parseInt(coords[0]), Integer.parseInt(coords[1]));
                things.put(split[0], () -> pos);
                placed.add(line);
            }
        }

        lines.removeAll(placed);
        placed = new ArrayList<>();
        boolean addToThingLines = false;
        while (!things.containsKey("X") || !things.containsKey("SHOVEL")) {
            Set<String> oneKnown = new HashSet<>();
            for (String line : lines) {
                String[] split = line.split(" ");
                if (OFFSET.matcher(line).matches()) {
                    String[] offsetC = split[2].split(",");
                    Point2 offset = new Point2(Integer.parseInt(offsetC[0]), Integer.parseInt(offsetC[1]));
                    if (addToThingLines) {
                        thingLines.computeIfAbsent(split[0], _ -> new HashSet<>()).add(line);
                        thingLines.computeIfAbsent(split[4], _ -> new HashSet<>()).add(line);
                    }
                    if (things.containsKey(split[4])) {
                        things.put(split[0], () -> get(split[4]).offset(offset));
                        placed.add(line);
                    } else if (things.containsKey(split[0])) {
                        things.put(split[4], () -> get(split[0]).subtract(offset));
                        placed.add(line);
                    }
                } else if (MIDDLE.matcher(line).matches()) {
                    boolean first = things.containsKey(split[0]);
                    boolean second = things.containsKey(split[3]);
                    boolean third = things.containsKey(split[5]);
                    if (addToThingLines) {
                        thingLines.computeIfAbsent(split[0], _ -> new HashSet<>()).add(line);
                        thingLines.computeIfAbsent(split[3], _ -> new HashSet<>()).add(line);
                        thingLines.computeIfAbsent(split[5], _ -> new HashSet<>()).add(line);
                    }
                    if (second && third) {
                        things.putIfAbsent(split[0], () -> get(split[3]).offset(get(split[5])).divide(2));
                        placed.add(line);
                    } else if (first && third) {
                        things.putIfAbsent(split[3], () -> get(split[0]).subtract(get(split[5])).multiply(2).offset(get(split[5])));
                        placed.add(line);
                    } else if (first && second) {
                        things.putIfAbsent(split[5], () -> get(split[0]).subtract(get(split[3])).multiply(2).offset(get(split[3])));
                        placed.add(line);
                    } else if (first || second || third) {
                        oneKnown.add(line);
                    }
                } else {
                    throw new RuntimeException(line);
                }
            }
            lines.removeAll(placed);
            if (placed.isEmpty()) {
                if (addToThingLines) {
                    for (Map.Entry<String, Set<String>> entry : thingLines.entrySet()) {
//                        if (entry.getValue().size() == 1 && !Set.of("SHOVEL", "X").contains(entry.getKey())) {
//                            placed.addAll(entry.getValue());
//                        }
                        if (entry.getValue().size() >= 2) {
                            List<String> values = new ArrayList<>();
                            for (String line : entry.getValue()) {
                                if (MIDDLE.matcher(line).matches()) {
                                    values.add(line);
                                }
                            }
                            int first = -1;
                            int second = -1;
                            loop: for (int i = 0; i < values.size(); i++) {
                                for (int j = 0; j < values.size(); j++) {
                                    if (i != j) {
                                        Set<String> things = new HashSet<>();
                                        String[] firstSplit = values.get(i).split(" ");
                                        String[] secondSplit = values.get(j).split(" ");
                                        things.add(firstSplit[0]);
                                        things.add(firstSplit[3]);
                                        things.add(firstSplit[5]);
                                        things.add(secondSplit[0]);
                                        things.add(secondSplit[3]);
                                        things.add(secondSplit[5]);
                                        if (things.size() == 4) {
                                            first = i;
                                            second = j;
                                            break loop;
                                        }
                                    }
                                }
                            }
                            if (first != -1) {
                                String[] firstSplit = values.get(first).split(" ");
                                String[] secondSplit = values.get(second).split(" ");
                                boolean firstEqual = firstSplit[0].equals(secondSplit[0]);
                                boolean secondEqual = firstSplit[3].equals(secondSplit[3]);
                                boolean thirdEqual = firstSplit[5].equals(secondSplit[5]);
                                boolean secondThirdEqual = firstSplit[3].equals(secondSplit[5]);
                                boolean thirdSecondEqual = firstSplit[5].equals(secondSplit[3]);
                                boolean registered = false;
                                Set<String> set = new HashSet<>();
                                if (firstEqual && secondEqual) {
                                    if (things.containsKey(firstSplit[5])) {
                                        things.putIfAbsent(secondSplit[5], () -> get(firstSplit[5]));
                                        registered = true;
                                    } else if (things.containsKey(secondSplit[5])) {
                                        things.putIfAbsent(firstSplit[5], () -> get(secondSplit[5]));
                                        registered = true;
                                    }
                                    set.add(firstSplit[0]);
                                    set.add(firstSplit[3]);
                                } else if (firstEqual && thirdEqual) {
                                    if (things.containsKey(firstSplit[3])) {
                                        things.putIfAbsent(secondSplit[3], () -> get(firstSplit[3]));
                                        registered = true;
                                    } else if (things.containsKey(secondSplit[3])) {
                                        things.putIfAbsent(firstSplit[3], () -> get(secondSplit[3]));
                                        registered = true;
                                    }

                                    set.add(firstSplit[0]);
                                    set.add(firstSplit[5]);
                                } else if (secondEqual && thirdEqual) {
                                    if (things.containsKey(firstSplit[0])) {
                                        things.putIfAbsent(secondSplit[0], () -> get(firstSplit[0]));
                                        registered = true;
                                    } else if (things.containsKey(secondSplit[0])) {
                                        things.putIfAbsent(firstSplit[0], () -> get(secondSplit[0]));
                                        registered = true;
                                    }

                                    set.add(firstSplit[3]);
                                    set.add(firstSplit[5]);
                                } else if (firstEqual && secondThirdEqual) {
                                    if (things.containsKey(firstSplit[5])) {
                                        things.putIfAbsent(secondSplit[3], () -> get(firstSplit[5]));
                                        registered = true;
                                    } else if (things.containsKey(secondSplit[3])) {
                                        things.putIfAbsent(firstSplit[5], () -> get(secondSplit[3]));
                                        registered = true;
                                    }
                                    set.add(firstSplit[0]);
                                    set.add(firstSplit[3]);
                                } else if (firstEqual && thirdSecondEqual) {
                                    if (things.containsKey(firstSplit[3])) {
                                        things.putIfAbsent(secondSplit[5], () -> get(firstSplit[3]));
                                        registered = true;
                                    } else if (things.containsKey(secondSplit[5])) {
                                        things.putIfAbsent(firstSplit[3], () -> get(secondSplit[5]));
                                        registered = true;
                                    }
                                    set.add(firstSplit[0]);
                                    set.add(firstSplit[5]);
                                } else if (secondThirdEqual && thirdSecondEqual) {
                                    if (things.containsKey(firstSplit[0])) {
                                        things.putIfAbsent(secondSplit[0], () -> get(firstSplit[0]));
                                        registered = true;
                                    } else if (things.containsKey(secondSplit[0])) {
                                        things.putIfAbsent(firstSplit[0], () -> get(secondSplit[0]));
                                        registered = true;
                                    }
                                    set.add(firstSplit[3]);
                                    set.add(firstSplit[5]);
                                }
                                if (registered) {// && set.stream().map(thingLines::get).anyMatch(matches -> matches.size() == 2)) {
                                    placed.add(values.get(first));
                                    placed.add(values.get(second));
                                }
                            }
                        }
                    }
                    for (String line : oneKnown) {
                        if (line.equals("WQJCR is between BBQRR and VPK")) {
//                            System.out.println();
                        }
                        if (MIDDLE.matcher(line).matches()) {
                            String[] firstMiddle = line.split(" ");
                            if (things.containsKey(firstMiddle[0])) {
                                List<OffsetState> firstOffsetStates = new ArrayList<>();
                                for (String firstMiddleThing : thingLines.get(firstMiddle[3])) {
                                    if (OFFSET.matcher(firstMiddleThing).matches()) {
                                        String[] firstOffset = firstMiddleThing.split(" ");
                                        String[] offsetC = firstOffset[2].split(",");
                                        Point2 firstOffsetOffset = new Point2(Integer.parseInt(offsetC[0]), Integer.parseInt(offsetC[1]));
                                        String firstOtherThing = firstOffset[0];
                                        if (firstOffset[0].equals(firstMiddle[3])) {
                                            firstOffsetOffset = new Point2(0, 0).subtract(firstOffsetOffset);
                                            firstOtherThing = firstOffset[4];
                                        }
                                        String firstOffsetString = firstMiddleThing;
                                        firstOffsetStates.add(new OffsetState(firstOffsetString, firstOffset, firstOffsetOffset, firstOtherThing));
                                    }
                                }

                                List<OffsetState> secondOffsetStates = new ArrayList<>();
                                for (String firstMiddleThing : thingLines.get(firstMiddle[5])) {
                                    if (OFFSET.matcher(firstMiddleThing).matches()) {
                                        String[] secondOffset = firstMiddleThing.split(" ");
                                        String[] offsetC = secondOffset[2].split(",");
                                        Point2 secondOffsetOffset = new Point2(Integer.parseInt(offsetC[0]), Integer.parseInt(offsetC[1]));
                                        String secondOtherThing = secondOffset[0];
                                        if (secondOffset[0].equals(firstMiddle[5])) {
                                            secondOffsetOffset = new Point2(0, 0).subtract(secondOffsetOffset);
                                            secondOtherThing = secondOffset[4];
                                        }
                                        String secondOffsetString = firstMiddleThing;
                                        secondOffsetStates.add(new OffsetState(secondOffsetString, secondOffset, secondOffsetOffset, secondOtherThing));
                                    }
                                }

                                OffsetState firstOffsetState = null;
                                OffsetState secondOffsetState = null;
                                loop: for (OffsetState firstOffset : firstOffsetStates) {
                                    for (OffsetState secondOffset : secondOffsetStates) {
                                        if (firstOffset.offset.equals(secondOffset.offset) || firstOffset.offset.offset(secondOffset.offset).equals(new Point2(0, 0))) {
                                            firstOffsetState = firstOffset;
                                            secondOffsetState = secondOffset;
                                            break loop;
                                        }
                                    }
                                }

                                if (firstOffsetState != null && secondOffsetState != null) {
                                    Set<String> otherOffsetUses = new HashSet<>(thingLines.get(firstOffsetState.otherThing));
                                    otherOffsetUses.retainAll(thingLines.get(secondOffsetState.otherThing));
                                    if (otherOffsetUses.size() == 1) {
                                        String secondMiddleString = otherOffsetUses.iterator().next();
                                        if (MIDDLE.matcher(secondMiddleString).matches()) {
                                            String[] secondMiddle = secondMiddleString.split(" ");
                                            if (!things.containsKey(secondMiddle[0]) && (secondMiddle[3].equals(firstOffsetState.otherThing) && secondMiddle[5].equals(secondOffsetState.otherThing)
                                                    || secondMiddle[5].equals(firstOffsetState.otherThing) && secondMiddle[3].equals(secondOffsetState.otherThing))) {
                                                boolean registered = false;
                                                if (firstOffsetState.offset.offset(secondOffsetState.offset).equals(new Point2(0, 0))) {
                                                    things.putIfAbsent(secondMiddle[0], () -> get(firstMiddle[0]));
                                                    registered = true;
                                                } else if (firstOffsetState.offset.equals(secondOffsetState.offset)) {
                                                    final Point2 finalOffset = firstOffsetState.offset;
                                                    things.putIfAbsent(secondMiddle[0], () -> get(firstMiddle[0]).offset(finalOffset));
                                                    registered = true;
                                                }
                                                if (registered) {
                                                    placed.add(line);
                                                    placed.add(firstOffsetState.string);
                                                    placed.add(secondOffsetState.string);
                                                    placed.add(secondMiddleString);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    lines.removeAll(placed);
                    thingLines = new HashMap<>();
                } else {
                    addToThingLines = true;
                }
            }
            placed = new ArrayList<>();
        }

        Point2 shovel = get("SHOVEL");
        Point2 barrel = get("X");
        return new Result(shovel.x() + "," + shovel.y(), barrel.x() + "," + barrel.y());
    }

    public Point2 get(String name) {
        if (cache.containsKey(name)) {
            return cache.get(name);
        }
        Point2 result = things.get(name).get();
        cache.put(name, result);
        return result;
    }

    public record OffsetState(String string, String[] split, Point2 offset, String otherThing) {}

}
