package eu.siacs.calculator.xmpp;

import eu.siacs.calculator.crypto.axolotl.AxolotlService;

public interface OnKeyStatusUpdated {
	void onKeyStatusUpdated(AxolotlService.FetchStatus report);
}
