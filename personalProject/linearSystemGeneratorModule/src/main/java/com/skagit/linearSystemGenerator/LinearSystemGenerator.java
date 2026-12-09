package com.skagit.linearSystemGenerator;

import java.util.Random;
import java.util.Scanner;

import com.skagit.advMath.mitLinearAlgebra.RandomMatrixBuilder;
import com.skagit.utils.MyFraction;

/**
 * To Work on: try getResourceAsStream once we know the relative path from the
 * call to getResources().
 */
public class LinearSystemGenerator {

	final int _loMult;
	final int _hiMult;
	final int _loNudge;
	final int _hiNudge;
	final RandomMatrixBuilder _rmb;
	Scanner _sysInScanner;
	LinearSystem _linearSystem;

	public LinearSystemGenerator(final long seed, final int loMult, final int hiMult, final int loNudge,
			final int hiNudge, final Scanner sysInScanner) {
		_loNudge = loNudge;
		_hiNudge = hiNudge;
		_loMult = loMult;
		_hiMult = hiMult;
		_rmb = new RandomMatrixBuilder(seed, loMult, hiMult, loNudge, hiNudge);
		_sysInScanner = sysInScanner;
		_linearSystem = null;
	}

	public void mainLoop() {
		_linearSystem = getNextLinearSystem(/* giveUp= */false);
		boolean askForHelp = true;
		boolean giveUp = false;
		boolean quit = false;
		for (;;) {
			if (quit) {
				System.out.printf("\nExiting Program.\n");
				return;
			}
			final Random r = _rmb.getRng();
			if (giveUp || _linearSystem.isSolved()) {
				System.out.printf("\nAnswers:");
				final MyFraction[] answer = _linearSystem.completeASolution();
				final int n = answer.length;
				for (int j = 0; j < n; ++j) {
					System.out.printf("\n%s = %s", _linearSystem.getVblName(j),
							answer[j].getString(/* printFloat= */false));
				}
				System.out.printf("\n\n\n%s\n", selectRemark(r, giveUp));
				_linearSystem = getNextLinearSystem(giveUp);
				askForHelp = true;
				giveUp = false;
			}
			if (askForHelp) {
				final String helpString = _linearSystem.getHelpString();
				if (helpString != null && helpString.length() > 0) {
					System.out.printf("%s\n", helpString);
				}
				askForHelp = false;
			}
			System.out.printf("\n%s\n", _linearSystem.getString());
			final String line = _sysInScanner.nextLine();
			final Command command = new Command(_linearSystem, line);
			if (command._commandType == null) {
				System.err.printf(">>>\"%s\"<<< has bad syntax.\n", line);
				askForHelp = true;
				continue;
			}
			if (command != null) {
				final CommandType commandType = command._commandType;
				switch (commandType) {
				case ADD:
				case SUBTRACT:
					_linearSystem.doAddOrSubtract(command);
					break;
				case ZERO:
					/** Use A to Zero out x in B", "A x :: B */
					if (!_linearSystem.doZeroOut(command)) {
						final int iA = command._equtn0Idx;
						final String equtnAName = _linearSystem.getEqutnName(iA);
						final int j = command._vbl0Idx;
						final String vblName = _linearSystem.getVblName(j);
						System.err.printf("""
								>>>
								Cannot use %s to zero out %s in any equtn.
								The multiplier of %s in %s is 0.0 and this
								would lead to a divide by zero.
								<<<
								""", //
								equtnAName, vblName, vblName, equtnAName);
					}
					break;
				case MULTIPLY:
				case DIVIDE:
					_linearSystem.doMultiplyOrDivide(command);
					break;
				case SWITCH_EQUTNS:
					_linearSystem.doSwitchEqutns(command);
					break;
				case SWITCH_VBLS:
					_linearSystem.doSwitchVbls(command);
					break;
				case SET:
				case UNSET:
					_linearSystem.doSetOrUnset(command);
					break;
				case TELL:
					_linearSystem.doTell(command);
					break;
				case GIVE_UP:
					giveUp = true;
					break;
				case HELP:
					askForHelp = true;
					break;
				case QUIT:
					quit = true;
					break;
				}
			}
		}
	}

	private LinearSystem getNextLinearSystem(final boolean giveUp) {
		final Difficulty difficulty;
		if (_linearSystem == null) {
			difficulty = LinearSystemStatics._GivenDifficulties[0];
		} else {
			difficulty = _linearSystem.getEasier(giveUp) ? //
					LinearSystemStatics.getEasier(_linearSystem, _linearSystem._difficulty) : //
					LinearSystemStatics.getHarder(_linearSystem, _linearSystem._difficulty);
		}
		final Random r = _rmb.getRng();
		final double[][] coefsDbl = LinearSystemStatics.generateLinearSystemDbl(_rmb, difficulty);
		final int m = coefsDbl.length, n = coefsDbl[0].length;
		final double[] values = new double[n];
		final long lo = -((long) _loMult * _loMult) - Math.abs(_loNudge);
		final long hi = ((long) _hiMult * _hiMult) + Math.abs(_hiNudge) + 1L;
		for (int j = 0; j < n; ++j) {
			values[j] = lo + r.nextLong(hi - lo);
		}
		final double[] rhsDbl = new double[m];
		for (int i = 0; i < m; ++i) {
			rhsDbl[i] = 0d;
			for (int j = 0; j < n; ++j) {
				rhsDbl[i] += coefsDbl[i][j] * values[j];
			}
		}
		return new LinearSystem(coefsDbl, rhsDbl, difficulty);
	}

	private String selectRemark(final Random r, final boolean giveUp) {
		final boolean positive = !giveUp && !_linearSystem._haveSeenDoTell && !_linearSystem._haveSeenInfeasible;
		if (positive) {
			return LinearSystemStatics._RemarksForSolved[r.nextInt(LinearSystemStatics._RemarksForSolved.length)];
		}
		return LinearSystemStatics._RemarksForInfeasible[r.nextInt(LinearSystemStatics._RemarksForInfeasible.length)];
	}

	public static void main(final String[] args) {
		try (Scanner sysInScanner = new Scanner(System.in)) {
			final long seed = LinearSystemStatics._Seed;
			final int loMult = LinearSystemStatics._LoMult;
			final int hiMult = LinearSystemStatics._HiMult;
			final int loNudge = LinearSystemStatics._LoNudge;
			final int hiNudge = LinearSystemStatics._HiNudge;
			final LinearSystemGenerator linearSystemGenerator = new LinearSystemGenerator(seed, loMult, hiMult, loNudge,
					hiNudge, sysInScanner);
			linearSystemGenerator.mainLoop();
		} catch (final Exception e) {
			e.printStackTrace();
		}
	}
}
