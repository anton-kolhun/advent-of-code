package com.aoc.y2026;

import com.aoc.y2023.helper.FilesUtils;

import java.util.HashMap;
import java.util.Map;

public class Day2 {

    public static void main(String[] args) {
        task2();
    }

    public static void task1() {
        Map<Character, Integer> distances = new HashMap<>();
        distances.put('o', 1);
        distances.put('y', 2);
        distances.put('g', 3);
        distances.put('b', 4);
        distances.put('v', 5);
        distances.put('r', 0);

        Map<Integer, Character> numbToChar = new HashMap<>();
        numbToChar.put(1, 'o');
        numbToChar.put(2, 'y');
        numbToChar.put(3, 'g');
        numbToChar.put(4, 'b');
        numbToChar.put(5, 'v');
        numbToChar.put(0, 'r');


        String line = FilesUtils.readFile("aoc_2026/day2.txt").getFirst();
        int position = 0;
        char cursor = 'r';
        for (char c : line.toCharArray()) {
            int d1 = distances.get(cursor);
            int d2 = distances.get(c);
            int dist = d2 - d1;
            if (dist <= 0) {
                dist = 6 + dist;
            }
            position += dist;
            cursor = numbToChar.get(position % 6);
        }
        System.out.println(position);
    }

    public static void task2() {

        Map<Integer, Character> numbToChar = new HashMap<>();
        numbToChar.put(1, 'o');
        numbToChar.put(2, 'y');
        numbToChar.put(3, 'g');
        numbToChar.put(4, 'b');
        numbToChar.put(5, 'v');
        numbToChar.put(0, 'r');

        Link r = new Link('r');
        Link v = new Link('v');
        Link b = new Link('b');
        Link g = new Link('g');
        Link y = new Link('y');
        Link o = new Link('o');
        r.previous = v;
        v.previous = b;
        b.previous = g;
        g.previous = y;
        y.previous = o;
        o.previous = r;
        Map<Character, Link> charToLink = new HashMap<>();
        charToLink.put('o', o);
        charToLink.put('y', y);
        charToLink.put('g', g);
        charToLink.put('b', b);
        charToLink.put('v', v);
        charToLink.put('r', r);


        String line = FilesUtils.readFile("aoc_2026/day2.txt").getFirst();
        Map<Character, Integer> remChars = new HashMap<>();
        for (char c : line.toCharArray()) {
            remChars.merge(c, 1, Integer::sum);
        }
        int position = 0;
        char cursor = 'r';
        while (!remChars.isEmpty()) {
            char cur = cursor;
            int dist = 6;
            while (!remChars.containsKey(cur)) {
                cur = charToLink.get(cur).previous.character;
                dist--;
            }
            position += dist;
            int remaining = remChars.get(cur);
            if (remaining == 1) {
                remChars.remove(cur);
            } else {
                remChars.put(cur, remaining - 1);
            }
            cursor = numbToChar.get(position % 6);
        }
        System.out.println(position);
    }

    static class Link {
        Character character;
        Link previous;

        public Link(Character c, Link previous) {
            this.character = c;
            this.previous = previous;
        }

        public Link(Character c) {
            this.character = c;
        }
    }


}
