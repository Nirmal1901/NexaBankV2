package com.nexabank.portal.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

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
    void parsesDocumentWithAttributesAndNestedElements() throws Exception {
        Document doc = xmlParserUtil.parseDocument(
                "<statement id=\"S-1\"><account currency=\"USD\">ACC-1001</account></statement>");
        Element root = doc.getDocumentElement();
        assertEquals("statement", root.getNodeName());
        assertEquals("S-1", root.getAttribute("id"));
        NodeList accounts = root.getElementsByTagName("account");
        assertEquals(1, accounts.getLength());
        assertEquals("ACC-1001", accounts.item(0).getTextContent());
        assertEquals("USD", ((Element) accounts.item(0)).getAttribute("currency"));
    }

    @Test
    void parsesDocumentWithXmlDeclarationAndWhitespace() throws Exception {
        Document doc = xmlParserUtil.parseDocument(
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<root>\n  <child>value</child>\n</root>");
        assertEquals("root", doc.getDocumentElement().getNodeName());
        assertEquals("value", doc.getDocumentElement().getElementsByTagName("child").item(0).getTextContent());
    }

    @Test
    void parsesDocumentWithUnicodeText() throws Exception {
        Document doc = xmlParserUtil.parseDocument("<note>paiement reçu ✓</note>");
        assertEquals("paiement reçu ✓", doc.getDocumentElement().getTextContent());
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

    @Test
    void rejectsMalformedXml() {
        assertThrows(Exception.class, () -> xmlParserUtil.parseDocument("<root><unclosed></root>"));
    }
}
