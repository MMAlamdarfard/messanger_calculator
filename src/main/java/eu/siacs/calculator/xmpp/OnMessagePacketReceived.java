package eu.siacs.calculator.xmpp;

import im.conversations.android.xmpp.model.stanza.Message;

public interface OnMessagePacketReceived {
	void onMessagePacketReceived(Message packet);
}
