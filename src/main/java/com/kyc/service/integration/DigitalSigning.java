package com.kyc.service.integration;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.security.PublicKey;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.util.Iterator;

public class DigitalSigning {

    public static Certificate getCertificateFromPublicKey(byte[] data) throws CertificateException {
        Certificate certificate = null;
        InputStream is = null;
//        is = new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8));
        is = new ByteArrayInputStream(data);
        CertificateFactory cf = CertificateFactory.getInstance("X509");
        certificate = cf.generateCertificate(is);
        return certificate;
    }

    public static boolean validateXmlSignature(String signedXml, PublicKey publicKey) {
        boolean verificationResult = false;
        DocumentBuilderFactory dbf = newDocumentBuilderFactory();
        try {
            assert dbf != null;
            Document signedDocument = dbf.newDocumentBuilder().parse(new InputSource(new StringReader(signedXml)));
            NodeList nl = signedDocument.getElementsByTagNameNS(XMLSignature.XMLNS, "Signature");
            if (nl.getLength() == 0) {
                throw new IllegalArgumentException("Cannot find Signature element");
            }
            XMLSignatureFactory fac = XMLSignatureFactory.getInstance("DOM");
            if (publicKey != null) {
                nl.item(0);
            }
//            Certificate resultKey = getCertificateFromPublicKey(String.valueOf(publicKey));
//            PublicKey publicKeyCer = resultKey.getPublicKey();
            assert publicKey != null;
            DOMValidateContext valContext = new DOMValidateContext(publicKey, nl.item(0));
            XMLSignature signature = fac.unmarshalXMLSignature(valContext);
            verificationResult = signature.validate(valContext);
            if (verificationResult) {
            } else {
                boolean sv = signature.getSignatureValue().validate(valContext);
                Iterator<Reference> i = signature.getSignedInfo().getReferences().iterator();
                for (int j = 0; i.hasNext(); j++) {
                    boolean refValid = i.next().validate(valContext);
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return verificationResult;
    }

    public static DocumentBuilderFactory newDocumentBuilderFactory() {
        try {
            Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            return dbf;
        } catch (Exception ex) {
//            errorStackTrace("Utilities_esignExternal_class", ex);
            return null;
        }
    }

}
