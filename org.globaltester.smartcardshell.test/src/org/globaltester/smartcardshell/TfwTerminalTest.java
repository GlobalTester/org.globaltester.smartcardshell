package org.globaltester.smartcardshell;

import static org.junit.Assert.fail;

import java.net.ServerSocket;
import java.net.Socket;

import org.globaltester.smartcardshell.ocf.terminal.TFWSocketCardTerminal;
import org.junit.Test;

import de.cardcontact.tlv.HexString;

/**
 * 
 * @author mbo
 * 
 */
public class TfwTerminalTest {

	byte OCTET_STRING_TAG = 4;
	byte TAG=81;
	
	@Test
	public void terminalsAvailable() throws Exception {
		
		
		try (ServerSocket tfwServer = new ServerSocket(0)) {
			Object sync = new Object();
			Thread server = new Thread(new Runnable() {
				
				@Override
				public void run() {
					try {
						Socket socket = tfwServer.accept();
						while (true) {
							socket.getOutputStream().write(new byte [] { TAG, /* length */ 2, 1, 2});
							synchronized (sync) {
								sync.wait();	
							}
						}
					} catch (Exception e) {
						fail("Exception in mock server " + e.getMessage());
					}
				}
			});
			server.start();
			
			TFWSocketCardTerminal t = new TFWSocketCardTerminal("TFW", "Socket", tfwServer.getLocalPort() + "", "localhost");
			
			if (t.isCardPresent(0)) {
				t.open();
				t.connectToCard(0);
				synchronized (sync) {
					sync.notify();
				}
				t.sendMessage(0, 2, HexString.parseHexString("810102"));
				synchronized (sync) {
					sync.notify();
				}
				t.sendMessage(0, 2, HexString.parseHexString("810101820111830100"));
				synchronized (sync) {
					sync.notify();
				}
				t.sendMessage(0, 2, HexString.parseHexString("810108820111830100"));

				t.close();
			}
			server.interrupt();
			server.join();
		}
	}

}
