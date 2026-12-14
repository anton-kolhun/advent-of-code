package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Day10Part2 {

    static List<Coord> moves = List.of(new Coord(0, 1), new Coord(0, -1), new Coord(1, 0), new Coord(-1, 0));

    public static void main(String[] args) {
        task2();
    }

//            2nd item looks as:
//            #########################################################################
//            #@..#.#@....#@..#.#@....#@#...#@#.#.#@#...#@....#@#...#@....#@..#.#@#...#
//            #.#.#.#.#####.#.#.#.###.#.###.#.#.#.#.###.###.###.#.###.#####.###.#.#.#.#
//            #.#.#.#.....#.#...#...#.#...#.#.#...#.#...#...#.#.#.#.#.#...#.#...#.#.#.#
//            #.###.#.###.#.#####.#.#.#.###.#.###.#.#.#.#.###.#.#.#.#.#.#.#.#.#.#.#.###
//            #....S#...#S#....S#.#.#S#....S#....S#...#S#....S#....S#...#S#...#S#....S#
//            #########################################################################
//
//           it has 6 blocks with "full_down_then_right" min_path
//           By manually checking the min_path for concatenation of 7 blocks: 6 "remaining" + every "full_down_then_right"
//           we keep the one with the highest value (26)
//
//           As a result, this item is reduced to:
//
//            ###########################################
//            #@....#@....#@#...#@....#@....#@..#.#@..#.#
//            #.#####.###.#.###.###.###.#####.###.#.#.#.#
//            #.....#...#.#.#...#...#.#.#...#.#...#.#.#.#
//            #.###.#.#.#.#.#.#.#.###.#.#.#.#.#.#.#.###.#
//            #...#S#.#.#S#...#S#....S#...#S#...#S#....S#
//            ###########################################


    public static void task2() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day10_part2.txt");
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
        System.out.println("Task2: " + total);
    }

    private static long calculateMinPath(Map<Coord, Character> map) {
        List<Coord> robots = new ArrayList<>();
        for (Map.Entry<Coord, Character> entry : map.entrySet()) {
            if (entry.getValue() == '@') {
                robots.add(entry.getKey());
            }
        }

        LinkedHashSet<List<Coord>> path = new LinkedHashSet<>();
        path.add(robots);
        return findMinPath(map, robots);
    }

    private static int findMinPath(Map<Coord, Character> map, List<Coord> robots) {
        List<List<Coord>> cursors = new ArrayList<>();
        cursors.add(robots);

        Set<List<Coord>> visited = new HashSet<>();
        visited.add(robots);
        int steps = 0;
        while (!cursors.isEmpty()) {
            List<List<Coord>> nextCursors = new ArrayList<>();
            for (List<Coord> cursor : cursors) {
                boolean allAtFinish = true;
                for (Coord coord : cursor) {
                    if (map.get(coord) != 'S') {
                        allAtFinish = false;
                        break;
                    }
                }
                if (allAtFinish) {
                    return steps;
                }
                Set<List<Coord>> nextSteps = getNextSteps(cursor, map);
                for (List<Coord> coords : nextSteps) {
                    if (!visited.contains(coords)) {
                        visited.add(coords);
                        nextCursors.add(coords);
                    }
                }
            }
            cursors = nextCursors;
            steps++;
        }
        return -1;
    }

    private static Set<List<Coord>> getNextSteps(List<Coord> robots, Map<Coord, Character> map) {

        Set<List<Coord>> total = new HashSet<>();
        for (Coord move : moves) {
            List<Coord> nextRobots = new ArrayList<>();
            for (Coord robot : robots) {
                var nextRobot = new Coord(robot.row + move.row, robot.col + move.col);
                if (map.getOrDefault(nextRobot, '#') == '#') {
                    nextRobot = robot;
                }
                nextRobots.add(nextRobot);
            }
            total.add(nextRobots);
        }
        return total;
    }

    record Coord(int row, int col) {

    }
}
