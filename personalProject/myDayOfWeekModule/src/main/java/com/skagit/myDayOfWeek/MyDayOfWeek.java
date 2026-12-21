package com.skagit.myDayOfWeek;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Map;

/**
 * <pre>
 * https://www.calculator.net/day-of-the-week-calculator.html?today=12%2F12%2F1900&x=27&y=24
 * https://en.wikipedia.org/wiki/Doomsday_rule
 * </pre>
 */

public class MyDayOfWeek {
	static final DateTimeFormatter _DateFormatter;
	static {
		DateTimeFormatter dateFormatter;
		try {
			dateFormatter = DateTimeFormatter.ofPattern(System.getProperty("DateFormatter")).withLocale(Locale.US);
		} catch (final Exception e) {
			dateFormatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy").withLocale(Locale.US);
		}
		_DateFormatter = dateFormatter;

	}

	final private static int[] _CenturyEffects = { //
			2, // 1600, 2000, ...
			0, // 1700
			5, // 1800
			3, // 1900
	};

	final static private int[] getYearEffect(final int yy) {
		final int q0 = yy / 12;
		final int r = yy % 12;
		final int q1 = r / 4;
		return new int[] { q0, ((r + q1) % 7 + 7) % 7 };
	}

	final private static Map<Month, Integer> _MonthEffects = Map.ofEntries(//
			Map.entry(Month.FEBRUARY, 0), //
			Map.entry(Month.MARCH, 0), //
			Map.entry(Month.NOVEMBER, 0), //
			Map.entry(Month.JUNE, 1), //
			Map.entry(Month.SEPTEMBER, 2), //
			Map.entry(Month.DECEMBER, 2), //
			Map.entry(Month.APRIL, 3), //
			Map.entry(Month.JULY, 3), //
			Map.entry(Month.JANUARY, 4), //
			Map.entry(Month.OCTOBER, 4), //
			Map.entry(Month.MAY, 5), //
			Map.entry(Month.AUGUST, 6) //
	);

	final LocalDate _localDate;
	final int _monthEffect;
	final int _dayOfMonth;
	final int _centuryEffect;
	final int[] _yearEffect;
	final int _leapYearAdj;
	final DayOfWeek _answer;

	MyDayOfWeek(final LocalDate localDate) {
		_localDate = localDate;
		final Month month = _localDate.getMonth();
		_monthEffect = _MonthEffects.get(month);
		_dayOfMonth = localDate.getDayOfMonth();
		final int yyyy = _localDate.getYear();
		_centuryEffect = _CenturyEffects[(yyyy / 100) % 4];
		_yearEffect = getYearEffect(yyyy % 100);
		if (month.getValue() > 2) {
			_leapYearAdj = 0;
		} else {
			final boolean isLeapYear = (yyyy % 4 != 0) ? false : ((yyyy % 100 != 0) ? true : (yyyy % 400 == 0));
			_leapYearAdj = isLeapYear ? 1 : 0;
		}
		final int sum = (//
		_centuryEffect + //
				_yearEffect[0] + _yearEffect[1] + //
				_monthEffect + _dayOfMonth - //
				_leapYearAdj) //
				% 7;
		final int oneToSeven = sum + (sum <= 0 ? 7 : 0);
		_answer = DayOfWeek.of(oneToSeven);
	}

	public String getString() {
		final int yyyy = _localDate.getYear();
		final int[] yearEffect = getYearEffect(yyyy % 100);
		final StringBuilder s0 = new StringBuilder().append(String.format("%s. %d + %d + %d + (%d + %d)", //
				_DateFormatter.format(_localDate), //
				_monthEffect, _dayOfMonth % 7, //
				_centuryEffect, //
				yearEffect[0], yearEffect[1] //
		));
		s0.append(_leapYearAdj != 0 ? String.format(" - %d. ", _leapYearAdj) : String.format(".%4s ", ""));
		s0.append(_answer.getDisplayName(TextStyle.SHORT, Locale.US));
		return s0.toString();
	}

	@Override
	public String toString() {
		return getString();
	}

	private static void processLocalDate(final LocalDate localDate) {
		final String dateString = _DateFormatter.format(localDate);
		final DayOfWeek dayOfWeek0 = localDate.getDayOfWeek();
		final MyDayOfWeek myDayOfWeek = new MyDayOfWeek(localDate);
		final DayOfWeek dayOfWeek1 = myDayOfWeek._answer;
		System.out.printf("%s", myDayOfWeek.getString());
		if (dayOfWeek0 != dayOfWeek1) {
			System.err.printf("\nFail: %s yielded %s instead of %s.", dateString,
					dayOfWeek1.getDisplayName(TextStyle.SHORT, Locale.US),
					dayOfWeek0.getDisplayName(TextStyle.SHORT, Locale.US));
			new Exception().printStackTrace();
			System.exit(33);
		}
	}

	public static void main0(final String[] args) {
		final LocalDate startDate = LocalDate.of(1900, 1, 1);
		final LocalDate endDate = LocalDate.now();
		final long nDays = ChronoUnit.DAYS.between(startDate, endDate);
		for (int k = 0; k <= nDays; k++) {
			if (k > 0) {
				System.out.println();
			}
			processLocalDate(startDate.plusDays(k));
		}
	}

	public static void main(final String[] args) {
		final LocalDate[] localDates = { //
				LocalDate.of(1600, 1, 1), //
				LocalDate.of(1700, 1, 1), //
				LocalDate.of(1800, 1, 1), //
				LocalDate.of(1900, 1, 1), //
				LocalDate.of(2000, 1, 1), //
				LocalDate.of(1900, 2, 28), //
				LocalDate.of(1999, 12, 31), //
				LocalDate.of(1923, 9, 17), //
				LocalDate.of(1926, 8, 14), //
				LocalDate.of(1948, 9, 30), //
				LocalDate.of(1952, 2, 28), //
				LocalDate.of(1952, 2, 29), //
				LocalDate.of(1952, 3, 1)//
		};
		final int nDates = localDates.length;
		for (int k = 0; k < nDates; ++k) {
			if (k > 0) {
				System.out.println();
			}
			processLocalDate(localDates[k]);
		}
	}
}
