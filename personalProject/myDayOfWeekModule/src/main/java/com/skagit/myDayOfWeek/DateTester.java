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
	}

	public static void main(final String[] args) {
		/** _Seed = -1 means super-random, 0 means 10291953, else, use given. */
		final Random r;
		if (_Seed == -1) {
			r = new Random();
		} else if (_Seed == 0) {
			r = new Random(10291953);
		} else {
			r = new Random(_Seed);
		}
		final DateTester dateTester = new DateTester(r, _StartDate, _EndDate);

		boolean firstQuiz = true;
		try (Scanner sysInScanner = new Scanner(System.in)) {
			OUTSIDE_LOOP: for (;;) {
				boolean testYearEffect = false;
				boolean testYearEffects = false;
				if (!firstQuiz) {
					System.out.printf("\n\n");
				}
				System.out.println(MyDayOfWeek._CheatSheet);
				System.out.printf("Enter Normal(N), YearEffect(Y), YearEffects(Ys), or Quit(Q): ");
				firstQuiz = false;
				final String bigS = sysInScanner.next().toLowerCase();
				switch (bigS.charAt(0)) {
				case 'q':
					break OUTSIDE_LOOP;
				case 'y':
					if (bigS.length() > 1) {
						testYearEffects = bigS.charAt(1) == 's';
						testYearEffect = !testYearEffects;
					} else {
						testYearEffects = false;
						testYearEffect = true;
					}
					break;
				default:
					break;
				}

				final long millis0 = System.currentTimeMillis();
				int nRight = 0, nWrong = 0;
				boolean syntaxError = false;
				LocalDate date = null;
				for (int k = 0; k < _NInQuiz;) {
					if (!syntaxError) {
						date = dateTester.generateRandomDate();
					}
					syntaxError = false;
					final MyDayOfWeek myDayOfWeek = new MyDayOfWeek(date);
					final String dateString = MyDayOfWeek._DateFormatter.format(date);
					final boolean testDoy = !testYearEffect && !testYearEffects;
					if (testDoy) {
						System.out.printf("%s: Enter day of Week (Q=Quit, Snq=Start New Quiz): ", dateString);
					} else if (testYearEffect) {
						System.out.printf("%s: Enter YearEffect (Q=Quit, Snq=Start New Quiz): ", dateString);
					} else {
						System.out.printf("%s: Enter YearEffects (Q=Quit, Snq=Start New Quiz): ", dateString);
					}
					final String s0 = sysInScanner.next();
					if (s0.length() == 0 || s0.toLowerCase().charAt(0) == 'q') {
						break OUTSIDE_LOOP;
					}
					if (s0.toLowerCase().startsWith("snq")) {
						continue OUTSIDE_LOOP;
					}
					if (testDoy) {
						final DayOfWeek dayOfWeek0 = convertToDayOfWeek(s0);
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
					} else if (testYearEffects) {
						try {
							final int yearEffect00 = Integer.parseInt(s0);
							final int yearEffect01 = Integer.parseInt(sysInScanner.next());
							final int[] yearEffect1 = myDayOfWeek._yearEffect;
							final int yearEffect10 = yearEffect1[0];
							final int yearEffect11 = yearEffect1[1];
							final int yE0 = ((yearEffect00 + yearEffect01) % 7 + 7) % 7;
							final int yE1 = ((yearEffect10 + yearEffect11) % 7 + 7) % 7;
							if (yE0 == yE1) {
								++nRight;
								++k;
							} else {
								System.out.printf("\tWrong, right answer is [%d,%d].\n", yearEffect10, yearEffect11);
								++nWrong;
							}
						} catch (final Exception e) {
							syntaxError = true;
						}
					} else {
						try {
							final int yE0 = Integer.parseInt(s0);
							final int[] yearEffect1 = myDayOfWeek._yearEffect;
							final int yearEffect10 = yearEffect1[0];
							final int yearEffect11 = yearEffect1[1];
							final int yE1 = ((yearEffect10 + yearEffect11) % 7 + 7) % 7;
							if (yE0 == yE1) {
								++nRight;
								++k;
							} else {
								System.out.printf("\tWrong, right answer is %d.\n", yE1);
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
				System.out.printf("\t%d of %d right, took %f seconds per right answer.", nRight, nTotal,
						(System.currentTimeMillis() - millis0) / (1000d * nRight));
			}
		} catch (final Exception e) {
			e.printStackTrace();
		}

	}
}