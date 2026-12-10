package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Day10 {

    static List<Coord> moves = List.of(new Coord(0, 1), new Coord(0, -1), new Coord(1, 0), new Coord(-1, 0));

    public static void main(String[] args) {
        task1();
    }

    public static void task1() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day10.txt");
        int lineCounter = 0;
        long total = 1;
        while (lineCounter < lines.size()) {
            Map<Coord, Character> map = new HashMap<>();
            for (int currentRow = 0; ; currentRow++) {
                if (lineCounter == lines.size()) {
                    break;
                }
                String line = lines.get(lineCounter);
                if (line.isEmpty()) {
                    lineCounter++;
                    break;
                }
                for (int col = 0; col < line.length(); col++) {
                    map.put(new Coord(currentRow, col), line.charAt(col));
                }
                lineCounter = lineCounter + 1;
            }
            long res = calculateMinPath(map);
            total *= res;
        }
        System.out.println("Task1: " + total);
    }

    private static long calculateMinPath(Map<Coord, Character> map) {
        List<Coord> robots = new ArrayList<>();
        for (Map.Entry<Coord, Character> entry : map.entrySet()) {
            if (entry.getValue() == '@') {
                robots.add(entry.getKey());
            }
        }

        long total = 0;
        for (Coord robot : robots) {
            int minPath = findMinPath(robot, map);
            total += minPath;
        }
        return total;

    }

    private static int findMinPath(Coord robot, Map<Coord, Character> map) {
        List<Coord> cursors = new ArrayList<>();
        cursors.add(robot);
        Set<Coord> visited = new HashSet<>();
        int steps = 0;
        visited.add(robot);
        while (!cursors.isEmpty()) {
            List<Coord> nextCursors = new ArrayList<>();
            for (Coord cursor : cursors) {
                if (map.get(cursor) == 'S') {
                    return steps;
                }
                for (Coord move : moves) {
                    var nextC = new Coord(cursor.row + move.row, cursor.col + move.col);
                    if (!visited.contains(nextC) && (map.getOrDefault(nextC, '#') == '.' || map.getOrDefault(nextC, '#') == 'S')) {
                        visited.add(nextC);
                        nextCursors.add(nextC);
                    }
                }
            }
            steps++;
            cursors = nextCursors;
        }
        return -1;
    }

    record Coord(int row, int col) {

    }
}

