package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;
import com.aoc.y2023.helper.ParseUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Day11Part2 {

    static final long BIG = 1_000_000_000_000_000_000L;

    public static void main(String[] args) {
        task2();
    }

    public static void task2() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day11.txt");
        List<Operator> operators = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            var data = ParseUtils.splitByDelimiter(line, " = ").getLast();
            ConditionData cond = null;
            if (data.contains("if")) {
                var afterIfExpr = ParseUtils.splitByDelimiter(data, " if ").getLast();
                var ifDataStr = ParseUtils.splitByDelimiter(afterIfExpr, " ").getLast();
                cond = new ConditionData(Long.parseLong(ifDataStr), Condition.GREATER);
                if (afterIfExpr.contains("<")) {
                    cond = new ConditionData(Long.parseLong(ifDataStr), Condition.LESS);
                }
            }

            if (data.contains(" - ")) {
                var minusData = ParseUtils.splitByDelimiter(data, " - ");
                Operator op = new OperatorMinus(Long.parseLong(minusData.getFirst()), cond);
                operators.add(op);
            } else if (data.contains(" + ")) {
                var plusData = ParseUtils.splitByDelimiter(data, " \\+ ");
                var plusOperandStr = ParseUtils.splitByDelimiter(plusData.getLast(), " ").getFirst();
                Operator op = new OperatorPlus(Long.parseLong(plusOperandStr), cond);
                operators.add(op);
            }
        }

        List<Range> ranges = new ArrayList<>();
        ranges.add(new Range(-BIG, BIG, 1));

        for (Operator operator : operators) {
            List<Range> kept = new ArrayList<>();
            List<Range> toInsert = new ArrayList<>();
            for (Range range : ranges) {
                Range applied = operator.appliedPart(range);
                if (applied != null) {
                    toInsert.add(operator.apply(applied));
                }
                kept.addAll(operator.skippedParts(range));
            }

            List<Range> newRanges = kept;
            for (Range toAdd : toInsert) {
                newRanges = insert(newRanges, toAdd);
            }
            ranges = newRanges;
        }

        long total = 0;
        for (Range range : ranges) {
            if (range.start <= 2026 && 2026 <= range.end) {
                total += range.counter;
            }
        }
        System.out.println("Task2: " + total);
    }

    private static List<Range> insert(List<Range> ranges, Range toAdd) {
        List<Range> newRanges = new ArrayList<>();
        List<Range> overlaps = new ArrayList<>();
        for (Range range : ranges) {
            if (toAdd.start <= range.end && range.start <= toAdd.end) {
                long from = Math.max(range.start, toAdd.start);
                long to = Math.min(range.end, toAdd.end);
                if (range.start < from) {
                    newRanges.add(new Range(range.start, from - 1, range.counter));
                }
                Range overlap = new Range(from, to, range.counter + toAdd.counter);
                newRanges.add(overlap);
                overlaps.add(overlap);
                if (to < range.end) {
                    newRanges.add(new Range(to + 1, range.end, range.counter));
                }
            } else {
                newRanges.add(range);
            }
        }

        overlaps.sort(Comparator.comparingLong(r -> r.start));
        long next = toAdd.start;
        for (Range overlap : overlaps) {
            if (next < overlap.start) {
                newRanges.add(new Range(next, overlap.start - 1, toAdd.counter));
            }
            next = overlap.end + 1;
        }
        if (next <= toAdd.end) {
            newRanges.add(new Range(next, toAdd.end, toAdd.counter));
        }
        return newRanges;
    }

    static final class Range {
        long start;
        long end;
        long counter;

        Range(long start, long end, long counter) {
            this.start = start;
            this.end = end;
            this.counter = counter;
        }
    }

    abstract static class Operator {

        long x;
        ConditionData condition;

        public Operator(long x, ConditionData condition) {
            this.x = x;
            this.condition = condition;
        }

        abstract long apply(long operand);

        abstract Range apply(Range range);


        Range appliedPart(Range range) {
            long start = range.start;
            long end = range.end;
            if (condition != null && condition.operator == Condition.GREATER) {
                start = Math.max(start, condition.operand + 1);
            } else if (condition != null && condition.operator == Condition.LESS) {
                end = Math.min(end, condition.operand - 1);
            }
            return start <= end ? new Range(start, end, range.counter) : null;
        }

        List<Range> skippedParts(Range range) {
            List<Range> parts = new ArrayList<>();
            if (condition == null) {
                return parts;
            }
            long start = range.start;
            long end = range.end;
            if (condition.operator == Condition.GREATER) {
                end = Math.min(end, condition.operand);
            } else {
                start = Math.max(start, condition.operand);
            }
            if (start <= end) {
                parts.add(new Range(start, end, range.counter));
            }
            return parts;
        }

    }

    static class OperatorPlus extends Operator {

        public OperatorPlus(long x, ConditionData condition) {
            super(x, condition);
        }

        @Override
        public long apply(long operand) {
            return operand + x;
        }

        @Override
        Range apply(Range range) {
            return new Range(apply(range.start), apply(range.end), range.counter);   // shift
        }

    }

    static class OperatorMinus extends Operator {

        public OperatorMinus(long x, ConditionData cond) {
            super(x, cond);
        }


        @Override
        public long apply(long operand) {
            return x - operand;
        }

        @Override
        Range apply(Range range) {
            return new Range(apply(range.end), apply(range.start), range.counter);   // flip: ends swap
        }

    }

    static class ConditionData {
        long operand;
        Condition operator;

        public ConditionData(long operand, Condition op) {
            this.operand = operand;
            this.operator = op;
        }

    }

    enum Condition {
        GREATER, LESS;

    }

}
