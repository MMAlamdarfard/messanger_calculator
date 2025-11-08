package eu.siacs.calculator.xmpp.jingle;

import eu.siacs.calculator.entities.Account;
import im.conversations.android.xmpp.model.stanza.Iq;

public interface OnJinglePacketReceived {
	void onJinglePacketReceived(Account account, Iq packet);
}
