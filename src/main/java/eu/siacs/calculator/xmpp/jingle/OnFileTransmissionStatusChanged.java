package eu.siacs.calculator.xmpp.jingle;

import eu.siacs.calculator.entities.DownloadableFile;

public interface OnFileTransmissionStatusChanged {
	void onFileTransmitted(DownloadableFile file);

	void onFileTransferAborted();
}
