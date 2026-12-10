package org.advent.year2026.day9;

import lombok.RequiredArgsConstructor;
import org.advent.common.Direction;
import org.advent.common.Point;
import org.advent.common.Utils;
import org.advent.runner.AdventDay;
import org.advent.runner.DayRunner;
import org.advent.runner.ExpectedAnswers;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day9 extends AdventDay {
	
	static void main() {
		new DayRunner(new Day9()).runAll();
	}
	
	@Override
	public List<ExpectedAnswers> expected() {
		return List.of(
				new ExpectedAnswers("example.txt", 290521, 662985),
				new ExpectedAnswers("example2.txt", 50104, 50104),
				new ExpectedAnswers("example3.txt", 1853455, 2663193),
				new ExpectedAnswers("input.txt", 8028864417L, 8755174052L)
		);
	}
	
	static final Direction[] DIRECTIONS = Direction.values();
	Map<Point, Character> field;
	
	@Override
	public void prepare(String file) {
		Scanner input = Utils.scanFileNearClass(getClass(), file);
		field = Point.readFieldMap(Utils.readLines(input));
	}
	
	@Override
	public Object part1() {
		Map<Point, Trace> tracesField = field.entrySet().stream()
				.collect(Collectors.toMap(Map.Entry::getKey, e -> Trace.MAP.get(e.getValue())));
		
		Queue<Point> queue = tracesField.entrySet().stream()
				.filter(e -> e.getValue() == Trace.EMPTY)
				.map(Map.Entry::getKey)
				.collect(Collectors.toCollection(ArrayDeque::new));
		
		while (!queue.isEmpty()) {
			Point current = queue.remove();
			if (Trace.EMPTY != tracesField.get(current))
				continue;
			List<Trace> candidates = candidates(current, tracesField);
			if (candidates.size() == 1) {
				tracesField.put(current, candidates.getFirst());
				Direction.stream().map(current::shift).forEach(queue::add);
			}
		}
		
		return timeToPrint(tracesField);
	}
	
	@Override
	public Object part2() {
		Map<Point, Trace> tracesField = field.entrySet().stream()
				.collect(Collectors.toMap(Map.Entry::getKey, e -> Trace.MAP.get(e.getValue())));
		long totalLength = tracesField.values().stream().filter(t -> t != Trace.WALL).count();
		
		SectionsIndex sectionsIndex = new SectionsIndex();
		for (Map.Entry<Point, Trace> e : tracesField.entrySet())
			if (e.getValue() != Trace.EMPTY && e.getValue() != Trace.WALL)
				sectionsIndex.add(Section.ofTrace(e.getKey(), e.getValue()));
		
		Queue<Point> queue = tracesField.entrySet().stream()
				.filter(e -> e.getValue() == Trace.EMPTY)
				.map(Map.Entry::getKey)
				.collect(Collectors.toCollection(ArrayDeque::new));
		
		while (!queue.isEmpty() && sectionsIndex.totalLength < totalLength) {
			Point current = queue.remove();
			if (Trace.EMPTY != tracesField.get(current))
				continue;
			
			List<Trace> candidates = candidates(current, tracesField);
			if (candidates.size() > 1) {
				List<Trace> filtered = new ArrayList<>();
				for (Trace candidate : candidates) {
					Section section = Section.ofTrace(current, candidate);
					Section connected = sectionsIndex.tryConnect(section);
					if (!connected.isLoop() || connected.length() == totalLength)
						filtered.add(candidate);
				}
				candidates = filtered;
			}
			if (candidates.size() == 1) {
				tracesField.put(current, candidates.getFirst());
				Direction.stream().map(current::shift).forEach(queue::add);

				sectionsIndex.add(Section.ofTrace(current, candidates.getFirst()));
			} else {
				queue.add(current);
			}
		}

		return timeToPrint(tracesField);
	}
	
	static final class SectionsIndex {
		private final Map<SectionEnd, Section> sections = new HashMap<>();
		private int totalLength = 0;
		
		Section tryConnect(Section candidate) {
			for (SectionEnd end : List.of(candidate.left(), candidate.right())) {
				Section neighbor = sections.get(end.opposite());
				if (neighbor != null)
					candidate = candidate.connect(neighbor, end);
			}
			return candidate;
		}
		
		void add(Section section) {
			totalLength += section.length;
			
			for (SectionEnd end : List.of(section.left(), section.right())) {
				Section neighbor = sections.remove(end.opposite());
				if (neighbor != null)
					section = section.connect(neighbor, end);
			}
			
			sections.put(section.left(), section);
			sections.put(section.right(), section);
		}
	}
	
	long timeToPrint(Map<Point, Trace> field) {
		long result = 0;
		for (Map.Entry<Point, Trace> entry : field.entrySet()) {
			Point pos = entry.getKey();
			result += entry.getValue().timeToPrint * (pos.x() * 1000L + pos.y() + 1);
		}
		return result;
	}
	
	List<Trace> candidates(Point pos, Map<Point, Trace> field) {
		Boolean[] pattern = new Boolean[DIRECTIONS.length];
		for (int i = 0; i < DIRECTIONS.length; i++) {
			Direction direction = DIRECTIONS[i];
			Trace neighbour = field.get(pos.shift(direction));
			pattern[i] = neighbour == null ? Boolean.FALSE : neighbour.connectionFrom(direction);
		}
		return Trace.CANDIDATES.stream().filter(t -> t.matches(pattern)).toList();
	}
	
	@RequiredArgsConstructor
	enum Trace {
		EMPTY('.', 0, new Boolean[] {null, null, null, null}),
		WALL('#', 0, new Boolean[] {false, false, false, false}),
		VERTICAL('|', 2, Direction.UP, Direction.DOWN),
		HORIZONTAL('-', 3, Direction.LEFT, Direction.RIGHT),
		CORNER_T_L('F', 5, Direction.RIGHT, Direction.DOWN),
		CORNER_T_R('7', 7, Direction.LEFT, Direction.DOWN),
		CORNER_B_L('L', 11, Direction.UP, Direction.RIGHT),
		CORNER_B_R('J', 13, Direction.UP, Direction.LEFT);
		
		static final List<Trace> CANDIDATES = List.of(VERTICAL, HORIZONTAL, CORNER_T_L, CORNER_T_R, CORNER_B_L, CORNER_B_R);
		static final Map<Character, Trace> MAP = Stream.concat(CANDIDATES.stream(), Stream.of(EMPTY, WALL))
						.collect(Collectors.toMap(Trace::symbol, t -> t));
		
		final char symbol;
		final long timeToPrint;
		final Direction firstDirection;
		final Direction secondDirection;
		final Boolean[] connections;
		final Boolean[] connectionsReversed;
		
		Trace(char symbol, long timeToPrint, Direction firstDirection, Direction secondDirection, Boolean[] connections) {
			Boolean[] connectionsReversed = new Boolean[DIRECTIONS.length];
			for (Direction direction : DIRECTIONS)
				connectionsReversed[direction.ordinal()] = connections[direction.reverse().ordinal()];
			this(symbol, timeToPrint, firstDirection, secondDirection, connections, connectionsReversed);
		}
		
		Trace(char symbol, long timeToPrint, Boolean[] connections) {
			this(symbol, timeToPrint, null, null, connections);
		}
		
		Trace(char symbol, long timeToPrint, Direction firstDirection, Direction secondDirection) {
			Boolean[] connections = new Boolean[] {false, false, false, false};
			connections[firstDirection.ordinal()] = true;
			connections[secondDirection.ordinal()] = true;
			this(symbol, timeToPrint, firstDirection, secondDirection, connections);
		}
		
		char symbol() {
			return symbol;
		}
		
		Boolean connectionFrom(Direction direction) {
			return connectionsReversed[direction.ordinal()];
		}
		
		boolean matches(Boolean[] pattern) {
			for (int i = 0; i < pattern.length; i++) {
				Boolean p = pattern[i];
				if (p != null && p != connections[i])
					return false;
			}
			return true;
		}
	}
	
	record SectionEnd(Point pos, Direction dir) {
		
		Point pointsTo() {
			return pos.shift(dir);
		}
		
		SectionEnd opposite() {
			return new SectionEnd(pointsTo(), dir.reverse());
		}
	}
	
	record Section(SectionEnd left, SectionEnd right, int length) {
		
		static Section ofTrace(Point p, Trace t) {
			return new Section(new SectionEnd(p, t.firstDirection), new SectionEnd(p, t.secondDirection), 1);
		}
		
		SectionEnd otherEnd(SectionEnd end) {
			return end.equals(left) ? right : left;
		}
		
		Section connect(Section other, SectionEnd end) {
			return new Section(otherEnd(end), other.otherEnd(end.opposite()), length + other.length);
		}
		
		boolean isLoop() {
			return left.pointsTo().equals(right.pointsTo());
		}
	}
}