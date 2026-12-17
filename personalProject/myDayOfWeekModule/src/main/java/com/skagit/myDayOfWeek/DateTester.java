package com.skagit.myDayOfWeek;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

public class DateTester {

	public final Random _r;
	public final LocalDate _startDate, _endDate;
	public final long _startEpochDay;
	public final long _endEpochDay;

	public DateTester(final Random r, final LocalDate startDate, final LocalDate endDate) {
		_r = r;
		_startDate = startDate;
		_endDate = endDate;
		_startEpochDay = _startDate.toEpochDay();
		_endEpochDay = _endDate.toEpochDay();
	}

	public LocalDate generateRandomDate() {
		return LocalDate.ofEpochDay(_r.nextLong(_startEpochDay, _endEpochDay));
	}

	private static DayOfWeek convertToDayOfWeek(final String response) {
		final char c0 = response.toLowerCase().charAt(0);
		switch (c0) {
		case 'm':
			return DayOfWeek.MONDAY;
		case 'w':
			return DayOfWeek.WEDNESDAY;
		case 'f':
			return DayOfWeek.FRIDAY;
		case 't':
			final char c1 = response.toLowerCase().charAt(1);
			return c1 == 'u' ? DayOfWeek.TUESDAY : DayOfWeek.THURSDAY;
		case 's':
			final char c2 = response.toLowerCase().charAt(1);
			return c2 == 'a' ? DayOfWeek.SATURDAY : DayOfWeek.SUNDAY;
		case 'q':
			System.exit(25);
		}
		return null;
	}

	private static final long _Seed;
	private static final int _NInQuiz;
	private static final LocalDate _StartDate;
	private static final LocalDate _EndDate;
	private static final DateTimeFormatter _DateFormatter;
	static {
		long seed;
		try {
			seed = Long.getLong("Seed");
		} catch (final Exception e) {
			seed = 19531029;
		}
		_Seed = seed;
		int nInQuiz;
		try {
			nInQuiz = Integer.getInteger("NInQuiz");
		} catch (final Exception e) {
			nInQuiz = 1;
		}
		_NInQuiz = nInQuiz;
		LocalDate startDate;
		try {
			final String localDateString = System.getProperty("StartDate");
			startDate = LocalDate.parse(localDateString);
		} catch (final Exception e) {
			startDate = LocalDate.parse("1900-01-01");
		}
		_StartDate = startDate;
		LocalDate endDate;
		try {
			final String localDateString = System.getProperty("EndDate");
			endDate = LocalDate.parse(localDateString);
		} catch (final Exception e) {
			endDate = LocalDate.parse("2100-01-01");
		}
		_EndDate = endDate;
		DateTimeFormatter dateFormatter;
		try {
			dateFormatter = DateTimeFormatter.ofPattern(System.getProperty("DateFormatter")).withLocale(Locale.US);
		} catch (final Exception e) {
			dateFormatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy").withLocale(Locale.US);
		}
		_DateFormatter = dateFormatter;
	}

	public static void main(final String[] args) {
		/**
		 * _Seed = -1 means super-random, seed = 0 means use 10291953, and any other
		 * seed means to use that.
		 */
		final Random r;
		if (_Seed == -1) {
			r = new Random();
		} else if (_Seed == 0) {
			r = new Random(10291953);
		} else {
			r = new Random(_Seed);
		}
		final DateTester dateGenerator = new DateTester(r, _StartDate, _EndDate);

		boolean onFirstLine = true;
		try (Scanner sysInScanner = new Scanner(System.in)) {
			OUTSIDE_LOOP: for (;;) {
				final long millis0 = System.currentTimeMillis();
				int nRight = 0;
				for (int k = 0; k < _NInQuiz; ++k) {
					final LocalDate date = dateGenerator.generateRandomDate();
					if (!onFirstLine) {
						System.out.println();
						onFirstLine = false;
					}
					System.out.printf("%s: Enter day of Week (Q=quit): ", _DateFormatter.format(date));
					final String s = sysInScanner.next();
					if (s.length() == 0 || s.toLowerCase().charAt(0) == 'q') {
						break OUTSIDE_LOOP;
					}
					final DayOfWeek dayOfWeek0 = convertToDayOfWeek(s);
					final DayOfWeek dayOfWeek1 = date.getDayOfWeek();
					if (dayOfWeek0 == dayOfWeek1) {
						++nRight;
					} else {
						System.out.printf("\tWrong, right answer is %s.\n", dayOfWeek1.toString());
					}

				}
				System.out.printf("\n%d of %d right, took %f seconds per try.\n\n\n", nRight, _NInQuiz,
						(System.currentTimeMillis() - millis0) / (1000d * _NInQuiz));
			}
		} catch (final Exception e) {
			e.printStackTrace();
		}

	}
}