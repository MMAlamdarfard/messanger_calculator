package eu.siacs.calculator.services;

import android.util.Log;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailabilityLight;
import com.google.firebase.messaging.FirebaseMessaging;

import eu.siacs.calculator.Config;

import eu.siacs.calculator.R;
import eu.siacs.calculator.entities.Account;
import eu.siacs.calculator.utils.PhoneHelper;
import eu.siacs.calculator.xml.Element;
import eu.siacs.calculator.xml.Namespace;
import eu.siacs.calculator.xmpp.Jid;
import eu.siacs.calculator.xmpp.XmppConnection;
import eu.siacs.calculator.xmpp.forms.Data;

import im.conversations.android.xmpp.model.stanza.Iq;

public class PushManagementService {

    protected final XmppConnectionService mXmppConnectionService;

    PushManagementService(XmppConnectionService service) {
        this.mXmppConnectionService = service;
    }

    private static Data findResponseData(Iq response) {
        final Element command = response.findChild("command", Namespace.COMMANDS);
        final Element x = command == null ? null : command.findChild("x", Namespace.DATA);
        return x == null ? null : Data.parse(x);
    }

    private Jid getAppServer() {
        return Jid.of(mXmppConnectionService.getString(R.string.app_server));
    }

    public void registerPushTokenOnServer(final Account account) {
        Log.d(Config.LOGTAG, account.getJid().asBareJid() + ": has push support");
        retrieveFcmInstanceToken(
                token -> {
                    final String androidId = PhoneHelper.getAndroidId(mXmppConnectionService);
                    final var packet =
                            mXmppConnectionService
                                    .getIqGenerator()
                                    .pushTokenToAppServer(getAppServer(), token, androidId);
                    mXmppConnectionService.sendIqPacket(
                            account,
                            packet,
                            (response) -> {
                                final Data data = findResponseData(response);
                                if (response.getType() == Iq.Type.RESULT && data != null) {
                                    final Jid jid;
                                    try {
                                        jid = Jid.ofEscaped(data.getValue("jid"));
                                    } catch (final IllegalArgumentException e) {
                                        Log.d(
                                                Config.LOGTAG,
                                                account.getJid().asBareJid()
                                                        + ": failed to enable push. invalid jid");
                                        return;
                                    }
                                    final String node = data.getValue("node");
                                    final String secret = data.getValue("secret");
                                    if (node != null && secret != null) {
                                        enablePushOnServer(account, jid, node, secret);
                                    }
                                } else {
                                    Log.d(
                                            Config.LOGTAG,
                                            account.getJid().asBareJid()
                                                    + ": failed to enable push. invalid response from app server "
                                                    + response);
                                }
                            });
                });
    }

    private void enablePushOnServer(
            final Account account, final Jid appServer, final String node, final String secret) {
        final Iq enable =
                mXmppConnectionService.getIqGenerator().enablePush(appServer, node, secret);
        mXmppConnectionService.sendIqPacket(
                account,
                enable,
                (p) -> {
                    if (p.getType() == Iq.Type.RESULT) {
                        Log.d(
                                Config.LOGTAG,
                                account.getJid().asBareJid()
                                        + ": successfully enabled push on server");
                    } else if (p.getType() == Iq.Type.ERROR) {
                        Log.d(
                                Config.LOGTAG,
                                account.getJid().asBareJid() + ": enabling push on server failed");
                    }
                });
    }

    private void retrieveFcmInstanceToken(
            final OnGcmInstanceTokenRetrieved instanceTokenRetrieved) {
        final FirebaseMessaging firebaseMessaging;
        try {
            firebaseMessaging = FirebaseMessaging.getInstance();
        } catch (IllegalStateException e) {
            Log.d(Config.LOGTAG, "unable to get firebase instance token ", e);
            return;
        }
        firebaseMessaging
                .getToken()
                .addOnCompleteListener(
                        task -> {
                            if (!task.isSuccessful()) {
                                Log.d(
                                        Config.LOGTAG,
                                        "unable to get Firebase instance token",
                                        task.getException());
                            }
                            final String result;
                            try {
                                result = task.getResult();
                            } catch (Exception e) {
                                Log.d(
                                        Config.LOGTAG,
                                        "unable to get Firebase instance token due to bug in library ",
                                        e);
                                return;
                            }
                            if (result != null) {
                                instanceTokenRetrieved.onGcmInstanceTokenRetrieved(result);
                            }
                        });
    }

    public boolean available(final Account account) {
        final XmppConnection connection = account.getXmppConnection();
        return connection != null
                && connection.getFeatures().sm()
                && connection.getFeatures().push()
                && playServicesAvailable();
    }

    private boolean playServicesAvailable() {
        return GoogleApiAvailabilityLight.getInstance()
                        .isGooglePlayServicesAvailable(mXmppConnectionService)
                == ConnectionResult.SUCCESS;
    }

    public boolean isStub() {
        return false;
    }

    interface OnGcmInstanceTokenRetrieved {
        void onGcmInstanceTokenRetrieved(String token);
    }
}
