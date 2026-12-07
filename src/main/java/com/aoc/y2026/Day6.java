package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;
import com.aoc.y2023.helper.GraphUtils.Edge;
import com.aoc.y2023.helper.ParseUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Day6 {

    public static void main(String[] args) {
        task1();
        task2();
    }

    public static void task1() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day6.txt");
        List<Edge> edges = new ArrayList<>();
        for (String line : lines) {
            List<String> parts = ParseUtils.splitByDelimiter(line, "-");
            List<String> toNodes = ParseUtils.splitByDelimiter(parts.get(1), ",");
            String fromNode = parts.get(0);
            for (String toNode : toNodes) {
                edges.add(new Edge(fromNode, toNode));
                edges.add(new Edge(toNode, fromNode));
            }
        }
        Map<String, List<Edge>> fromNodes = edges.stream()
                .collect(Collectors.groupingBy(edge -> edge.from));

        List<String> cursor = fromNodes.entrySet().stream()
                .filter(entry -> entry.getValue().size() == 2)
                .map(Map.Entry::getKey)
                .toList();
        String lastNode = "";
        Set<String> visited = new HashSet<>(cursor);
        while (!cursor.isEmpty()) {
            List<String> nextCursor = new ArrayList<>();
            for (String s : cursor) {
                lastNode = s;
                for (Edge edge : fromNodes.get(s)) {
                    if (visited.add(edge.to)) {
                        nextCursor.add(edge.to);
                    }
                }
            }
            cursor = nextCursor;
        }
        System.out.println("Task1: " + lastNode);
    }


    public static void task2() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day6.txt");
        List<Edge> edges = new ArrayList<>();
        for (String line : lines) {
            List<String> parts = ParseUtils.splitByDelimiter(line, "-");
            List<String> toNodes = ParseUtils.splitByDelimiter(parts.get(1), ",");
            String fromNode = parts.get(0);
            for (String toNode : toNodes) {
                edges.add(new Edge(fromNode, toNode));
                edges.add(new Edge(toNode, fromNode));
            }
        }
        Map<String, List<Edge>> fromNodes = edges.stream()
                .collect(Collectors.groupingBy(edge -> edge.from));

        List<String> corners = fromNodes.entrySet().stream()
                .filter(entry -> entry.getValue().size() == 2)
                .map(Map.Entry::getKey)
                .toList();

        var c1 = corners.getFirst();
        var c2 = corners.get(1);
        var c3 = corners.get(2);
        var c4 = corners.getLast();

        var path12 = findMinDist(c1, c2, fromNodes);
        var path13 = findMinDist(c1, c3, fromNodes);
        var path14 = findMinDist(c1, c4, fromNodes);

        List<String> path1 = path12;
        List<String> path2 = path14;
        if (path12.size() == path13.size()) {
            path1 = path12;
            path2 = path13;
        } else if (path12.size() > path13.size()) {
            path1 = path13;
            path2 = path14;
        }
        Map<String, Coord> pointToCoord = new HashMap<>();
        Map<Coord, String> coordToPoint = new HashMap<>();
        var initCoord = new Coord(0, 0);
        pointToCoord.put(c1, initCoord);
        coordToPoint.put(initCoord, c1);
        Coord move1 = new Coord(0, 1);
        var cursor1 = initCoord;
        for (int i = 1; i < path1.size(); i++) {
            String s1 = path1.get(i);
            cursor1 = new Coord(cursor1.row + move1.row, cursor1.col + move1.col);
            pointToCoord.put(s1, cursor1);
            coordToPoint.put(cursor1, s1);
        }
        Coord move2 = new Coord(1, 0);
        var cursor2 = initCoord;
        for (int i = 1; i < path2.size(); i++) {
            String s2 = path2.get(i);
            cursor2 = new Coord(cursor2.row + move2.row, cursor2.col + move2.col);
            pointToCoord.put(s2, cursor2);
            coordToPoint.put(cursor2, s2);
        }
        populatePoints(pointToCoord, List.of(path1.get(1)), fromNodes, coordToPoint);

        var cc1 = pointToCoord.get("1");
        var cc2 = pointToCoord.get("2");
        var cc3 = pointToCoord.get("3");

        System.out.println("Point1: " + cc1);
        System.out.println("Point2: " + cc2);
        System.out.println("Point3: " + cc3);
        System.out.println("----------- updated by `transferCoordinate()` to match the task condition -----------");
        System.out.println("Point1: " + transferCoordinate(cc1));
        System.out.println("Point2: " + transferCoordinate(cc2));
        System.out.println("Point3: " + transferCoordinate(cc3));

        var c2026 = pointToCoord.get("2026");
        System.out.println("-----------Answer-----------");
        System.out.println("Task2: " + transferCoordinate(c2026));
    }

    private static Coord transferCoordinate(Coord c) {
        return new Coord(-c.col + 60, c.row + 26);
    }

    private static void populatePoints(Map<String, Coord> pointToCoord, List<String> cursors,
                                       Map<String, List<Edge>> fromNodes, Map<Coord, String> coordToPoint) {

        Set<String> visited = new HashSet<>();
        while (!cursors.isEmpty()) {
            List<String> nextCursors = new ArrayList<>();
            for (String cursor : cursors) {
                List<String> points = new ArrayList<>(pointToCoord.keySet());
                for (String populated : points) {
                    if (populated.equals(cursor) || visited.contains(populated)) {
                        continue;
                    }
                    for (Edge edge1 : fromNodes.getOrDefault(cursor, new ArrayList<>())) {
                        for (Edge edge2 : fromNodes.getOrDefault(populated, new ArrayList<>())) {
                            if (edge1.to.equals(edge2.to) && !pointToCoord.containsKey(edge1.to)) {
                                visited.add(populated);
                                nextCursors.add(edge1.to);
                                var c1 = pointToCoord.get(cursor);
                                var c2 = pointToCoord.get(populated);
                                var option = new Coord(c1.row, c2.col);
                                if (!coordToPoint.containsKey(option)) {
                                    coordToPoint.put(option, edge1.to);
                                    pointToCoord.put(edge1.to, option);
                                } else {
                                    option = new Coord(c2.row, c1.col);
                                    coordToPoint.put(option, edge1.to);
                                    pointToCoord.put(edge1.to, option);
                                }
                            }
                        }
                    }

                }

            }
            cursors = nextCursors;
        }
    }

    private static List<String> findMinDist(String current, String coord, Map<String, List<Edge>> fromNodes) {
        List<List<String>> cursor = new ArrayList<>();
        cursor.add(List.of(current));
        Set<String> visited = new HashSet<>();
        visited.add(current);
        while (!cursor.isEmpty()) {
            List<List<String>> nextCursor = new ArrayList<>();
            for (List<String> path : cursor) {
                var s = path.getLast();
                if (s.equals(coord)) {
                    return path;
                }
                var fromEdges = fromNodes.getOrDefault(s, new ArrayList<>());
                for (Edge fromEdge : fromEdges) {
                    if (!visited.contains(fromEdge.to)) {
                        visited.add(fromEdge.to);
                        var next = new ArrayList<>(path);
                        next.add(fromEdge.to);
                        nextCursor.add(next);
                    }
                }
            }
            cursor = nextCursor;
        }
        return Collections.emptyList();
    }

    record Coord(int row, int col) {
    }


}
