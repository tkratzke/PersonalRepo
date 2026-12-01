package com.skagit.myDayOfWeek;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Locale;

/**
 * <pre>
 * https://www.calculator.net/day-of-the-week-calculator.html?today=12%2F12%2F1900&x=27&y=24
 * https://en.wikipedia.org/wiki/Doomsday_rule
 * </pre>
 */

public class MyDayOfWeek {
	private static final DateTimeFormatter _Formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	final private static int[] _CenturyToOffset = { 2 /* 2000 */, 0 /* 1700 */, 5/* 1800 */, 3/* 1900 */ };

	final static private int _YearToOffset(final int yy) {
		final int q = yy / 12;
		final int r0 = yy % 12;
		final int r1 = r0 / 4;
		return (q + r0 + r1) % 7;
	}

	final static private int _Shift(final int yyyy, final int oneToTwelve) {
		if (oneToTwelve > 2 || yyyy % 4 != 0) {
			return 0;
		}
		if (yyyy % 100 == 0) {
			return yyyy % 400 == 0 ? 1 : 0;
		}
		return 1;
	}

	final private static int[] _MonthToOffset = { //
			4, // (or 3)
			0, // (or -1)
			0, //
			3, 5, 1, //
			3, 6, 2, //
			4, 0, 2, //
	};

	final LocalDate _localDate;
	final int _centuryOffset;
	final int _yearOffset;
	final int _monthOffset;
	final int _dayOfMonth;
	final int _shift;
	final DayOfWeek _answer;

	private MyDayOfWeek(final LocalDate localDate) {
		_localDate = localDate;
		final int yyyy = _localDate.getYear();
		final int oneToTwelve = _localDate.getMonth().getValue();

		_centuryOffset = _CenturyToOffset[(yyyy / 100) % 4];
		_yearOffset = _YearToOffset(yyyy % 100);
		_monthOffset = _MonthToOffset[oneToTwelve - 1];
		_dayOfMonth = localDate.getDayOfMonth();
		_shift = _Shift(yyyy, oneToTwelve);

		final int sum = (_centuryOffset + _yearOffset + _monthOffset + _dayOfMonth - _shift) % 7;
		final int oneToSeven = sum + (sum <= 0 ? 7 : 0);
		_answer = DayOfWeek.of(oneToSeven);
	}

	private String getString() {
		final StringBuilder s0 = new StringBuilder().append(String.format("%s. %d + %d + %d + %2d",
				_Formatter.format(_localDate), _centuryOffset, _yearOffset, _monthOffset, _dayOfMonth));
		s0.append(_shift != 0 ? String.format(" - %d. ", _shift) : String.format(".%4s ", ""));
		s0.append(_answer.getDisplayName(TextStyle.SHORT, Locale.US));
		return s0.toString();
	}

	@Override
	public String toString() {
		return getString();
	}

	private static void processLocalDate(final LocalDate localDate) {
		final String dateString = _Formatter.format(localDate);
		final DayOfWeek dayOfWeek0 = localDate.getDayOfWeek();
		final MyDayOfWeek myDayOfWeek = new MyDayOfWeek(localDate);
		final DayOfWeek dayOfWeek1 = myDayOfWeek._answer;
		System.out.printf("\n%s", myDayOfWeek.getString());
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
		for (long k = 0; k <= nDays; k++) {
			processLocalDate(startDate.plusDays(k));
		}
	}

	public static void main(final String[] args) {
		final String[] dateStrings = { //
				"1900-01-01", //
				"1900-01-02", //
				"1900-02-28", //
				"1900-03-01", //
				"2000-02-29", //
				"1941-12-07", //
				"1948-04-04", //
				"1949-09-30", //
				"1951-05-24", //
				"1953-10-29", //
				"1955-04-18", //
				"1958-02-18", //
				"1960-10-29", //
				"1963-11-22", //
				"1979-12-29", //
				"1980-05-18", //
				"1982-08-13", //
				"1985-03-02", //
				"1991-01-05", //
				"2000-01-01", //
				"2001-09-11", //
				"2023-03-03", //
		};
		Arrays.sort(dateStrings);
		final int nDateStrings = dateStrings.length;
		for (int k = 0; k < nDateStrings; ++k) {
			final String dateString = dateStrings[k];
			final LocalDate localDate = LocalDate.parse(dateString, _Formatter);
			processLocalDate(localDate);
		}
	}

}
