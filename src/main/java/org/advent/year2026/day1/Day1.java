package org.advent.year2026.day1;

import org.advent.common.Utils;
import org.advent.runner.AdventDay;
import org.advent.runner.DayRunner;
import org.advent.runner.ExpectedAnswers;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Day1 extends AdventDay {
	
	static void main() {
		new DayRunner(new Day1()).runAll();
	}
	
	@Override
	public List<ExpectedAnswers> expected() {
		return List.of(
				new ExpectedAnswers("example.txt", 186276, 193050),
				new ExpectedAnswers("input.txt", 261880080, 80366627)
		);
	}
	
	List<Integer> ids;
	
	@Override
	public void prepare(String file) {
		Scanner input = Utils.scanFileNearClass(getClass(), file);
		ids = Utils.readLines(input).stream().map(Integer::parseInt).toList();
	}
	
	@Override
	public Object part1() {
		return solve(Map.Entry.<Integer, Long>comparingByValue().reversed());
	}
	
	@Override
	public Object part2() {
		return solve(Map.Entry.comparingByValue());
	}
	
	public Object solve(Comparator<Map.Entry<Integer, Long>> comparator) {
		return ids.stream()
				.collect(Collectors.groupingBy(id -> id, Collectors.counting())).entrySet().stream()
				.sorted(comparator)
				.limit(3)
				.mapToInt(Map.Entry::getKey)
				.reduce(1, (a, b) -> a * b);
	}
}