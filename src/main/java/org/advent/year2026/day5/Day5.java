package org.advent.year2026.day5;

import org.advent.common.Utils;
import org.advent.runner.AdventDay;
import org.advent.runner.DayRunner;
import org.advent.runner.ExpectedAnswers;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Day5 extends AdventDay {
	
	static void main() {
		new DayRunner(new Day5()).runAll();
	}
	
	@Override
	public List<ExpectedAnswers> expected() {
		return List.of(
				new ExpectedAnswers("example.txt", 4268, 35332647),
				new ExpectedAnswers("input.txt", 17925, 41404222)
		);
	}
	
	char[][] buttons;
	
	@Override
	public void prepare(String file) {
		Scanner input = Utils.scanFileNearClass(getClass(), file);
		buttons = Arrays.stream(input.nextLine().split(" "))
				.map(b -> b.substring(1, b.length() - 1).toCharArray())
				.toArray(char[][]::new);
	}
	
	@Override
	public Object part1() {
		Set<Integer> reachable = new HashSet<>();
		reachableNumbers(0, 3, reachable);
		return reachable.stream().mapToInt(n -> n).sum();
	}
	
	@Override
	public Object part2() {
		Set<Integer> reachable = new HashSet<>();
		reachableNumbersUnlimited(0, reachable);
		return reachable.stream().mapToInt(n -> n).sum();
	}
	
	void reachableNumbers(int number, int pressesLeft, Set<Integer> reachable) {
		reachable.add(number);
		if (pressesLeft <= 0)
			return;
		for (char[] button : buttons)
			reachableNumbers(press(number, button), pressesLeft - 1, reachable);
	}
	
	void reachableNumbersUnlimited(int number, Set<Integer> reachable) {
		if (number > 9999 || !reachable.add(number))
			return;
		for (char[] button : buttons)
			reachableNumbersUnlimited(press(number, button), reachable);
	}
	
	int press(int value, char[] button) {
		if (button.length == 1)
			return value * 10 + button[0] - '0';
		return switch (button[0]) {
			case 'b' -> value / 10;
			case 'o' -> oct(value);
			case '*' -> value * (button[1] - '0');
			case '/' -> value / (button[1] - '0');
			default -> replace(value, button[0] - '0', button[3] - '0');
		};
	}
	
	int oct(int value) {
		int result = 0;
		int pos = 1;
		while (value > 0) {
			result += ((value % 8) * pos);
			value >>= 3;
			pos *= 10;
		}
		return result;
	}
	
	int replace(int value, int from, int to) {
		if (value == 0)
			return from == 0 ? to : 0;
		
		int result = 0;
		int pos = 1;
		while (value > 0) {
			int n = value % 10;
			n = n == from ? to : n;
			result += n * pos;
			
			value /= 10;
			pos *= 10;
		}
		return result;
	}
}