package eu.siacs.calculator.xmpp.jingle;

public interface OnTransportConnected {
	void failed();

	void established();
}
