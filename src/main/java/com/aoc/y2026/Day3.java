package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Day3 {


    public static void main(String[] args) {
        task1();
        task2();
    }

    public static void task1() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day3.txt");
        Map<Coord, Integer> coordToValues = new HashMap<>();
        List<Coord> trees = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            char[] charArray = line.toCharArray();
            for (int j = 0; j < charArray.length; j++) {
                char c = charArray[j];
                if (c == '#') {
                    coordToValues.put(new Coord(i, j), 1);
                    trees.add(new Coord(i, j));
                }
            }
        }
        Set<Set<Coord>> squares = new HashSet<>();
        for (int i = 0; i < trees.size() - 1; i++) {
            Coord tree1 = trees.get(i);
            for (int j = i + 1; j < trees.size(); j++) {
                Coord tree2 = trees.get(j);
                if (tree1.row == tree2.row) {
                    int dist = Math.abs(tree1.col - tree2.col);
                    var c3 = new Coord(tree1.row + dist, tree1.col);
                    var c4 = new Coord(tree2.row + dist, tree2.col);
                    if (coordToValues.containsKey(c3) && coordToValues.containsKey(c4)) {
                        squares.add(Set.of(tree1, tree2, c3, c4));
                    }
                }
            }
        }
        System.out.println("Task1: " + squares.size());
    }

    public static void task2() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day3.txt");
        Map<Coord, Integer> coordToValues = new HashMap<>();
        List<Coord> trees = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            char[] charArray = line.toCharArray();
            for (int j = 0; j < charArray.length; j++) {
                char c = charArray[j];
                if (c == '#') {
                    coordToValues.put(new Coord(i, j), 1);
                    trees.add(new Coord(i, j));
                }
            }
        }
        Set<Set<Coord>> squares = new HashSet<>();
        for (int i = 0; i < trees.size() - 1; i++) {
            Coord c1 = trees.get(i);
            for (int j = i + 1; j < trees.size(); j++) {
                Coord c2 = trees.get(j);
                int rowDiff = c2.row - c1.row;
                int colDiff = c2.col - c1.col;
                Coord c3 = new Coord(c2.row + colDiff, c2.col - rowDiff);
                Coord c4 = new Coord(c3.row - rowDiff, c3.col - colDiff);
                if (coordToValues.containsKey(c3) && coordToValues.containsKey(c4)) {
                    squares.add(Set.of(c1, c2, c3, c4));
                }
            }
        }
        System.out.println("Task2: " + squares.size());
    }

    record Coord(int row, int col) {
    }


}
