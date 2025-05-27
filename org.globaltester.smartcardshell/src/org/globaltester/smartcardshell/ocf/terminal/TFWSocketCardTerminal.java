package org.globaltester.smartcardshell.ocf.terminal;

import java.io.IOException;
import java.net.SocketException;

import org.bouncycastle.asn1.ASN1InputStream;
import org.bouncycastle.asn1.ASN1OutputStream;
import org.bouncycastle.asn1.DEROctetString;
import org.bouncycastle.asn1.DERTaggedObject;
import org.bouncycastle.asn1.DLTaggedObject;
import org.globaltester.logging.BasicLogger;
import org.globaltester.logging.tags.LogLevel;
import org.globaltester.smartcardshell.WrappingCardTerminalException;

import opencard.core.terminal.CardID;
import opencard.core.terminal.CardTerminalException;
import opencard.core.terminal.CommandAPDU;

public class TFWSocketCardTerminal extends SocketCardTerminal {

	ASN1InputStream in;
	ASN1OutputStream out;
	
	public TFWSocketCardTerminal(String name, String type, String device, String hostname) {
		super(name, type, device, hostname);
	}

	@Override
	protected byte[] exchange(int slotID, CommandAPDU apdu) throws CardTerminalException {
		return sendMessage(slotID, 0, apdu.getBytes());
	}

	public byte[] sendMessage(int slotID, int tag, byte[] bytes) throws CardTerminalException {
		log.flush();
		if (slotID != 0) {
			throw new CardTerminalException("Unknown slot");
		}
		if (socket == null) {
			throw new CardTerminalException("Not connected");
		}

		try {
			if (in == null)
				in = new ASN1InputStream(socket.getInputStream());
			if (out == null)
				out = ASN1OutputStream.create(socket.getOutputStream());
			
			out.writeObject(new DERTaggedObject(false, 64, tag, new DEROctetString(bytes)));
			out.flush();

			var primitive = in.readObject();
			var dlTagged = (DLTaggedObject) primitive;
			return ((DEROctetString)dlTagged.getBaseObject()).getOctets();
		} catch (IOException e) {
			BasicLogger.logException(getClass(), "Failed to send or receive message", e, LogLevel.ERROR);
			e.printStackTrace(log);
			log.flush();
			throw new WrappingCardTerminalException("Could not open connection or connection reset", e);
		}
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see opencard.core.terminal.CardTerminal#isCardPresent(int)
	 */
	@Override
	public boolean isCardPresent(int slotID) throws CardTerminalException {
		if (socket == null || socket.isClosed()) {
			return openSocket();
		}
		return true;
	}

	/**
	 * @param slotID
	 * @return
	 * @throws CardTerminalException
	 * @throws SocketException
	 */
	@Override
	public byte[] connectToCard(int slotID) throws CardTerminalException, SocketException {
		final byte[] atr = new byte[] { 0x3b, (byte) 0x90, (byte) 0x94, 0x00, (byte) 0x92, 0x02, 0x75, (byte) 0x93,
				0x11, 0x00, 0x01, 0x02, 0x02, 0x10 };

		if (socket != null && socket.isConnected()) {
			return atr;
		}

		if (openSocket()) {
			return atr;
		} else {
			return null;
		}
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see opencard.core.terminal.CardTerminal#close()
	 */
	@Override
	public void close() throws CardTerminalException {
		closeSocket();
		try {
			if (in != null)
				in.close();
		} catch (IOException e) {
			BasicLogger.logException(getClass(), e);
			e.printStackTrace(log);
			log.flush();
		}
		try {
			if (out != null)
				out.close();
		} catch (IOException e) {
			BasicLogger.logException(getClass(), e);
			e.printStackTrace(log);
			log.flush();
		}
		log.close();
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see opencard.core.terminal.CardTerminal#internalReset(int, int)
	 */
	@Override
	protected CardID internalReset(int slotID, int ms) throws CardTerminalException {
		close();
		try {
			connectToCard(slotID);
		} catch (SocketException e) {
			throw new CardTerminalException(e.getLocalizedMessage());
		}
		return this.getCardID(slotID);
	}

}
