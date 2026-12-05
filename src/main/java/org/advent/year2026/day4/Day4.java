package org.advent.year2026.day4;

import org.advent.common.Utils;
import org.advent.runner.AdventDay;
import org.advent.runner.DayRunner;
import org.advent.runner.ExpectedAnswers;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Day4 extends AdventDay {
	
	static void main() {
		new DayRunner(new Day4()).runAll();
	}
	
	@Override
	public List<ExpectedAnswers> expected() {
		return List.of(
				new ExpectedAnswers("example.txt", 16, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example2.txt", ExpectedAnswers.IGNORE, 16),
				new ExpectedAnswers("input.txt", 7835, 1832)
		);
	}
	
	List<String> lines;
	
	@Override
	public void prepare(String file) {
		Scanner input = Utils.scanFileNearClass(getClass(), file);
		lines = Utils.readLines(input);
	}
	
	@Override
	public Object part1() {
		return lines.stream().mapToInt(this::minRepeats).sum();
	}
	
	@Override
	public Object part2() {
		return minRepeats(String.join("", lines));
	}
	
	int minRepeats(String line) {
		char[] chars = line.toCharArray();
		for (int size = 1; size <= chars.length; size++)
			if (repeats(chars, size))
				return size;
		throw new RuntimeException("unreachable");
	}
	
	boolean repeats(char[] line, int size) {
		char[] pattern = Arrays.copyOf(line, size);
		for (int i = 0; i < line.length; i++) {
			if (line[i] == '?')
				continue;
			if (pattern[i % size] == '?')
				pattern[i % size] = line[i];
			if (line[i] != pattern[i % size])
				return false;
		}
		return true;
	}
}