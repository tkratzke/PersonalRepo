package com.skagit.linearSystemGenerator;

class Difficulty implements Comparable<Difficulty> {

	final int _m;
	final int _ezM;
	final boolean _singular;
	final int _ordinal;

	/** The maximum value for _ezM is _m-1; this gives a triangular matrix. */
	Difficulty(final int m, final int ezM, final boolean singular) {
		this(m, ezM, singular, /* ordinal= */0);
	}

	Difficulty(final int m, final int ezM, final boolean singular, final int ordinal) {
		_m = Math.max(1, m);
		_ezM = Math.max(0, Math.min(_m - 1, ezM));
		_singular = singular;
		_ordinal = ordinal;
	}

	@Override
	public final int compareTo(final Difficulty difficulty) {
		if (difficulty == null) {
			return 1;
		}
		final int ordinal0 = _ordinal;
		final int ordinal1 = difficulty._ordinal;
		return ordinal0 < ordinal1 ? -1 : (ordinal0 > ordinal1 ? 1 : 0);
	}

	public String getString() {
		return String.format("[m,ezM]=[%d,%d%s]", _m, _ezM, _singular ? ",Snglr" : ",NonSnglr");
	}

	@Override
	public String toString() {
		return getString();
	}

}
