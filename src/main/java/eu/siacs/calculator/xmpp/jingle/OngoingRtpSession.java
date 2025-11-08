package eu.siacs.calculator.xmpp.jingle;

import eu.siacs.calculator.entities.Account;
import eu.siacs.calculator.services.CallIntegration;
import eu.siacs.calculator.xmpp.Jid;

import java.util.Set;

public interface OngoingRtpSession {
    Account getAccount();

    Jid getWith();

    String getSessionId();

    CallIntegration getCallIntegration();

    Set<Media> getMedia();
}
