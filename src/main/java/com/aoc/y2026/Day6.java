package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;
import com.aoc.y2023.helper.GraphUtils.Edge;
import com.aoc.y2023.helper.ParseUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Day6 {

    public static void main(String[] args) {
        task1();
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

}
