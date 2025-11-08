package eu.siacs.calculator.xmpp;

import eu.siacs.calculator.entities.Account;

public interface OnStatusChanged {
	void onStatusChanged(Account account);
}
