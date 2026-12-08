package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;
import com.aoc.y2023.helper.ParseUtils;

import java.math.BigInteger;
import java.util.List;

public class Day8 {

    public static void main(String[] args) {
        task1();
        task2();
    }

    public static void task1() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day8.txt");
        var seed = ParseUtils.splitByDelimiter(lines.get(0), " ").getLast();
        var start = Integer.parseInt(ParseUtils.splitByDelimiter(lines.get(1), " ").getLast());
        var length = Integer.parseInt(ParseUtils.splitByDelimiter(lines.get(2), " ").getLast());

        String password = seed;
        int startIndex = 0;
        while (password.length() < start + length) {
            int endIndex = startIndex + startIndex + 1;
            String toAdd = new StringBuilder(password.substring(startIndex, endIndex)).reverse().toString();
            startIndex++;
            password = password + toAdd;
        }
        System.out.println("Task1: " + password.substring(start - 1, start + length - 1));
    }

    public static void task2() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day8.txt");
        var seed = ParseUtils.splitByDelimiter(lines.get(0), " ").getLast();
        var start = Integer.parseInt(ParseUtils.splitByDelimiter(lines.get(1), " ").getLast());
        var length = Integer.parseInt(ParseUtils.splitByDelimiter(lines.get(2), " ").getLast());
        System.out.print("Task2: ");
        BigInteger initialIndex = new BigInteger("100000000000000").add(BigInteger.valueOf(start));
        for (int i = 0; i < length; i++) {
            BigInteger elIndex = initialIndex.add(BigInteger.valueOf(i));
            while (elIndex.compareTo(BigInteger.valueOf(seed.length())) > 0) {
                elIndex = findPrevIndex(elIndex, seed.length());
            }
            System.out.print(seed.charAt(elIndex.intValue() - 1));
        }
    }

    private static BigInteger findPrevIndex(BigInteger elIndex, int length) {
        int step = 0;
        BigInteger totalLength = BigInteger.valueOf(length);
        while (totalLength.compareTo(elIndex) < 0) {
            step++;
            totalLength = totalLength.add(BigInteger.valueOf(step));
        }
        var position = totalLength.subtract(elIndex);
        return position.add(BigInteger.valueOf(step));
    }

}
