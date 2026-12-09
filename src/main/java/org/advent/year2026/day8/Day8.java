package org.advent.year2026.day8;

import org.advent.common.Utils;
import org.advent.runner.AdventDay;
import org.advent.runner.DayRunner;
import org.advent.runner.ExpectedAnswers;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Day8 extends AdventDay {
	
	static void main() {
		new DayRunner(new Day8()).runAll();
	}
	
	@Override
	public List<ExpectedAnswers> expected() {
		return List.of(
				new ExpectedAnswers("example.txt", "dceacbed", "edebcaac"),
				new ExpectedAnswers("input.txt", "jbcdhvdfvbcdfnjb", "fdhvnjbbvfnjbcdh")
		);
	}
	
	String seed;
	int passwordStart;
	int passwordLength;
	
	@Override
	public void prepare(String file) {
		Scanner input = Utils.scanFileNearClass(getClass(), file);
		seed = input.nextLine().split(": ")[1];
		passwordStart = Integer.parseInt(input.nextLine().split(": ")[1]);
		passwordLength = Integer.parseInt(input.nextLine().split(": ")[1]);
	}
	
	@Override
	public Object part1() {
		char[] chars = Arrays.copyOf(seed.toCharArray(), passwordStart + passwordLength);
		int step = 0;
		int dest = seed.length();
		while (dest < chars.length) {
			for (int i = step * 2; i >= step && dest < chars.length; i--)
				chars[dest++] = chars[i];
			step++;
		}
		return new String(chars, passwordStart - 1, passwordLength);
	}
	
	@Override
	public Object part2() {
		long expandedPasswordStart = passwordStart + 100_000_000_000_000L;
		
		StringBuilder password = new StringBuilder(passwordLength);
		for (int i = 0; i < passwordLength; i++)
			password.append(lookup(seed, expandedPasswordStart - 1 + i));
		return password.toString();
	}
	
	char lookup(String seed, long target) {
		while (target >= seed.length())
			target = findSrc(target, seed.length());
		return seed.charAt((int) target);
	}
	
	long findSrc(long targetDest, int seedLength) {
		// Знаходить звідки скопійовано символ
		// src = step                             - позиція звідки копіюють дорівнює кроку
		// dst = seed.length + triangle(step)     - позиція куди копіюють завжди зсунута на triangle(step)
		//     = seed.length + step * (step + 1) / 2
		//
		//         step^2 + step - (dst - seed.length) * 2 = 0
		//         step^2 + 2 * step * 1/2 + 1/4 - 1/4 - (dst - seed.length) * 2 = 0
		//         (step + 1/2)^2 = 1/4 + (dst - seed.length) * 2
		//         step = +-sqrt(1/4 + (dst - seed.length) * 2) - 1/2
		
		// крок, на якому скопіювали символ. він же початок секції звідки скопіювали
		long step = (long) (Math.sqrt(0.25 + 2 * (targetDest - seedLength)) - 0.5);
		// початок секції куди скопіювали
		long dest = seedLength + step * (step + 1) / 2;
		// позиція в секції куди скопіювали
		long targetSectionPos = targetDest - dest;
		// позиція в секції звідки скопіювали (задом наперед)
		long srcSectionPos = step - targetSectionPos;
		// абсолютна позиція звідки скопіювали
		return step + srcSectionPos;
	}
}