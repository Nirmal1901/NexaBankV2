package com.nexabank.portal.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

class XmlParserUtilTest {

    private final XmlParserUtil xmlParserUtil = new XmlParserUtil();

    @Test
    void parsesAPlainDocument() throws Exception {
        Document doc = xmlParserUtil.parseDocument("<root/>");
        assertNotNull(doc);
        assertEquals("root", doc.getDocumentElement().getNodeName());
    }

    @Test
    void parsesDocumentWithChildElementsAndText() throws Exception {
        Document doc = xmlParserUtil.parseDocument(
                "<statement><account>ACC-1001</account><amount>100.00</amount></statement>");
        assertEquals("statement", doc.getDocumentElement().getNodeName());
        assertEquals(2, doc.getDocumentElement().getChildNodes().getLength());
    }

    @Test
    void rejectsDoctypeWithExternalEntity() {
        String payload = "<!DOCTYPE foo [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]><root>&xxe;</root>";
        assertThrows(Exception.class, () -> xmlParserUtil.parseDocument(payload));
    }

    @Test
    void rejectsDoctypeDeclaration() {
        assertThrows(Exception.class,
                () -> xmlParserUtil.parseDocument("<!DOCTYPE root><root/>"));
    }
}
