package org.advent.year2026.day2;

import org.advent.common.Utils;
import org.advent.runner.AdventDay;
import org.advent.runner.DayRunner;
import org.advent.runner.ExpectedAnswers;

import java.util.List;
import java.util.Scanner;

public class Day2 extends AdventDay {
	
	static void main() {
		new DayRunner(new Day2()).runAll();
	}
	
	@Override
	public List<ExpectedAnswers> expected() {
		return List.of(
				new ExpectedAnswers("example.txt", 16, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example2.txt", 11, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example3.txt", 30, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example4.txt", 35, ExpectedAnswers.IGNORE),
				new ExpectedAnswers("example5.txt", ExpectedAnswers.IGNORE, 32),
				new ExpectedAnswers("example6.txt", ExpectedAnswers.IGNORE, 33),
				new ExpectedAnswers("example7.txt", ExpectedAnswers.IGNORE, 55),
				new ExpectedAnswers("example8.txt", ExpectedAnswers.IGNORE, 103),
				new ExpectedAnswers("input.txt", 3697, 6109)
		);
	}
	
	char[] waypoints;
	char[] program;
	
	@Override
	public void prepare(String file) {
		Scanner input = Utils.scanFileNearClass(getClass(), file);
		waypoints = "roygbv".toCharArray();
		program = input.nextLine().toCharArray();
	}
	
	@Override
	public Object part1() {
		int steps = 0;
		for (char nextWaypoint : program) {
			do {
				steps++;
			} while (nextWaypoint != waypoints[steps % waypoints.length]);
		}
		return steps;
	}
	
	@Override
	public Object part2() {
		int[] instructionCounts = new int['z' + 1];
		for (char instruction : program)
			instructionCounts[instruction]++;
		
		int steps = 0;
		main: while (true) {
			steps += waypoints.length * instructionCounts[waypoints[0]];
			instructionCounts[waypoints[0]] = 0;
			
			int rotateIndex = waypoints.length;
			while (rotateIndex > 0) {
				rotateIndex--;
				if (instructionCounts[waypoints[rotateIndex]] > 0) {
					steps += rotateIndex;
					instructionCounts[waypoints[rotateIndex]]--;
					waypoints = rotate(waypoints, rotateIndex);
					continue main;
				}
			}
			return steps;
		}
	}
	
	char[] rotate(char[] waypoints, int index) {
		char[] result = new char[waypoints.length];
		System.arraycopy(waypoints, index, result, 0, waypoints.length - index);
		System.arraycopy(waypoints, 0, result, waypoints.length - index, index);
		return result;
	}
}