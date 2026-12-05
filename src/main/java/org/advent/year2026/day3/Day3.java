package org.advent.year2026.day3;

import org.advent.common.Point;
import org.advent.common.Utils;
import org.advent.runner.AdventDay;
import org.advent.runner.DayRunner;
import org.advent.runner.ExpectedAnswers;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.SequencedSet;
import java.util.Set;
import java.util.stream.Collectors;

public class Day3 extends AdventDay {
	
	static void main() {
		new DayRunner(new Day3()).runAll();
	}
	
	@Override
	public List<ExpectedAnswers> expected() {
		return List.of(
				new ExpectedAnswers("example.txt", 1, 1),
				new ExpectedAnswers("example2.txt", 1, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example3.txt", 1, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example4.txt", 1, 5),
				new ExpectedAnswers("example5.txt", 2, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example6.txt", 2, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example7.txt", 2, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example8.txt", 2, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example9.txt", 5, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example10.txt", 30, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example11.txt", ExpectedAnswers.IGNORE, 1),
				new ExpectedAnswers("example12.txt", ExpectedAnswers.IGNORE, 1),
				new ExpectedAnswers("example13.txt", ExpectedAnswers.IGNORE, 1),
				new ExpectedAnswers("example14.txt", ExpectedAnswers.IGNORE, 6),
				new ExpectedAnswers("example15.txt", ExpectedAnswers.IGNORE, 6),
				new ExpectedAnswers("example16.txt", ExpectedAnswers.IGNORE, 196),
				new ExpectedAnswers("input.txt", 336, 1548)
		);
	}
	
	Set<Point> points;
	
	@Override
	public void prepare(String file) {
		Scanner input = Utils.scanFileNearClass(getClass(), file);
		points = new HashSet<>(Point.readField(Utils.readLines(input)).get('#'));
	}
	
	@Override
	public Object part1() {
		Map<Integer, List<Point>> rows = points.stream().collect(Collectors.groupingBy(Point::y));
		
		int squares = 0;
		for (List<Point> row : rows.values()) {
			int y = row.getFirst().y();
			int[] xs = row.stream().mapToInt(Point::x).sorted().toArray();
			
			for (int i = 0; i < xs.length; i++) {
				int x = xs[i];
				for (int j = i + 1; j < xs.length; j++) {
					int width = xs[j] - x;
					if (points.contains(new Point(x, y + width)) && points.contains(new Point(x + width, y + width)))
						squares++;
				}
			}
		}
		return squares;
	}
	
	@Override
	public Object part2() {
		int squares = 0;
		SequencedSet<Point> queue = new LinkedHashSet<>(points);
		while (!queue.isEmpty()) {
			Point current = queue.removeFirst();
			
			for (Point other : queue) {
				Point delta = rotate(other.subtract(current));
				Point next = other.shift(delta);
				if (queue.contains(next) && queue.contains(next.shift(rotate(delta))))
					squares++;
			}
		}
		return squares;
	}
	
	Point rotate(Point p) {
		return new Point(p.y(), -p.x());
	}
}