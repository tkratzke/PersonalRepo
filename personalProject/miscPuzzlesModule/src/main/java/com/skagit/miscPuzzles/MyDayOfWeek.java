package com.skagit.miscPuzzles;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.TreeMap;
import java.util.stream.IntStream;

/**
 * <pre>
 * https://www.calculator.net/day-of-the-week-calculator.html?today=12%2F12%2F1900&x=27&y=24
 * https://en.wikipedia.org/wiki/Doomsday_rule
 * </pre>
 */

public class MyDayOfWeek {
	private static final DateTimeFormatter _Formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	final private static int[] _MonthToOffset = { //
			4 /* (or 3) */, 0 /* (or -1) */, 0, 3, 5, 1, 3, 6, 2, 4, 0, 2, //
	};

	final private static int[] _CenturyOffsets;
	static {
		final DayOfWeek[] centuryAnchors = { //
				DayOfWeek.TUESDAY, // 2000
				DayOfWeek.SUNDAY, // 1700
				DayOfWeek.FRIDAY, // 1800
				DayOfWeek.WEDNESDAY // 1900
		};
		_CenturyOffsets = new int[centuryAnchors.length];
		IntStream.range(0, centuryAnchors.length).forEach(k -> {
			_CenturyOffsets[k] = (centuryAnchors[k].ordinal() + 1) % 7;
		});
	}

	final LocalDate _localDate;
	final int _centuryOffset;
	final int _yearOffset;
	final int _monthOffset;
	final int _dayOfMonth;
	final DayOfWeek _answer;

	private MyDayOfWeek(final LocalDate localDate) {
		_localDate = localDate;
		final int yyyy = _localDate.getYear();

		_centuryOffset = _CenturyOffsets[(yyyy / 100) % 4];

		final int yy = yyyy % 100;
		final int q = yy / 12;
		final int r0 = yy % 12;
		final int r1 = r0 / 4;
		_yearOffset = q + r0 + r1;

		final int oneToTwelve = _localDate.getMonth().getValue();
		final int monthOffsetWithoutShift = _MonthToOffset[oneToTwelve - 1];
		if (oneToTwelve > 2 || yyyy % 4 != 0) {
			_monthOffset = monthOffsetWithoutShift;
		} else if (yyyy % 100 == 0) {
			_monthOffset = monthOffsetWithoutShift - (yyyy % 400 == 0 ? 1 : 0);
		} else {
			_monthOffset = monthOffsetWithoutShift - 1;
		}

		_dayOfMonth = localDate.getDayOfMonth();

		final int sum = (_centuryOffset + _yearOffset + _monthOffset + _dayOfMonth) % 7;
		final int oneToSeven = sum + (sum <= 0 ? 7 : 0);
		_answer = DayOfWeek.of(oneToSeven);
	}

	private String getString() {
		return String.format("%s. Cntry[%d] Yr[%d] Mnth[%d] DOM[%d]: %s", _Formatter.format(_localDate), _centuryOffset,
				_yearOffset, _monthOffset, _dayOfMonth, _answer.getDisplayName(TextStyle.SHORT, Locale.US));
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

	private static void finishUp() {
		final TreeMap<Integer, Month[]> monthOffsetToMonth = new TreeMap<>();
		monthOffsetToMonth.put(0, new Month[] { Month.FEBRUARY, Month.MARCH, Month.NOVEMBER });
		monthOffsetToMonth.put(1, new Month[] { Month.JUNE });
		monthOffsetToMonth.put(2, new Month[] { Month.SEPTEMBER, Month.DECEMBER });
		monthOffsetToMonth.put(3, new Month[] { Month.APRIL, Month.JULY });
		monthOffsetToMonth.put(4, new Month[] { Month.JANUARY, Month.OCTOBER });
		monthOffsetToMonth.put(5, new Month[] { Month.MAY });
		monthOffsetToMonth.put(6, new Month[] { Month.AUGUST });
		final String[] s = { "" };
		monthOffsetToMonth.forEach((offset, months) -> {
			s[0] += "\n" + Integer.toString(offset) + ": ";
			boolean first = true;
			for (final Month m : months) {
				if (!first) {
					s[0] += ",";
				}
				s[0] += m.getDisplayName(TextStyle.SHORT, Locale.US);
				first = false;
			}
		});
		System.out.printf("\n%s", s[0]);
	}

	public static void main(final String[] args) {
		final LocalDate startDate = LocalDate.of(1900, 1, 1);
		final LocalDate endDate = LocalDate.now();
		final long nDays = ChronoUnit.DAYS.between(startDate, endDate);
		for (long k = 0; k <= nDays; k++) {
			processLocalDate(startDate.plusDays(k));
		}
		finishUp();
	}

	public static void main1(final String[] args) {
		final String[] dateStrings = { //
				"1900-01-01", //
				"1900-01-02", //
				"1900-02-28", //
				"1900-03-01", //
				"2000-02-29", //
				"1941-12-07", //
				"1948-04-04", //
				"1953-10-29", //
				"1955-04-18", //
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
		final int nDateStrings = dateStrings.length;
		for (int k = 0; k < nDateStrings; ++k) {
			final String dateString = dateStrings[k];
			final LocalDate localDate = LocalDate.parse(dateString, _Formatter);
			processLocalDate(localDate);
		}
		finishUp();
	}

}
