package org.advent.year2016.day5;

import lombok.SneakyThrows;
import org.advent.common.Utils;
import org.advent.runner.AdventDay;
import org.advent.runner.DayRunner;
import org.advent.runner.ExpectedAnswers;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Day5 extends AdventDay {
	
	public static void main(String[] args) {
		new DayRunner(new Day5()).runAll();
	}
	
	@Override
	public List<ExpectedAnswers> expected() {
		return List.of(
				new ExpectedAnswers("example.txt", "18f47a30", "05ace8e3"),
				new ExpectedAnswers("input.txt", "f97c354d", "863dde27")
		);
	}
	
	String line;
	
	@Override
	public void prepare(String file) {
		Scanner input = Utils.scanFileNearClass(getClass(), file);
		line = input.nextLine();
	}
	
	@Override
	public Object part1() {
		return processGoodHashes(line, goodHashes -> {
			StringBuilder result = new StringBuilder();
			while (result.length() < 8)
				result.append(goodHashes.take().charAt(5));
			return result.toString();
		});
	}
	
	@Override
	public Object part2() {
		return processGoodHashes(line, goodHashes -> {
			char[] result = "________".toCharArray();
			int charsRead = 0;
			while (charsRead < result.length) {
				String hash = goodHashes.take();
				int position = hash.charAt(5) - '0';
				if (0 <= position && position < 8 && result[position] == '_') {
					result[position] = hash.charAt(6);
					charsRead++;
				}
			}
			return new String(result);
		});
	}
	
	String processGoodHashes(String line, HashesConsumer handler) {
		int threads = Runtime.getRuntime().availableProcessors();
		try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {
			AtomicInteger index = new AtomicInteger(0);
			BlockingQueue<String> goodHashes = new LinkedBlockingQueue<>();
			for (int i = 0; i < threads; i++)
				executor.submit(GoodHashesProducer.create(goodHashes, line, index));
			
			try {
				String result = handler.apply(goodHashes);
				executor.shutdownNow();
				return result;
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
	}
	
	interface HashesConsumer {
		String apply(BlockingQueue<String> goodHashes) throws InterruptedException;
	}

	record GoodHashesProducer(MessageDigest digest, HexFormat hex, Queue<String> goodHashes, String line, AtomicInteger index) implements Runnable {

		@SneakyThrows
		static GoodHashesProducer create(Queue<String> queue, String line, AtomicInteger index) {
			return new GoodHashesProducer(MessageDigest.getInstance("MD5"), HexFormat.of(), queue, line, index);
		}

		@Override
		@SneakyThrows
		public void run() {
			byte[] input = new byte[line.length() + 10];
			System.arraycopy(line.getBytes(), 0, input, 0, line.length());
			byte[] hash = new byte[16];
			while (!Thread.currentThread().isInterrupted()) {
				int length = writeDigits(input, line.length(), index.incrementAndGet());
				digest.update(input, 0, length);
				digest.digest(hash, 0, hash.length);
				if (hash[0] == 0 && hash[1] == 0 && (hash[2] & 0b11110000) == 0)
					goodHashes.add(hex.formatHex(hash));
			}
		}

		static int writeDigits(byte[] buffer, int offset, int number) {
			int digits = 1;
			for (int n = number; n >= 10; n /= 10)
				digits++;
			int end = offset + digits;
			for (int i = end - 1; i >= offset; i--) {
				buffer[i] = (byte) ('0' + number % 10);
				number /= 10;
			}
			return end;
		}
	}
}