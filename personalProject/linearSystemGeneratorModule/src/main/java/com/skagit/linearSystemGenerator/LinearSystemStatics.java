package com.skagit.linearSystemGenerator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Properties;
import java.util.Random;

import com.skagit.advMath.mitLinearAlgebra.PaqLu;
import com.skagit.advMath.mitLinearAlgebra.RandomMatrixBuilder;
import com.skagit.utils.CombinatoricTools;
import com.skagit.utils.MyFraction;
import com.skagit.utils.NumericalRoutines;
import com.skagit.utils.PermutationTools;
import com.skagit.utils.ResourcesLister;
import com.skagit.utils.StaticUtilities;

class LinearSystemStatics {
	final static String _PropertiesFileName;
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

	static {
		final Class<?> clazz = StaticUtilities.getMyClass();
		final Package pckg = clazz.getPackage();
		_RunProperties = new Properties();
		final String propertiesFileName = System.getProperty("PropertiesFile");
		if (propertiesFileName.toLowerCase().endsWith(".properties")) {
			_PropertiesFileName = propertiesFileName;
		} else {
			_PropertiesFileName = propertiesFileName + ".properties";
		}
		final ResourcesLister.Resource[] rsrcs = ResourcesLister.getRsrcs(pckg, _PropertiesFileName);
		Arrays.stream(rsrcs).forEach(rsrc -> System.out.println(rsrc.getString()));
		if (rsrcs.length != 1) {
			System.exit(30);
		}
		final ResourcesLister.Resource rsrc = rsrcs[0];
		try (InputStream is = clazz.getResourceAsStream(rsrc._stringToUse);
				BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
			_RunProperties.load(reader);
		} catch (final IOException e) {
			e.printStackTrace();
		}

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
		Arrays.stream(_GivenDifficulties).forEach(d -> System.out.println(d.getString()));
		System.exit(28);
	}

	static String getNominalEqutnName(final int m, final int i) {
		return getNominalName(_EqutnNamesString, m, i);
	}

	static String getNominalVblName(final int n, final int j) {
		return getNominalName(_VblNamesString, n, j);
	}

	static String[] getNominalEqutnNames(final int m) {
		final String[] equtnNames = new String[m];
		for (int i = 0; i < m; ++i) {
			equtnNames[i] = getNominalEqutnName(m, i);
		}
		return equtnNames;
	}

	static String[] getNominalVblNames(final int n) {
		final String[] vblNames = new String[n];
		for (int j = 0; j < n; ++j) {
			vblNames[j] = getNominalVblName(n, j);
		}
		return vblNames;
	}

	static String getNominalName(final String names, final int m, final int i) {
		/** It is assumed that i < m. */
		final int nAtoms = names.length();
		if (m <= nAtoms) {
			return String.valueOf(names.charAt(i));
		}
		final int k0 = i / nAtoms;
		final int k1 = i % nAtoms;
		return String.valueOf(names.charAt(k0)) + String.valueOf(names.charAt(k1));
	}

	static double[][] toDouble(final MyFraction[][] a) {
		final int m = a.length;
		final double[][] d = new double[m][];
		for (int i = 0; i < m; ++i) {
			d[i] = toDouble(a[i]);
		}
		return d;
	}

	static double[] toDouble(final MyFraction[] a) {
		final int n = a.length;
		final double[] d = new double[n];
		for (int j = 0; j < n; ++j) {
			d[j] = a[j].toDouble();
		}
		return d;
	}

	public static MyFraction[][] toFractions(final double[][] d) {
		final int m = d.length;
		final MyFraction[][] a = new MyFraction[m][];
		for (int i = 0; i < m; ++i) {
			a[i] = toFractions(d[i]);
		}
		return a;
	}

	public static MyFraction[] toFractions(final double[] d) {
		final int n = d.length;
		final MyFraction[] a = new MyFraction[n];
		for (int j = 0; j < n; ++j) {
			a[j] = new MyFraction(d[j], _ThresholdForFraction);
		}
		return a;
	}

	public static double[][] generateLinearSystemDbl(final RandomMatrixBuilder rmb, final Difficulty difficulty) {
		final int m = difficulty._m;
		final Random r = rmb.getRng();
		final double[][] coefs;
		if (difficulty._singular) {
			final boolean extraClmn = m == 1 ? true : r.nextBoolean();
			if (extraClmn) {
				final int[] indClmns = CombinatoricTools.getInitial(m);
				coefs = rmb.buildMatrix(m, m + 1, indClmns, /* upperTriangular= */false);
			} else {
				final int[] indClmns = CombinatoricTools.getInitial(m - 1);
				coefs = rmb.buildMatrix(m, m, indClmns, /* upperTriangular= */false);
			}
		} else {
			final int ezM = difficulty._ezM;
			if (ezM == 0) {
				final int[] indClmns = CombinatoricTools.getInitial(m);
				coefs = rmb.buildMatrix(m, m, indClmns, /* upperTriangular= */false);
			} else {
				/**
				 * <pre>
				 * There are 4 parts to the matrix.
				 * 1. Top left square and non-singular,
				 * 2. Bottom right, square and upper triangular,
				 * 3. Bottom left: All 0
				 * 4. Top right: Arbitrary
				 * </pre>
				 */
				final int mTopLeft = m - ezM;
				final double[][] topLeft;
				final double[][] topRight;
				if (mTopLeft == 0) {
					topLeft = topRight = null;
				} else {
					final int[] topLeftIndClmns = CombinatoricTools.getInitial(mTopLeft);
					topLeft = rmb.buildMatrix(mTopLeft, mTopLeft, topLeftIndClmns, /* upperTriangular= */false);
					if (ezM > 0) {
						topRight = new double[mTopLeft][];
						for (int i = 0; i < mTopLeft; ++i) {
							topRight[i] = new double[ezM];
							for (int j = 0; j < ezM; ++j) {
								topRight[i][j] = rmb.nextInt();
							}
						}
					} else {
						topRight = null;
					}
				}
				final double[][] bottomRight;
				if (ezM == 0) {
					bottomRight = null;
				} else {
					final int[] bottomRightIndClmns = CombinatoricTools.getInitial(ezM);
					bottomRight = rmb.buildMatrix(ezM, ezM, bottomRightIndClmns, /* upperTriangular= */true);
				}
				coefs = new double[m][];
				for (int i = 0; i < m; ++i) {
					coefs[i] = new double[m];
					for (int j = 0; j < m; ++j) {
						if (i < mTopLeft && j < mTopLeft) {
							coefs[i][j] = topLeft[i][j];
						} else if (i >= mTopLeft && j >= mTopLeft) {
							coefs[i][j] = bottomRight[i - mTopLeft][j - mTopLeft];
						} else if (i >= mTopLeft && j < mTopLeft) {
							coefs[i][j] = 0d;
						} else {
							coefs[i][j] = topRight[i][j - mTopLeft];
						}
					}
				}
			}
		}
		/**
		 * If it is easy enough, permute rows and columns to make it at least look
		 * difficult.
		 */
		if (difficulty._ezM >= difficulty._m - 1) {
			final int n = coefs[0].length;
			final int[] rowPerm = PermutationTools.randomPermutation(m, r);
			final int[] columnPerm = PermutationTools.randomPermutation(n, r);
			final double[][] permedCoefs = new double[m][];
			for (int i = 0; i < m; ++i) {
				permedCoefs[i] = new double[n];
				for (int j = 0; j < n; ++j) {
					permedCoefs[i][j] = coefs[rowPerm[i]][columnPerm[j]];
				}
			}
			return permedCoefs;
		}
		return coefs;
	}

	static Difficulty getHarder(final LinearSystem linearSystem, final Difficulty origDifficulty) {
		if (_GivenDifficulties.length == 1) {
			return oldGetHarder(linearSystem, origDifficulty);
		}
		final int nDifficulties = _GivenDifficulties.length;
		final int glbIdx = CombinatoricTools.getGlbIndex(_GivenDifficulties, origDifficulty);
		for (int k = glbIdx; k < nDifficulties; ++k) {
			final Difficulty difficulty = _GivenDifficulties[k];
			if (difficulty.compareTo(origDifficulty) > 0) {
				return difficulty;
			}
		}
		return null;
	}

	static Difficulty getEasier(final LinearSystem linearSystem, final Difficulty origDifficulty) {
		if (_GivenDifficulties.length == 1) {
			return oldGetEasier(linearSystem, origDifficulty);
		}
		final int glbIdx = CombinatoricTools.getGlbIndex(_GivenDifficulties, origDifficulty);
		for (int k = glbIdx; k >= 0; --k) {
			final Difficulty difficulty = _GivenDifficulties[k];
			if (difficulty.compareTo(origDifficulty) < 0) {
				return difficulty;
			}
		}
		return origDifficulty;
	}

	static Difficulty oldGetHarder(final LinearSystem linearSystem, final Difficulty difficulty) {
		final int m = difficulty._m, ezM = difficulty._ezM;
		if (_TriOnly) {
			final int newM = Math.min(8, m + 1);
			return new Difficulty(newM, newM, /* singular= */false);
		}
		if (ezM > 0) {
			return new Difficulty(m, ezM - 1, /* singular= */false);
		}
		final boolean singular = difficulty._singular;
		if (!singular) {
			return new Difficulty(m, 0, /* singular= */true);
		}
		/** _ezM=0 and singular. Go to next m. */
		final int newM = Math.min(8, m + 1);
		return new Difficulty(newM, newM, /* singular= */false);
	}

	static Difficulty oldGetEasier(final LinearSystem linearSystem, final Difficulty difficulty) {
		final int m = difficulty._m, ezM = difficulty._ezM;
		if (_TriOnly) {
			final int newM = Math.max(m - 1, 1);
			return new Difficulty(newM, newM, /* singular= */false);
		}
		final boolean singular = difficulty._singular;
		if (singular) {
			return new Difficulty(m, 0, /* singular= */false);
		}
		if (ezM < m - 1) {
			return new Difficulty(m, ezM + 1, /* singular= */false);
		}
		/** We're as easy as we can get with _m. Back off to previous _m if possible. */
		if (m > 1) {
			return new Difficulty(m - 1, 0, /* singular= */true);
		}
		return new Difficulty(1, 1, /* singular= */false);
	}

	public static void main(final String[] args) {
		final long seed = LinearSystemStatics._Seed;
		final int loMult = LinearSystemStatics._LoMult;
		final int hiMult = LinearSystemStatics._HiMult;
		final int loNudge = LinearSystemStatics._LoNudge;
		final int hiNudge = LinearSystemStatics._HiNudge;
		final RandomMatrixBuilder rmb = new RandomMatrixBuilder(seed, loMult, hiMult, loNudge, hiNudge);
		final Difficulty difficulty = new Difficulty(7, 4, false);
		final double[][] coefs = generateLinearSystemDbl(rmb, difficulty);
		final PaqLu paqLu = new PaqLu(coefs);
		System.out.println(NumericalRoutines.getString(coefs));
		System.out.println(paqLu.getString());
	}

}
