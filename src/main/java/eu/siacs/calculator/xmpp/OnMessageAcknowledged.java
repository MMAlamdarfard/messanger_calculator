package eu.siacs.calculator.xmpp;

import eu.siacs.calculator.entities.Account;

public interface OnMessageAcknowledged {
    boolean onMessageAcknowledged(Account account, Jid to, String id);
}
