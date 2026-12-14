package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;
import com.aoc.y2023.helper.GraphUtils.Coordinate;
import com.aoc.y2023.helper.ParseUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.stream.Collectors;

public class Day12 {

    static List<Coordinate> moves = List.of(new Coordinate(0, 1), new Coordinate(0, -1), new Coordinate(1, 0), new Coordinate(-1, 0));

    public static void main(String[] args) {
        task1();
    }

    public static void task1() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day12.txt");
        LinkedHashMap<Character, Room> rooms = new LinkedHashMap<>();
        Room cursor = new Room();
        var nullCursor = '?';
        cursor.id = nullCursor;
        String mode = "recursive";
        int lineCursor = 0;
        for (String line : lines) {
            if (line.contains("Room")) {
                rooms.put(cursor.id, cursor);
                cursor = new Room();
                mode = "recursive";
                cursor.id = ParseUtils.splitByDelimiter(line, " ").getLast().replaceAll("\"", "").charAt(0);
            } else if (line.isEmpty()) {
                if (!cursor.recMode.isEmpty()) {
                    mode = "mundane";
                }
                lineCursor = 0;
            } else {
                var map = cursor.recMode;
                if (mode.equals("mundane")) {
                    map = cursor.munMode;
                }
                char[] charArray = line.toCharArray();
                for (int col = 0; col < charArray.length; col++) {
                    map.put(new Coordinate(lineCursor, col), line.charAt(col));
                }
                lineCursor++;
            }
        }
        rooms.put(cursor.id, cursor);
        rooms.remove(nullCursor);

        int length = (int) Math.sqrt(rooms.get('T').recMode.size());

        Map<Character, List<DoorEdge>> edgeMap = new HashMap<>();
        for (Entry<Character, Room> entry : rooms.entrySet()) {
            List<DoorEdge> edges = generateEdges(entry.getValue().munMode);
            List<DoorEdge> reduced = reduceEdges(edges, length);
            edgeMap.put(entry.getKey(), reduced);
        }
        int levels = 9;
        long levelLength = length;
        for (int level = 0; level < levels; level++) {
            Map<Character, List<DoorEdge>> nextMap = new HashMap<>();
            for (Entry<Character, Room> roomEntry : rooms.entrySet()) {
                Set<DoorEdge> updated = new HashSet<>();
                for (Entry<Coordinate, Character> entry : roomEntry.getValue().recMode.entrySet()) {
                    var c = entry.getValue();
                    var transformed = transform(edgeMap.get(c), entry.getKey(), levelLength, length);
                    updated.addAll(transformed);
                }
                var reduced = reduceEdges(new ArrayList<>(updated), levelLength * length);
                nextMap.put(roomEntry.getKey(), reduced);
            }
            edgeMap = nextMap;
            levelLength *= length;
        }

        Long res = dijkstra(edgeMap.get('T'), new Pos(levelLength / 2, 0), new Pos(levelLength / 2, levelLength - 1));
        System.out.println("Task1: " + res);

    }

    private static List<DoorEdge> transform(List<DoorEdge> prevLevelEdges, Coordinate coord, long size, int grid) {
        List<DoorEdge> edges = new ArrayList<>();
        Set<Pos> visited = new HashSet<>();
        long rowOffset = size * coord.row;
        long colOffset = size * coord.col;
        for (DoorEdge edge : prevLevelEdges) {
            var newFrom = new Pos(edge.from().row() + rowOffset, edge.from().col() + colOffset);
            var newTo = new Pos(edge.to().row() + rowOffset, edge.to().col() + colOffset);
            edges.add(new DoorEdge(newFrom, newTo, edge.weight()));
            if (edge.from().row() == size - 1) {
                if (visited.add(edge.from()) && coord.row != grid - 1) {
                    edges.add(new DoorEdge(newFrom, new Pos(newFrom.row() + 1, newFrom.col()), 1));
                }
            }
            if (edge.from().row() == 0) {
                if (coord.row != 0) {
                    edges.add(new DoorEdge(newFrom, new Pos(newFrom.row() - 1, newFrom.col()), 1));
                }
            }
            if (edge.from().col() == size - 1) {
                if (coord.col != grid - 1) {
                    edges.add(new DoorEdge(newFrom, new Pos(newFrom.row(), newFrom.col() + 1), 1));
                }
            }
            if (edge.from().col() == 0) {
                if (coord.col != 0) {
                    edges.add(new DoorEdge(newFrom, new Pos(newFrom.row(), newFrom.col() - 1), 1));
                }
            }

        }
        return edges;
    }

    private static List<DoorEdge> reduceEdges(List<DoorEdge> edges, long length) {
        long mid = length / 2;
        var fourNodes = List.of(new Pos(mid, 0), new Pos(0, mid),
                new Pos(length - 1, mid), new Pos(mid, length - 1));
        List<DoorEdge> reduced = new ArrayList<>();
        for (int i = 0; i < fourNodes.size() - 1; i++) {
            Pos node1 = fourNodes.get(i);
            for (int j = i + 1; j < fourNodes.size(); j++) {
                Pos node2 = fourNodes.get(j);
                Long minPath = dijkstra(edges, node1, node2);
                if (minPath != null) {
                    reduced.add(new DoorEdge(node1, node2, minPath));
                    reduced.add(new DoorEdge(node2, node1, minPath));
                }
            }

        }
        return reduced;
    }

    private static List<DoorEdge> generateEdges(Map<Coordinate, Character> map) {
        List<Coordinate> nodes = new ArrayList<>();
        for (Entry<Coordinate, Character> entry : map.entrySet()) {
            if (entry.getValue() == '.') {
                nodes.add(entry.getKey());
            }
        }

        List<DoorEdge> edges = new ArrayList<>();
        for (Coordinate node : nodes) {
            for (Coordinate move : moves) {
                var nextC = new Coordinate(node.row + move.row, node.col + move.col);
                if (map.getOrDefault(nextC, '#') == '.') {
                    Pos from = new Pos(node.row, node.col);
                    Pos to = new Pos(nextC.row, nextC.col);
                    edges.add(new DoorEdge(from, to, 1));
                    edges.add(new DoorEdge(to, from, 1));
                }
            }

        }
        return edges;

    }

    private static Long dijkstra(List<DoorEdge> edges, Pos start, Pos end) {
        Map<Pos, List<DoorEdge>> fromEdges = edges.stream().collect(Collectors.groupingBy(DoorEdge::from));
        Map<Pos, Long> dist = new HashMap<>();
        Set<Pos> visited = new HashSet<>();
        dist.put(start, 0L);
        PriorityQueue<PosDistance> queue = new PriorityQueue<>(Comparator.comparingLong(PosDistance::distance));
        queue.add(new PosDistance(start, 0L));
        while (!queue.isEmpty()) {
            PosDistance current = queue.poll();
            if (!visited.add(current.pos())) {
                continue;
            }
            if (current.pos().equals(end)) {
                return current.distance();
            }
            for (DoorEdge edge : fromEdges.getOrDefault(current.pos(), List.of())) {
                if (visited.contains(edge.to())) {
                    continue;
                }
                long next = current.distance() + edge.weight();
                if (next < dist.getOrDefault(edge.to(), Long.MAX_VALUE)) {
                    dist.put(edge.to(), next);
                    queue.add(new PosDistance(edge.to(), next));
                }
            }
        }
        return null;
    }

    record Pos(long row, long col) {
    }

    record DoorEdge(Pos from, Pos to, long weight) {
    }

    record PosDistance(Pos pos, long distance) {
    }


    static class Room {
        Character id;
        Map<Coordinate, Character> recMode = new HashMap<>();
        Map<Coordinate, Character> munMode = new HashMap<>();

        public Room() {
        }

    }

}
