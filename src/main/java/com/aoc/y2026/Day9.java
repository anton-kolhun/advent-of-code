package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Day9 {

    public static void main(String[] args) {
        task1();
        task2();
    }

    public static void task1() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day9.txt");
        Map<Coord, Shape> map = new HashMap<>();
        for (int row = 0; row < lines.size(); row++) {
            String line = lines.get(row);
            for (int col = 0; col < line.length(); col++) {
                char c = line.charAt(col);
                map.put(new Coord(row, col), ShapeFactory.createShape(c));
            }
        }
        var res = populateFindablePoints(map);
        var score = calculateScore(res);
        System.out.println("Task1: " + score);
    }

    private static Map<Coord, Shape> populateFindablePoints(Map<Coord, Shape> map) {
        Map<Coord, Shape> nextMap = new HashMap<>(map);
        while (true) {
            for (Map.Entry<Coord, Shape> entry : map.entrySet()) {
                var shape = entry.getValue();
                var coord = entry.getKey();
                if (shape instanceof DotShape) {
                    Map<Move, Shape> allowedFromMoves = new HashMap<>();
                    for (Move move : Move.values()) {
                        var neibCoord = new Coord(coord.row + move.coord.row, coord.col + move.coord.col);
                        var neibShape = nextMap.getOrDefault(neibCoord, new HashShape());
                        if (neibShape.toShapeMoves().contains(move)) {
                            allowedFromMoves.put(move, neibShape);
                        }
                    }
                    var matchingShape = findShape(allowedFromMoves);
                    if (matchingShape != null) {
                        nextMap.put(coord, matchingShape);
                    }
                }
            }
            if (map.equals(nextMap)) {
                break;
            }
            map = new HashMap<>(nextMap);
        }
        return map;
    }

    public static void task2() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day9.txt");
        Map<Coord, Shape> map = new HashMap<>();
        for (int row = 0; row < lines.size(); row++) {
            String line = lines.get(row);
            for (int col = 0; col < line.length(); col++) {
                char c = line.charAt(col);
                map.put(new Coord(row, col), ShapeFactory.createShape(c));
            }
        }
        map = populateFindablePoints(map);

        long hashCount = map.entrySet().stream().filter(entry -> (entry.getValue() instanceof HashShape))
                .count();
        var res = populateMap(map, hashCount);
        BigInteger score = calculateScore(res);
        System.out.println("Task2: " + score);

    }

    private static Map<Coord, Shape> populateMap(Map<Coord, Shape> map, long hashCount) {
        long dotLeft = map.entrySet().stream().filter(entry -> (entry.getValue() instanceof DotShape))
                .count();
        if (dotLeft == 0) {
            boolean isValid = isValid(map, hashCount);
            if (isValid) {
                return map;
            }
            return null;
        }
        boolean hasLoop = hasLoop(map);
        if (hasLoop) {
            return null;
        }

        int maxNonDot = -1;
        Coord maxCoord = null;
        for (Map.Entry<Coord, Shape> entry : map.entrySet()) {
            var shape = entry.getValue();
            if (shape instanceof DotShape) {
                var coord = entry.getKey();
                int counter = 0;
                for (Move move : Move.values()) {
                    var neibCoord = new Coord(coord.row + move.coord.row, coord.col + move.coord.col);
                    var neibShape = map.getOrDefault(neibCoord, new HashShape());
                    if (!(neibShape instanceof DotShape)) {
                        counter++;
                    }
                }
                if (counter > maxNonDot) {
                    maxCoord = coord;
                    maxNonDot = counter;
                }
            }
        }
        Set<Move> movesHas = new HashSet<>();
        Set<Move> movesHasNot = new HashSet<>();
        for (Move move : Move.values()) {
            var neibCoord = new Coord(maxCoord.row + move.coord.row, maxCoord.col + move.coord.col);
            var neibShape = map.getOrDefault(neibCoord, new HashShape());
            if (neibShape instanceof DotShape) {
                continue;
            }
            if (neibShape.toShapeMoves().contains(move)) {
                movesHas.add(move);
            } else {
                movesHasNot.add(move);
            }
        }
        List<Shape> matchingShapes = new ArrayList<>();
        for (Shape usableShape : AllShapes.usableShapes()) {
            if (usableShape.fromShapeMoves().containsAll(movesHas)) {
                boolean isMatch = true;
                for (Move move : movesHasNot) {
                    if (usableShape.fromShapeMoves().contains(move)) {
                        isMatch = false;
                        break;
                    }
                }
                if (isMatch) {
                    matchingShapes.add(usableShape);
                }
            }
        }

        for (Shape matching : matchingShapes) {
            Map<Coord, Shape> nextMap = new HashMap<>(map);
            nextMap.put(maxCoord, matching);
            nextMap = populateFindablePoints(nextMap);
            var res = populateMap(nextMap, hashCount);
            if (res != null) {
                return res;
            }
        }
        return null;
    }

    private static boolean hasLoop(Map<Coord, Shape> map) {
        Set<Coord> visited = new HashSet<>();
        for (Map.Entry<Coord, Shape> entry : map.entrySet()) {
            if (visited.contains(entry.getKey())) {
                continue;
            }
            if (entry.getValue() instanceof DotShape || entry.getValue() instanceof HashShape) {
                continue;
            }
            if (moveHasLoops(visited, entry.getKey(), map)) {
                return true;
            }
        }
        return false;
    }

    private static boolean moveHasLoops(Set<Coord> visited, Coord curs, Map<Coord, Shape> map) {
        List<Coord> cursors = List.of(curs);
        while (!cursors.isEmpty()) {
            List<Coord> nextCursors = new ArrayList<>();
            for (Coord cursor : cursors) {
                visited.add(cursor);
                var shape = map.get(cursor);
                Set<Coord> possibleMoves = new HashSet<>();
                for (Move move : shape.fromShapeMoves()) {
                    var nextC = new Coord(cursor.row + move.coord.row, cursor.col + move.coord.col);
                    possibleMoves.add(nextC);
                }
                if (visited.containsAll(possibleMoves)) {
                    return true;
                }
                for (Coord nextC : possibleMoves) {
                    if (!visited.contains(nextC)) {
                        if (!(map.get(nextC) instanceof DotShape)) {
                            nextCursors.add(nextC);
                        }
                    }
                }
            }
            cursors = nextCursors;
        }
        return false;
    }

    private static boolean isValid(Map<Coord, Shape> map, long hashCount) {
        Coord cursor = new Coord(0, 0);
        Set<Coord> visited = new HashSet<>();
        visited.add(cursor);
        while (true) {
            var shape = map.get(cursor);
            boolean isMatch = false;
            for (Move move : shape.fromShapeMoves()) {
                var nextC = new Coord(cursor.row + move.coord.row, cursor.col + move.coord.col);
                if (visited.add(nextC)) {
                    cursor = nextC;
                    isMatch = true;
                    break;
                }
            }
            if (!isMatch) {
                break;
            }
        }
        if (visited.size() + hashCount != map.size()) {
            return false;
        }
        return true;
    }

    private static BigInteger calculateScore(Map<Coord, Shape> map) {
        BigInteger total = BigInteger.ZERO;
        for (Map.Entry<Coord, Shape> entry : map.entrySet()) {
            int score = entry.getValue().score() * (1 + entry.getKey().row + 1000 * entry.getKey().col);
            total = total.add(BigInteger.valueOf(score));
        }
        return total;
    }

    private static Shape findShape(Map<Move, Shape> allowedFromMoves) {
        if (allowedFromMoves.size() == 2) {
            for (AllShapes shapeOption : AllShapes.values()) {
                if (shapeOption.shape.fromShapeMoves().equals(allowedFromMoves.keySet())) {
                    return shapeOption.shape;
                }
            }
        }
        if (allowedFromMoves.size() > 2) {
            Set<Move> filteredMoves = new HashSet<>();
            for (Map.Entry<Move, Shape> entry : allowedFromMoves.entrySet()) {
                if (!(entry.getValue() instanceof DotShape)) {
                    filteredMoves.add(entry.getKey());
                }
            }
            if (filteredMoves.size() != 2) {
                return null;
            }
            for (AllShapes shapeOption : AllShapes.values()) {
                if (shapeOption.shape.fromShapeMoves().equals(filteredMoves)) {
                    return shapeOption.shape;
                }
            }
        }
        return null;
    }


    record Coord(int row, int col) {
    }

    enum Move {
        UP(new Coord(-1, 0)), DOWN(new Coord(1, 0)), LEFT(new Coord(0, -1)), RIGHT(new Coord(0, 1));

        private Coord coord;

        Move(Coord coord) {
            this.coord = coord;
        }

        Move oppositeMove() {
            if (this == UP) {
                return DOWN;
            }
            if (this == DOWN) {
                return UP;
            }
            if (this == LEFT) {
                return RIGHT;
            }
            if (this == RIGHT) {
                return LEFT;
            }
            return null;
        }
    }


    static class ShapeFactory {

        public static Shape createShape(Character c) {
            if (c == 'F') {
                return new FShape();
            }
            if (c == 'L') {
                return new LShape();
            }
            if (c == 'J') {
                return new JShape();
            }
            if (c == '7') {
                return new SevenShape();
            }
            if (c == '#') {
                return new HashShape();
            }
            if (c == '.') {
                return new DotShape();
            }
            if (c == '-') {
                return new HorizontalLineShape();
            }
            if (c == '|') {
                return new VerticalLineShape();
            }
            return null;
        }

    }


    enum AllShapes {
        F_SHAPE(new FShape()),
        L_SHAPE(new LShape()),
        J_SHAPE(new JShape()),
        SEVEN_SHAPE(new SevenShape()),
        HASH_SHAPE(new HashShape()),
        DOT_SHAPE(new DotShape()),
        HOR_SHAPE(new HorizontalLineShape()),
        VERT_SHAPE(new VerticalLineShape());

        private Shape shape;

        AllShapes(Shape shape) {
            this.shape = shape;
        }

        static List<Shape> usableShapes() {
            return Arrays.stream(values())
                    .filter(shape -> shape != DOT_SHAPE && shape != HASH_SHAPE)
                    .map(allShapes -> allShapes.shape)
                    .toList();
        }
    }

    static abstract class Shape {
        private Character character;

        public Shape(Character character) {
            this.character = character;
        }

        abstract Set<Move> fromShapeMoves();

        abstract Set<Move> toShapeMoves();

        abstract int score();
    }

    static class FShape extends Shape {

        public FShape() {
            super('F');
        }

        int score() {
            return 5;
        }

        public Set<Move> fromShapeMoves() {
            return Set.of(Move.RIGHT, Move.DOWN);
        }

        public Set<Move> toShapeMoves() {
            return Set.of(Move.LEFT, Move.UP);
        }
    }

    static class LShape extends Shape {

        public LShape() {
            super('L');
        }

        int score() {
            return 11;
        }

        public Set<Move> fromShapeMoves() {
            return Set.of(Move.RIGHT, Move.UP);
        }

        public Set<Move> toShapeMoves() {
            return Set.of(Move.LEFT, Move.DOWN);
        }
    }

    static class JShape extends Shape {
        public JShape() {
            super('J');
        }

        int score() {
            return 13;
        }

        public Set<Move> fromShapeMoves() {
            return Set.of(Move.LEFT, Move.UP);
        }

        public Set<Move> toShapeMoves() {
            return Set.of(Move.RIGHT, Move.DOWN);
        }
    }

    static class SevenShape extends Shape {
        public SevenShape() {
            super('7');
        }

        int score() {
            return 7;
        }

        public Set<Move> fromShapeMoves() {
            return Set.of(Move.LEFT, Move.DOWN);
        }

        public Set<Move> toShapeMoves() {
            return Set.of(Move.RIGHT, Move.UP);
        }
    }

    static class HashShape extends Shape {
        public HashShape() {
            super('#');
        }

        int score() {
            return 0;
        }

        public Set<Move> fromShapeMoves() {
            return Collections.emptySet();
        }

        public Set<Move> toShapeMoves() {
            return Collections.emptySet();
        }
    }

    static class DotShape extends Shape {
        public DotShape() {
            super('.');
        }

        int score() {
            return 0;
        }

        public Set<Move> fromShapeMoves() {
            return Arrays.stream(Move.values()).collect(Collectors.toSet());

        }

        public Set<Move> toShapeMoves() {
            return Arrays.stream(Move.values()).collect(Collectors.toSet());
        }
    }

    static class HorizontalLineShape extends Shape {
        public HorizontalLineShape() {
            super('-');
        }

        int score() {
            return 3;
        }

        public Set<Move> fromShapeMoves() {
            return Set.of(Move.LEFT, Move.RIGHT);
        }

        public Set<Move> toShapeMoves() {
            return Set.of(Move.LEFT, Move.RIGHT);
        }
    }

    static class VerticalLineShape extends Shape {
        public VerticalLineShape() {
            super('|');
        }

        int score() {
            return 2;
        }

        public Set<Move> fromShapeMoves() {
            return Set.of(Move.DOWN, Move.UP);
        }

        public Set<Move> toShapeMoves() {
            return Set.of(Move.DOWN, Move.UP);
        }
    }

    private static void printMap(List<String> lines, Map<Coord, Shape> map) {
        for (int row = 0; row < lines.size(); row++) {
            String line = lines.get(row);
            for (int col = 0; col < line.length(); col++) {
                var c = map.get(new Coord(row, col));
                System.out.print(c.character);
            }
            System.out.println();
        }
    }

}
