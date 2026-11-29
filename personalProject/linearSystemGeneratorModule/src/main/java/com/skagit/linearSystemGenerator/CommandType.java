package com.skagit.linearSystemGenerator;

import java.util.EnumSet;

public enum CommandType {
	ADD(Operator.ADD, "Replace B by B + 2A", "B += 2A"), //
	SUBTRACT(Operator.SUBTRACT, "Replace B by B - 2A", "B -= 2A"), //
	ZERO(Operator.ZERO, "Use A to Zero out x in B", "A x :: B"), //
	MULTIPLY(Operator.MULTIPLY, "Replace A by 2A", "A *= 2"), //
	DIVIDE(Operator.DIVIDE, "Replace A by A/2", "A /= 2"), //
	SWITCH_EQUTNS(Operator.SWITCH, "Switch Equtns A and B", "A <-> B"), //
	SWITCH_VBLS(Operator.SWITCH, "Switch vbls x and vbl y", "x <-> y"), //
	SET(Operator.SET, "Set x to 7", "x = 7"), //
	UNSET(Operator.SET, "Unset x", "x ="), //
	TELL(Operator.SET, "Tell me what x is", "x =?"), //
	GIVE_UP(null, "Give up", "Give up"), //
	QUIT(null, "Quit", "Quit"), //
	HELP(null, "Help", "Help");//

	final public Operator _operator;
	final public String _englishExample, _commandExample;

	final public static CommandType[] _CommandTypes = values();

	final public static EnumSet<CommandType> _None = EnumSet.noneOf(CommandType.class);

	final public static EnumSet<CommandType> _StandardCommandTypes = EnumSet.of(//
			ADD, //
			SUBTRACT, //
			MULTIPLY, //
			DIVIDE, //
			SET, //
			UNSET, //
			TELL, //
			// ZERO, //
			SWITCH_EQUTNS, //
			SWITCH_VBLS, //
			GIVE_UP, //
			QUIT, //
			HELP);

	CommandType(final Operator operator, final String englishExample, final String commandExample) {
		_operator = operator;
		_englishExample = englishExample;
		_commandExample = commandExample;
	}
}
