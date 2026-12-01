package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class Day1 {

    public static void main(String[] args) {
        task1();
        task2();
    }

    public static void task1() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day1.txt");
        List<Integer> values = lines.stream().map(Integer::parseInt).toList();
        Map<Integer, Integer> valueToOccur = new HashMap<>();

        for (Integer value : values) {
            valueToOccur.merge(value, 1, Integer::sum);
        }
        List<ValuedToOccurDecr> valuedToOccurs = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : valueToOccur.entrySet()) {
            valuedToOccurs.add(new ValuedToOccurDecr(entry.getKey(), entry.getValue()));
        }
        PriorityQueue<ValuedToOccurDecr> heap = new PriorityQueue<>(valuedToOccurs);
        List<Integer> top3 = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            top3.add(heap.poll().value);
        }
        System.out.println(top3.get(0) * top3.get(1) * top3.get(2));
    }

    public static void task2() {
        List<String> lines = FilesUtils.readFile("aoc_2026/day1.txt");
        List<Integer> values = lines.stream().map(Integer::parseInt).toList();
        Map<Integer, Integer> valueToOccur = new HashMap<>();

        for (Integer value : values) {
            valueToOccur.merge(value, 1, Integer::sum);
        }
        List<ValuedToOccurIncr> valuedToOccurs = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : valueToOccur.entrySet()) {
            valuedToOccurs.add(new ValuedToOccurIncr(entry.getKey(), entry.getValue()));
        }
        PriorityQueue<ValuedToOccurIncr> heap = new PriorityQueue<>(valuedToOccurs);
        List<Integer> top3 = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            top3.add(heap.poll().value);
        }
        System.out.println(top3.get(0) * top3.get(1) * top3.get(2));
    }

    record ValuedToOccurIncr(int value, int occur) implements Comparable<ValuedToOccurIncr> {
        @Override
        public int compareTo(ValuedToOccurIncr o) {
            return this.occur - o.occur;
        }
    }

    record ValuedToOccurDecr(int value, int occur) implements Comparable<ValuedToOccurDecr> {
        @Override
        public int compareTo(ValuedToOccurDecr o) {
            return o.occur - this.occur;
        }
    }


}
