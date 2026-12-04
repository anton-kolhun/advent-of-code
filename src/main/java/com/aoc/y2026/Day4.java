package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day4 {

    public static void main(String[] args) {
        task1();
        task2();
    }

    public static void task1() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day4.txt");
        int total = 0;
        for (String line : lines) {
            String prefix = minPrefix(line);
            total = total + prefix.length();
        }
        System.out.println("Task1: " + total);
    }

    public static void task2() {
        StringBuilder total = new StringBuilder();
        List<String> lines = FilesUtils.readFile("aoc_2026/day4.txt");
        for (String line : lines) {
            total.append(line);
        }
        String minRepeating = minPrefix(total.toString());
        System.out.println("Task2: " + minRepeating.length());
    }

    private static String minPrefix(String line) {
        for (int length = 1; length <= line.length(); length++) {
            String prefix = line.substring(0, length);
            var isMatching = checkPrefix(line.substring(0, length), line);
            if (isMatching) {
                return prefix;
            }
        }
        return line;
    }

    private static boolean checkPrefix(String prefix, String line) {
        StringBuilder concatLine = new StringBuilder(prefix);
        while (concatLine.length() < line.length()) {
            concatLine.append(prefix);
        }
        String concatPrefix = concatLine.substring(0, line.length());
        Map<Integer, Character> anyCharPrefixMapping = new HashMap<>();
        for (int i = 0; i < concatPrefix.length(); i++) {
            char c1 = concatPrefix.charAt(i);
            char c2 = line.charAt(i);
            if (c1 == c2) {
                continue;
            }
            if (c2 == '?') {
                continue;
            }
            if (c1 == '?') {
                int index = i % prefix.length();
                Character replacedChar = anyCharPrefixMapping.get(index);
                if (replacedChar == null) {
                    replacedChar = c2;
                    anyCharPrefixMapping.put(index, c2);
                }
                if (replacedChar != c2) {
                    return false;
                }
                continue;
            }
            return false;
        }
        return true;
    }
}
