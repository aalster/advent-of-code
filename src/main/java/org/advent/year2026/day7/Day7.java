package org.advent.year2026.day7;

import org.advent.common.NumbersAdventUtils;
import org.advent.common.Point;
import org.advent.common.Utils;
import org.advent.runner.AdventDay;
import org.advent.runner.DayRunner;
import org.advent.runner.ExpectedAnswers;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Scanner;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class Day7 extends AdventDay {
	
	static void main() {
		new DayRunner(new Day7()).runAll();
	}
	
	@Override
	public List<ExpectedAnswers> expected() {
		return List.of(
				new ExpectedAnswers("example.txt", "10185,13797", ExpectedAnswers.IGNORE),
				new ExpectedAnswers("input.txt", "19811,18879", "16335,17193")
		);
	}
	
	List<Definition> definitions;
	
	@Override
	public void prepare(String file) {
		Scanner input = Utils.scanFileNearClass(getClass(), file);
		definitions = Utils.readLines(input).stream().map(Definition::parse).toList();
	}
	
	@Override
	public Object part1() {
		Map<String, Definition> definitionsMap = definitions.stream()
				.collect(Collectors.toMap(Definition::name, l -> l, (a, _) -> a));
		
		Equation eq = Equation.var("SHOVEL");
		while (!eq.isConstant())
			eq = eq.substitute(definitionsMap.get(eq.nextVar()));
		
		return eq.constant().toString();
	}
	
	@Override
	public Object part2() {
		Map<String, List<Equation>> equationsByVar = new HashMap<>();
		for (Definition definition : definitions) {
			Equation equation = definition.toEquation();
			for (String var : equation.coeffs().keySet())
				equationsByVar.computeIfAbsent(var, _ -> new ArrayList<>()).add(equation);
		}
		
		Set<Equation> used = Collections.newSetFromMap(new IdentityHashMap<>());
		Map<String, Definition> solvedByVar = new HashMap<>();
		Queue<Equation> queue = new ArrayDeque<>();
		Set<String> seen = new HashSet<>();
		Consumer<String> see = v -> {
			if (seen.add(v))
				queue.addAll(equationsByVar.getOrDefault(v, List.of()));
		};
		
		see.accept("X");
		Equation x = Equation.var("X");
		while (!x.isConstant()) {
			Equation equation = queue.remove();
			if (!used.add(equation))
				continue;
			equation.coeffs().keySet().forEach(see);
			
			equation = reduce(equation, solvedByVar);
			if (!equation.isConstant()) {
				Definition definition = equation.solveFor(equation.nextVar());
				solvedByVar.put(definition.name(), definition);
				x = reduce(x, solvedByVar);
			}
		}
		return x.constant().toString();
	}
	
	Equation reduce(Equation equation, Map<String, Definition> solvedByVar) {
		while (true) {
			Optional<String> v = equation.coeffs().keySet().stream().filter(solvedByVar::containsKey).findFirst();
			if (v.isEmpty())
				return equation;
			equation = equation.substitute(solvedByVar.get(v.get()));
		}
	}
	
	record Definition(String name, Equation value) {
		
		Equation toEquation() {
			// y = ax + b    ->    y - ax - b = 0
			return Equation.var(name()).minus(value());
		}
		
		static Definition parse(String line) {
			String[] split = line.split(" is ");
			String name = split[0];
			String[] parts = split[1].split(" ");
			
			if (parts[0].equals("at"))
				return new Definition(name, Equation.constant(FractionPoint.of(parts[1])));
			if (parts[0].equals("between"))
				return new Definition(name, Equation.var(parts[1]).plus(Equation.var(parts[3])).times(Fraction.TWO.inverse()));
			if (parts[1].equals("from"))
				return new Definition(name, Equation.var(parts[2]).plus(Equation.constant(FractionPoint.of(parts[0]))));
			throw new RuntimeException("Unknown value: " + line);
		}
	}
	
	record Fraction(int num, int div) {
		static final Fraction MINUS_ONE = Fraction.ofInt(-1);
		static final Fraction ZERO = Fraction.ofInt(0);
		static final Fraction ONE = Fraction.ofInt(1);
		static final Fraction TWO = Fraction.ofInt(2);
		
		static Fraction ofInt(int num) {
			return of(num, 1);
		}
		
		static Fraction of(int num, int div) {
			return new Fraction(num, div);
		}
		
		Fraction(int num, int div) {
			if (div <= 0)
				throw new RuntimeException("invalid fraction: " + num + "/" + div);
			
			int gcd = Math.abs(NumbersAdventUtils.gcd(num, div));
			this.num = num / gcd;
			this.div = div / gcd;
		}
		
		Fraction add(Fraction other) {
			int lcm = NumbersAdventUtils.lcm(div, other.div);
			return Fraction.of(lcm / div * num + lcm / other.div * other.num, lcm);
		}
		
		Fraction mul(Fraction other) {
			int gcd1 = Math.abs(NumbersAdventUtils.gcd(num, other.div));
			int gcd2 = Math.abs(NumbersAdventUtils.gcd(other.num, div));
			return Fraction.of((num / gcd1) * (other.num / gcd2), (div / gcd2) * (other.div / gcd1));
		}
		
		Fraction negate() {
			return Fraction.of(-num, div);
		}
		
		Fraction inverse() {
			return num < 0 ? Fraction.of(-div, -num) : Fraction.of(div, num);
		}
		
		boolean isZero() {
			return num == 0;
		}
		
		Fraction zeroToNull() {
			return isZero() ? null : this;
		}
		
		@Override
		public String toString() {
			return div == 1 ? "" + num : num + "/" + div;
		}
	}
	
	record FractionPoint(Fraction x, Fraction y) {
		static FractionPoint ZERO = FractionPoint.of(Fraction.ZERO, Fraction.ZERO);
		
		static FractionPoint of(String text) {
			Point p = Point.parse(text);
			return of(Fraction.ofInt(p.x()), Fraction.ofInt(p.y()));
		}
		
		static FractionPoint of(Fraction x, Fraction y) {
			return new FractionPoint(x, y);
		}
		
		FractionPoint add(FractionPoint other) {
			return FractionPoint.of(x.add(other.x), y.add(other.y));
		}
		
		FractionPoint mul(Fraction k) {
			return FractionPoint.of(x.mul(k), y.mul(k));
		}
		
		@Override
		public String toString() {
			return x + "," + y;
		}
	}
	
	record Equation(Map<String, Fraction> coeffs, FractionPoint constant) {
		
		static Equation var(String var) {
			return Equation.of(Map.of(var, Fraction.ONE), FractionPoint.ZERO);
		}
		
		static Equation constant(FractionPoint constant) {
			return Equation.of(Map.of(), constant);
		}
		
		static Equation of(Map<String, Fraction> coeffs, FractionPoint constant) {
			return new Equation(coeffs, constant);
		}
		
		Equation times(Fraction k) {
			if (k.isZero())
				return Equation.of(Map.of(), FractionPoint.ZERO);
			return Equation.of(coeffs.entrySet().stream()
							.collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().mul(k))),
					constant.mul(k));
		}
		
		Equation plus(Equation other) {
			Map<String, Fraction> nextCoeffs = new HashMap<>(coeffs);
			other.coeffs.forEach((k, v) -> nextCoeffs.merge(k, v, (a, b) -> a.add(b).zeroToNull()));
			return Equation.of(nextCoeffs, constant.add(other.constant));
		}
		
		Equation minus(Equation other) {
			return plus(other.times(Fraction.MINUS_ONE));
		}
		
		private Equation without(String var) {
			Map<String, Fraction> nextCoeffs = new HashMap<>(coeffs);
			nextCoeffs.remove(var);
			return Equation.of(nextCoeffs, constant);
		}
		
		Equation substitute(Definition definition) {
			return without(definition.name()).plus(definition.value().times(coeffs.get(definition.name())));
		}
		
		Definition solveFor(String var) {
			return new Definition(var, without(var).times(coeffs.get(var).inverse().negate()));
		}
		
		String nextVar() {
			return coeffs.keySet().iterator().next();
		}
		
		boolean isConstant() {
			return coeffs.isEmpty();
		}
		
		@Override
		public String toString() {
			return coeffs.entrySet().stream()
					.map(e -> e.getValue() + " * " + e.getKey())
					.collect(Collectors.joining(" + ", "", " + " + constant));
		}
	}
}