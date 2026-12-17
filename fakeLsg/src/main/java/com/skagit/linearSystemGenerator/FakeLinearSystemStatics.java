package com.skagit.linearSystemGenerator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Properties;

import com.skagit.utils.ResourcesLister;
import com.skagit.utils.StaticUtilities;

class FakeLinearSystemStatics {
	final static Properties _RunProperties;

	final static long _Seed;

	final static int _LoMult;
	final static int _HiMult;
	final static int _LoNudge;
	final static int _HiNudge;
	final static double _ThresholdForFraction;

	final static String _EqutnNamesString;
	final static String _VblNamesString;
	final static String[] _RemarksForInfeasible;
	final static String[] _RemarksForSolved;

	final static boolean _TriOnly;
	final static boolean _UseInitialDifficultyOnly;
	final static Difficulty[] _GivenDifficulties;
	final static private String _PropertiesFileRegEx = System.getProperty("PropertiesFileRegEx");

	static {
		final Class<?> clazz = StaticUtilities.getMyClass();
		final Package pckg = clazz.getPackage();
		_RunProperties = new Properties();
		final ResourcesLister.Resource[] rsrcs = ResourcesLister.getRsrcs(pckg, _PropertiesFileRegEx);
		Arrays.stream(rsrcs)//
				.forEach(rsrc -> {
					System.out.println(rsrc.getString());
					final Properties localProperties = new Properties();
					try (InputStream is = clazz.getResourceAsStream(rsrc._stringToUse);
							BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
						localProperties.load(reader);
					} catch (final IOException e) {
						e.printStackTrace();
					}
					try (InputStream is = clazz.getResourceAsStream(rsrc._stringToUse);
							BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
						_RunProperties.load(reader);
					} catch (final IOException e) {
						e.printStackTrace();
					}
				});

		/** The seed and constants for generating linear systems. */
		final long[] seed = { Long.MIN_VALUE };
		final int[] loMult = { Integer.MIN_VALUE };
		final int[] hiMult = { Integer.MIN_VALUE };
		final int[] loNudge = { Integer.MIN_VALUE };
		final int[] hiNudge = { Integer.MIN_VALUE };
		final double[] thresholdForFraction = { Double.NaN };

		/** The names for the equtns and vbls. */
		final String[] equtnNamesString = { null };
		final String[] vblNamesString = { null };

		/** The remarks for infeasible and solved problems. */
		final String[][] forInfeasible = new String[1][];
		final String[][] forSolved = new String[1][];

		try {
			seed[0] = Long.parseLong((String) _RunProperties.get("seed"));
			loMult[0] = Integer.parseInt((String) _RunProperties.get("loMult"));
			hiMult[0] = Integer.parseInt((String) _RunProperties.get("hiMult"));
			loNudge[0] = Integer.parseInt((String) _RunProperties.get("loNudge"));
			hiNudge[0] = Integer.parseInt((String) _RunProperties.get("hiNudge"));
			thresholdForFraction[0] = Double.parseDouble((String) _RunProperties.get("thresholdForFraction"));
			equtnNamesString[0] = _RunProperties.getProperty("equationNamesString");
			vblNamesString[0] = _RunProperties.getProperty("variableNamesString");
			final String sInfeasible = (String) _RunProperties.get("Infeasible");
			forInfeasible[0] = sInfeasible.split("\\n+");
			final String sSolved = (String) _RunProperties.get("Solved");
			forSolved[0] = sSolved.split("\\n+");
		} catch (final NumberFormatException e) {
			e.printStackTrace();
		}

		_Seed = seed[0] == Long.MIN_VALUE ? -1L : seed[0];
		_LoMult = loMult[0] == Integer.MIN_VALUE ? -2 : loMult[0];
		_HiMult = hiMult[0] == Integer.MIN_VALUE ? 8 : hiMult[0];
		_LoNudge = loNudge[0] == Integer.MIN_VALUE ? -3 : loNudge[0];
		_HiNudge = hiNudge[0] == Integer.MIN_VALUE ? 7 : hiNudge[0];
		_ThresholdForFraction = (Double.isFinite(thresholdForFraction[0]) && thresholdForFraction[0] > 0d)
				? thresholdForFraction[0]
				: 1.0e-3;

		_EqutnNamesString = equtnNamesString[0] == null ? "ABCDEFGHIJKLMN" : equtnNamesString[0];
		_VblNamesString = vblNamesString[0] == null ? "xyzwuvpqrstabc" : vblNamesString[0];

		_RemarksForInfeasible = forInfeasible[0];
		_RemarksForSolved = forSolved[0];

		/** Difficulties. */
		final ArrayList<Difficulty> difficultyList = new ArrayList<>();
		final String s0 = (String) _RunProperties.get("GivenDifficulties");
		if (s0 != null) {
			final String s = s0.trim();
			final String[] bigFields = s.split("\\n+");
			if (bigFields != null) {
				final int nFields = bigFields.length;
				for (int k = 0; k < nFields; ++k) {
					final String bigField = bigFields[k];
					final String[] littleFields = bigField.split("\\s+");
					if (littleFields.length == 3) {
						try {
							final int m = Integer.parseInt(littleFields[0]);
							final int ezM = Integer.parseInt(littleFields[1]);
							final boolean singular = Boolean.parseBoolean(littleFields[2]);
							difficultyList.add(new Difficulty(m, ezM, singular, difficultyList.size()));
						} catch (final NumberFormatException e) {
						}
					}
				}
			}
			_UseInitialDifficultyOnly = _TriOnly = false;
		} else {
			final String s1 = ((String) _RunProperties.get("InitialDifficulty"));
			if (s1 != null) {
				final String s = s1.trim();
				final String[] fields = s.split("\\s+");
				if (fields.length == 3) {
					try {
						final int m = Integer.parseInt(fields[0]);
						final int ezM = Integer.parseInt(fields[1]);
						final boolean singular = Boolean.parseBoolean(fields[2]);
						difficultyList.add(new Difficulty(m, ezM, singular));
					} catch (final NumberFormatException e) {
					}
				}
				_UseInitialDifficultyOnly = true;
				_TriOnly = false;
			} else {
				final String s2 = ((String) _RunProperties.get("InitialTri"));
				if (s2 != null) {
					try {
						final int m = Integer.parseInt(s2.trim());
						difficultyList.add(new Difficulty(m, m, /* singular= */false));
					} catch (final NumberFormatException e) {
					}
					_UseInitialDifficultyOnly = false;
					_TriOnly = true;
				} else {
					_UseInitialDifficultyOnly = _TriOnly = true;
					difficultyList.add(new Difficulty(2, 1, /* singular= */false));
				}
			}
		}
		_GivenDifficulties = difficultyList.toArray(new Difficulty[difficultyList.size()]);
		Arrays.sort(_GivenDifficulties);
	}

	public static void main(final String[] args) {
		System.out.printf("\nseed[%d] loMult[%d] hiMult[%d] loNudge[%d] hiNudge[%d]", //
				_Seed, _LoMult, _HiMult, _LoNudge, _HiNudge);
		System.out.printf("\nthresholdForFraction[%f]", _ThresholdForFraction);
		System.out.printf("\nequtnNamesString[%s], vblNamesString[%s]", _EqutnNamesString, _VblNamesString);
		System.out.printf("\ntriOnly[%b], useInitialDifficultyOnly[%b]", _TriOnly, _UseInitialDifficultyOnly);
		System.out.printf("\nRemarksForInfeasible:");
		Arrays.stream(_RemarksForInfeasible)//
				.forEach(System.out::println);
		System.out.printf("\nRemarksForSolved:");
		Arrays.stream(_RemarksForSolved)//
				.forEach(System.out::println);
	}

}
