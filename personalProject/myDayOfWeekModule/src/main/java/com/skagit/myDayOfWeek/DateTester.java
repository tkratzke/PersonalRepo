package com.skagit.myDayOfWeek;

import java.time.DayOfWeek;
import java.time.LocalDate;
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
	private static final boolean _StartWithYearEffect;
	static {
		long seed = -1L;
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
		_StartWithYearEffect = System.getProperty("StartWithYearEffect") != null;
	}

	public static void main(final String[] args) {
		boolean testYearEffectOnly = _StartWithYearEffect;
		/** _Seed = -1 means super-random, 0 means 10291953, else, use given. */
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
				int nRight = 0, nWrong = 0;
				boolean syntaxError = false;
				LocalDate date = null;
				for (int k = 0; k < _NInQuiz;) {
					if (!syntaxError) {
						date = dateGenerator.generateRandomDate();
					}
					syntaxError = false;
					final MyDayOfWeek myDayOfWeek = new MyDayOfWeek(date);
					if (!onFirstLine) {
						System.out.println();
						onFirstLine = false;
					}
					if (!testYearEffectOnly) {
						System.out.printf("%s: Enter day of Week (Q=quit): ", MyDayOfWeek._DateFormatter.format(date));
					} else {
						System.out.printf("%s: Enter YearEffect (Q=quit): ", MyDayOfWeek._DateFormatter.format(date));
					}
					final String s = sysInScanner.next();
					if (s.length() == 0 || s.toLowerCase().charAt(0) == 'q') {
						break OUTSIDE_LOOP;
					}
					if ("change".equals(s.toLowerCase())) {
						testYearEffectOnly = !testYearEffectOnly;
						continue OUTSIDE_LOOP;
					}
					if (!testYearEffectOnly) {
						final DayOfWeek dayOfWeek0 = convertToDayOfWeek(s);
						if (dayOfWeek0 == null) {
							syntaxError = true;
						} else {
							final DayOfWeek dayOfWeek1 = myDayOfWeek._answer;
							if (dayOfWeek0 == dayOfWeek1) {
								++nRight;
								++k;
							} else {
								System.out.printf("\tWrong, right answer is %s.\n", new MyDayOfWeek(date).getString());
								++nWrong;
							}
						}
					} else {
						int yearEffect0 = 0;
						try {
							yearEffect0 = Integer.parseInt(s);
							yearEffect0 = (yearEffect0 % 7 + 7) % 7;
							final int yearEffect1 = myDayOfWeek._yearEffect;
							if (yearEffect0 == yearEffect1) {
								++nRight;
								++k;
							} else {
								System.out.printf("\tWrong, right answer is %d.\n", yearEffect0);
								++nWrong;
							}
						} catch (final Exception e) {
							syntaxError = true;
						}
					}
					if (syntaxError) {
						System.out.printf("\tSYNTAX ERROR.\n");
						--k;
					}
				}

				final int nTotal = nRight + nWrong;
				System.out.printf("\n%d of %d right, took %f seconds per try.\n\n\n", nRight, nTotal,
						(System.currentTimeMillis() - millis0) / (1000d * nTotal));
			}
		} catch (final Exception e) {
			e.printStackTrace();
		}

	}
}