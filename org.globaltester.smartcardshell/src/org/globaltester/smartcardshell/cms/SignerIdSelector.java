package org.globaltester.smartcardshell.cms;

import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.selector.X509CertificateHolderSelector;
import org.bouncycastle.cms.SignerId;
import org.bouncycastle.util.Selector;

/**
 * This class is used as a workaround for the generics warnings caused by using SignerInformation.getSID() directly.
 * It uses the same selector that SignerId uses as base selector and should behave the same minus the warnings.
 */
public class SignerIdSelector implements Selector<X509CertificateHolder> {

	private SignerId sid;
	private X509CertificateHolderSelector selector;
	
	public SignerIdSelector(SignerId sid) {
		this.sid = sid;
		selector = new X509CertificateHolderSelector(sid.getIssuer(), sid.getSerialNumber(), sid.getSubjectKeyIdentifier());
	}
	
	@Override
	public boolean match(X509CertificateHolder holder) {
		return selector.match(holder);
	}

	@Override
	public Object clone() {
		return new SignerIdSelector((SignerId) sid.clone());
	}

}
