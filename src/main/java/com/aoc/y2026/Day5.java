package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;
import com.aoc.y2023.helper.ParseUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day5 {

    public static void main(String[] args) {
        task1And2();
    }

    public static void task1And2() {
        String line = FilesUtils.readFile("aoc_2026/day5.txt").getFirst();
        List<String> items = ParseUtils.splitByDelimiter(line, " ");
        List<Operation> buttons = new ArrayList<>();
        for (String item : items) {
            item = item.substring(1, item.length() - 1);
            if (item.startsWith("*")) {
                buttons.add(new Operation(OperatorType.MULTIPLY, Integer.parseInt(item.substring(1))));
            } else if (item.startsWith("/")) {
                buttons.add(new Operation(OperatorType.DIVIDE, Integer.parseInt(item.substring(1))));
            } else if (item.contains("->")) {
                List<Integer> values = ParseUtils.splitByDelimiter(item, "->").stream()
                        .map(Integer::parseInt)
                        .toList();
                buttons.add(new Operation(OperatorType.REPLACE, values.getFirst(), values.getLast()));
            } else if (item.equals("oct")) {
                buttons.add(new Operation(OperatorType.OCTAL));
            } else if (item.equals("bksp")) {
                buttons.add(new Operation(OperatorType.DELETE_LAST));
            } else {
                buttons.add(new Operation(OperatorType.SET, Integer.parseInt(item)));
            }
        }

        long sum = calculateSumPart1(buttons);
        System.out.println("Task1: " + sum);

         sum = calculateSumPart2(buttons);
        System.out.println("Task2: " + sum);
    }

    private static long calculateSumPart1(List<Operation> buttons) {
        Set<Integer> allNumbers = findNumbersPart1(buttons, 0, 0);
        long sum = allNumbers.stream().mapToLong(value -> value).sum();
        return sum;
    }

    private static Set<Integer> findNumbersPart1(List<Operation> buttons, int current, int times) {
        if (times == 3) {
            return Set.of(current);
        }
        Set<Integer> allNumbers = new HashSet<>();
        allNumbers.add(current);
        for (Operation button : buttons) {
            int nextCur = button.apply(current);
            Set<Integer> res = findNumbersPart1(buttons, nextCur, times + 1);
            allNumbers.addAll(res);
        }
        return allNumbers;
    }


    private static long calculateSumPart2(List<Operation> buttons) {
        Set<Integer> allNumbers = findNumbersPart2(buttons, 0, new HashSet<>());
        long sum = allNumbers.stream().mapToLong(value -> value).sum();
        return sum;
    }

    private static Set<Integer> findNumbersPart2(List<Operation> buttons, int current, Set<Integer> visited) {
        var strValue = String.valueOf(current);
        if (strValue.length() > 4) {
            return Set.of(0);
        }
        if (!visited.add(current)) {
            return Set.of(0);
        }

        Set<Integer> allNumbers = new HashSet<>();
        allNumbers.add(current);
        for (Operation button : buttons) {
            int nextCur = button.apply(current);
            Set<Integer> res = findNumbersPart2(buttons, nextCur, visited);
            allNumbers.addAll(res);
        }
        return allNumbers;
    }

    enum OperatorType {
        SET, MULTIPLY, DIVIDE, REPLACE, OCTAL, DELETE_LAST;

    }

    static class Operation {
        OperatorType type;
        int value1;
        int value2;

        public Operation(OperatorType type, int value) {
            this.type = type;
            this.value1 = value;
        }

        public Operation(OperatorType type) {
            this.type = type;
        }

        public Operation(OperatorType type, int value1, int value2) {
            this.type = type;
            this.value1 = value1;
            this.value2 = value2;
        }

        int apply(Integer input) {
            if (this.type == OperatorType.SET) {
                if (input == 0) {
                    return this.value1;
                }
                String concat = input + "" + this.value1;
                return Integer.parseInt(concat);
            }

            if (this.type == OperatorType.MULTIPLY) {
                return input * this.value1;
            }

            if (this.type == OperatorType.DIVIDE) {
                return input / this.value1;
            }

            if (this.type == OperatorType.REPLACE) {
                String strValue = input.toString();
                var replaced = strValue.replaceAll(String.valueOf(this.value1), String.valueOf(this.value2));
                return Integer.parseInt(replaced);
            }

            if (this.type == OperatorType.OCTAL) {
                var octStr = Integer.toOctalString(input);
                return Integer.parseInt(octStr);
            }

            var strValue = String.valueOf(input);
            if (strValue.length() == 1) {
                return 0;
            }
            strValue = strValue.substring(0, strValue.length() - 1);
            return Integer.parseInt(strValue);

        }
    }

}
