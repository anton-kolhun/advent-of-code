package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;
import com.aoc.y2023.helper.ParseUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day7 {

    public static void main(String[] args) {
        task1();
    }


    public static void task1() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day7.txt");
        List<PointInfo> points = new ArrayList<>();
        Map<String, PointInfo> nameToPoint = new HashMap<>();
        for (String line : lines) {
            List<String> parts = ParseUtils.splitByDelimiter(line, "is");
            String from = parts.getFirst().trim();
            PointInfo p = getComputeIfAbsent(nameToPoint, from);
            if (parts.getLast().contains("at")) {
                String strCoord = ParseUtils.splitByDelimiter(parts.getLast(), " ").getLast().trim();
                var xAndY = ParseUtils.splitByDelimiter(strCoord, ",");
                p.coord = new Coord(Integer.parseInt(xAndY.getFirst()), Integer.parseInt(xAndY.getLast()));
                points.add(p);
            } else if (parts.getLast().contains("between")) {
                var data = ParseUtils.splitByDelimiter(parts.getLast(), " ");
                var fromC = data.get(data.size() - 3);
                var toC = data.getLast();
                var p1 = getComputeIfAbsent(nameToPoint, fromC);
                var p2 = getComputeIfAbsent(nameToPoint, toC);
                p.dep = new DepBetween(p1, p2);
                points.add(p);
            } else {
                var data = ParseUtils.splitByDelimiter(parts.getLast(), " ");
                var fromC = data.getLast();
                var p1 = getComputeIfAbsent(nameToPoint, fromC);
                var shift = ParseUtils.splitByDelimiter(data.get(data.size() - 3), ",");
                p.dep = new DepRalative(p1, new Coord(Integer.parseInt(shift.getFirst()), Integer.parseInt(shift.getLast())));
                points.add(p);
            }
        }
        var coord = nameToPoint.get("SHOVEL").apply();
        System.out.println("Task1: " + coord.row + "," + coord.col);
    }

    private static PointInfo getComputeIfAbsent(Map<String, PointInfo> nameToPoint, String fromC) {
        return nameToPoint.computeIfAbsent(fromC, s -> new PointInfo(fromC));
    }


    static class PointInfo {
        private String name;
        private Coord coord;
        private Dependency dep;

        Coord apply() {
            if (coord != null) {
                return coord;
            }
            if (dep == null) {
                return null;
            }
            return dep.apply();
        }

        public PointInfo(String name) {
            this.name = name;
        }
    }

    record Coord(int row, int col) {
    }


    enum DepType {
        BETWEEN, FROM;
    }

    interface Dependency {
        Coord apply();
    }

    static class DepBetween implements Dependency {
        PointInfo l1;
        PointInfo l2;

        public DepBetween(PointInfo l1, PointInfo l2) {
            this.l1 = l1;
            this.l2 = l2;
        }

        @Override
        public Coord apply() {
            var c1 = l1.apply();
            var c2 = l2.apply();
            if (c1 == null || c2 == null) {
                return null;
            }
            return new Coord((c1.row + c2.row) / 2, (c1.col + c2.col) / 2);
        }
    }

    static class DepRalative implements Dependency {
        PointInfo l1;
        Coord shift;

        public DepRalative(PointInfo l1, Coord shift) {
            this.l1 = l1;
            this.shift = shift;
        }

        @Override
        public Coord apply() {
            var c = l1.apply();
            if (c == null) {
                return null;
            }
            return new Coord(c.row + shift.row, c.col + shift.col);
        }
    }


}
