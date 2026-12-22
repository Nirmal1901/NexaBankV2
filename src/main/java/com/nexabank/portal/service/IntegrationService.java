package com.nexabank.portal.service;

import com.nexabank.portal.util.DiagnosticsUtil;
import com.nexabank.portal.util.NetworkClientUtil;
import com.nexabank.portal.util.SerializationUtil;
import com.nexabank.portal.util.XmlParserUtil;
import org.w3c.dom.Document;

public class IntegrationService {
    private final XmlParserUtil xmlParserUtil;
    private final SerializationUtil serializationUtil;
    private final DiagnosticsUtil diagnosticsUtil;
    private final NetworkClientUtil networkClientUtil;

    public IntegrationService(XmlParserUtil xmlParserUtil,
                              SerializationUtil serializationUtil,
                              DiagnosticsUtil diagnosticsUtil,
                              NetworkClientUtil networkClientUtil) {
        this.xmlParserUtil = xmlParserUtil;
        this.serializationUtil = serializationUtil;
        this.diagnosticsUtil = diagnosticsUtil;
        this.networkClientUtil = networkClientUtil;
    }

    public String importStatementXml(String xmlPayload) throws Exception {
        Document doc = xmlParserUtil.parseDocument(xmlPayload);
        return doc.getDocumentElement().getNodeName();
    }

    public Object restoreCachedState(String encodedState) throws Exception {
        return serializationUtil.restoreSessionPayload(encodedState);
    }

    public String pingPartner(String partnerHost) throws Exception {
        return diagnosticsUtil.checkHostStatus(partnerHost);
    }

    public String fetchPartnerFeed(String feedUrl) throws Exception {
        return networkClientUtil.fetchRemoteResource(feedUrl);
    }
}
