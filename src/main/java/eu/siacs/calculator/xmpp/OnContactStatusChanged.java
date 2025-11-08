package eu.siacs.calculator.xmpp;

import eu.siacs.calculator.entities.Contact;

public interface OnContactStatusChanged {
	void onContactStatusChanged(final Contact contact, final boolean online);
}
