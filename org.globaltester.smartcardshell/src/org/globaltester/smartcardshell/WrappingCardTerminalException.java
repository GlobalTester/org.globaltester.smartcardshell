package org.globaltester.smartcardshell;

import opencard.core.terminal.CardTerminalException;

public class WrappingCardTerminalException extends CardTerminalException {

	private static final long serialVersionUID = 1L;
	
	public WrappingCardTerminalException(String message, Exception e) {
		initCause(e);
	}
}
