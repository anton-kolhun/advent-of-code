package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;
import com.aoc.y2023.helper.ParseUtils;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class Day11 {

    public static void main(String[] args) {
        task1();
    }

    public static void task1() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day11.txt");
        List<Operator> operators = new ArrayList<>();
        for (String line : lines) {
            var data = ParseUtils.splitByDelimiter(line, " = ").getLast();
            Predicate<BigInteger> predicate = null;
            if (data.contains("if")) {
                var afterIfExpr = ParseUtils.splitByDelimiter(data, " if ").getLast();
                var ifDataStr = ParseUtils.splitByDelimiter(afterIfExpr, " ").getLast();
                predicate = acc -> acc.compareTo(new BigInteger(ifDataStr)) > 0;
                if (afterIfExpr.contains("<")) {
                    predicate = acc -> acc.compareTo(new BigInteger(ifDataStr)) < 0;

                }
            }
            if (data.contains(" - ")) {
                var minusData = ParseUtils.splitByDelimiter(data, " - ");
                Operator op = new OperatorMinus(new BigInteger(minusData.getFirst()), predicate);
                operators.add(op);
            } else if (data.contains(" + ")) {
                var plusData = ParseUtils.splitByDelimiter(data, " \\+ ");
                var plusOperandStr = ParseUtils.splitByDelimiter(plusData.getLast(), " ").getFirst();
                Operator op = new OperatprPlus(new BigInteger(plusOperandStr), predicate);
                operators.add(op);
            }
        }

        BigInteger value = BigInteger.valueOf(2026);

        for (Operator operator : operators) {
            value = operator.apply(value);
        }
        System.out.println("Task1: " + value);
    }

    abstract static class Operator {

        BigInteger x;
        Predicate<BigInteger> predicate;


        public Operator(BigInteger x, Predicate<BigInteger> predicate) {
            this.x = x;
            this.predicate = predicate;
        }

        abstract BigInteger apply(BigInteger operand);

    }

    static class OperatprPlus extends Operator {

        public OperatprPlus(BigInteger x, Predicate<BigInteger> predicate) {
            super(x, predicate);
        }

        @Override
        public BigInteger apply(BigInteger operand) {
            if (predicate == null || predicate.test(operand)) {
                return operand.add(x);
            }
            return operand;
        }

    }

    static class OperatorMinus extends Operator {

        public OperatorMinus(BigInteger x, Predicate<BigInteger> predicate) {
            super(x, predicate);
        }


        @Override
        public BigInteger apply(BigInteger operand) {
            if (predicate == null || predicate.test(operand)) {
                return x.subtract(operand);
            }
            return operand;
        }

    }

}
