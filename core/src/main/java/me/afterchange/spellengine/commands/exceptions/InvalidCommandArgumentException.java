package me.afterchange.spellengine.commands.exceptions;

public class InvalidCommandArgumentException extends RuntimeException {

	public InvalidCommandArgumentException(String message) {
		super(message);
	}

	public InvalidCommandArgumentException(String message, Throwable cause) {
		super(message, cause);
	}

}
