package org.advent.year2026.day6;

import org.advent.common.Direction;
import org.advent.common.Point;
import org.advent.common.Utils;
import org.advent.runner.AdventDay;
import org.advent.runner.DayRunner;
import org.advent.runner.ExpectedAnswers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day6 extends AdventDay {
	
	static void main() {
		new DayRunner(new Day6()).runAll();
	}
	
	@Override
	public List<ExpectedAnswers> expected() {
		return List.of(
				new ExpectedAnswers("example.txt", 6, "12,22"),
				new ExpectedAnswers("input.txt", 1538, "43,38")
		);
	}
	
	Map<Integer, Set<Integer>> connections;
	Map<Integer, Point> markers;
	int targetMarkerId;
	
	@Override
	public void prepare(String file) {
		Scanner input = Utils.scanFileNearClass(getClass(), file);
		
		connections = new HashMap<>();
		for (String line : Utils.readLines(input)) {
			String[] split = line.split("-");
			int left = Integer.parseInt(split[0]);
			List<Integer> rights = Arrays.stream(split[1].split(",")).map(Integer::parseInt).toList();
			connections.computeIfAbsent(left, _ -> new HashSet<>()).addAll(rights);
			rights.forEach(r -> connections.computeIfAbsent(r, _ -> new HashSet<>()).add(left));
		}
		
		markers = switch (file) {
			case "example.txt" -> Map.of(1, Point.parse("11,20"), 2, Point.parse("10,22"), 3, Point.parse("12,20"));
			case "input.txt" -> Map.of(1, Point.parse("47,30"), 2, Point.parse("29,59"), 3, Point.parse("56,35"));
			default -> throw new IllegalStateException("Unsupported value: " + file);
		};
		
		targetMarkerId = switch (file) {
			case "example.txt" -> 7;
			case "input.txt" -> 2026;
			default -> throw new IllegalStateException("Unsupported value: " + file);
		};
	}
	
	@Override
	public Object part1() {
		Set<Integer> border = connections.entrySet().stream()
				.filter(e -> e.getValue().size() < 4)
				.map(Map.Entry::getKey)
				.collect(Collectors.toSet());
		
		Set<Integer> outer = new HashSet<>();
		
		while (border.size() > 1) {
			outer.addAll(border);
			border = border.stream().map(connections::get).flatMap(Set::stream).filter(i -> !outer.contains(i)).collect(Collectors.toSet());
		}
		return border.iterator().next();
	}
	
	@Override
	public Object part2() {
		Map<Integer, Point> positions = findPositions();
		
		List<Integer> markerIds = new ArrayList<>(markers.keySet());
		Integer zeroMarker = markerIds.removeFirst();
		Point targetShift = markers.get(zeroMarker);
		Point sourceShift = positions.get(zeroMarker);
		
		List<Point> targetPoints = new ArrayList<>();
		List<Point> sourcePoints = new ArrayList<>();
		for (Integer markerId : markerIds) {
			targetPoints.add(markers.get(markerId).subtract(targetShift));
			sourcePoints.add(positions.get(markerId).subtract(sourceShift));
		}
		
		Function<Point, Point> transformation = findTransformation(sourcePoints, targetPoints);
		Point result = transformation.apply(positions.get(targetMarkerId).subtract(sourceShift)).shift(targetShift);
		return result.x() + "," + result.y();
	}
	
	private Map<Integer, Point> findPositions() {
		Set<Integer> corners = new HashSet<>();
		Set<Integer> border = new HashSet<>();
		for (Map.Entry<Integer, Set<Integer>> entry : connections.entrySet()) {
			if (entry.getValue().size() < 4) {
				border.add(entry.getKey());
				if (entry.getValue().size() < 3)
					corners.add(entry.getKey());
			}
		}
		
		Map<Integer, Point> positions = new HashMap<>();
		Point position = Point.ZERO;
		Integer current = corners.iterator().next();
		
		while (true) {
			positions.put(current, position);
			if (corners.contains(current) && !position.equals(Point.ZERO))
				break;
			position = position.shift(Direction.RIGHT);
			
			current = connections.get(current).stream()
					.filter(border::contains)
					.filter(n -> !positions.containsKey(n))
					.findAny()
					.orElse(null);
		}
		
		List<Integer> currentRow = new ArrayList<>(positions.keySet());
		while (positions.size() < connections.size()) {
			List<Integer> nextRow = new ArrayList<>();
			for (Integer id : currentRow) {
				Integer nextLight = connections.get(id).stream().filter(n -> !positions.containsKey(n)).findAny().orElseThrow();
				nextRow.add(nextLight);
				positions.put(nextLight, positions.get(id).shift(Direction.DOWN));
			}
			currentRow = nextRow;
		}
		return positions;
	}
	
	Function<Point, Point> findTransformation(List<Point> source, List<Point> target) {
		Function<Point, Point> transformation = Function.identity();
		
		for (int i = 0; i < 2; i++) {
			for (int j = 0; j < 4; j++) {
				if (source.stream().map(transformation).toList().equals(target))
					return transformation;
				transformation = transformation.andThen(p -> new Point(p.y(), -p.x()));
			}
			transformation = p -> new Point(p.x(), -p.y());
		}
		
		throw new RuntimeException("not found");
	}
}