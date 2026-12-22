package com.nexabank.portal.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

/**
 * The JSP views are not compiled by the unit-test classpath, so these tests assert the
 * escaping/redirect contract of the rendered templates directly from source.
 */
class JspViewContractTest {

    private static final Path APPLY_JSP = Paths.get("src/main/webapp/bank/apply.jsp");
    private static final Path CUSTOMIZE_JSP = Paths.get("src/main/webapp/bank/customize.jsp");

    @Test
    void applyJspEscapesTheApplicantParameter() throws Exception {
        String source = Files.readString(APPLY_JSP, StandardCharsets.UTF_8);
        assertTrue(source.contains("<c:out value=\"${param.applicant}\"/>"),
                "applicant must be rendered through c:out so <script> becomes &lt;script&gt;");
        assertFalse(source.contains("<%= request.getParameter(\"applicant\") %>"),
                "applicant must not be emitted via a raw scriptlet expression");
    }

    @Test
    void customizeJspOnlyRedirectsToKnownRelativeTargets() throws Exception {
        String source = Files.readString(CUSTOMIZE_JSP, StandardCharsets.UTF_8);
        assertTrue(source.contains("\"en\".equals(lang)"), "lang=en must map to a fixed relative target");
        assertTrue(source.contains("\"fr\".equals(lang)"), "lang=fr must map to a fixed relative target");
        assertTrue(source.contains("/bank/main.jsp?lang=en"), "en target must be a relative /bank path");
        assertTrue(source.contains("/bank/main.jsp?lang=fr"), "fr target must be a relative /bank path");
        assertFalse(source.contains("sendRedirect(lang)"), "must never redirect to the raw lang parameter");
        assertFalse(source.contains("sendRedirect(request.getParameter"), "must never redirect to a raw request parameter");
        assertFalse(source.contains("https://evil.example"), "no external redirect target should be present");
        assertFalse(source.replace("http://java.sun.com/jsp/jstl/core", "").contains("http://"), "no absolute http redirect target should be present");
        assertFalse(source.contains("https://"), "no absolute https redirect target should be present");
        assertFalse(source.contains("sendRedirect(\""), "redirect targets must be the fixed relative constants");
        assertTrue(source.contains("response.sendRedirect(target)"), "redirect must use the validated target variable");
        assertTrue(source.contains("if (target != null)"), "redirect must be guarded by a non-null validated target");
        assertTrue(source.contains("String target ="), "target must be derived from the validated lang value");
        assertTrue(source.contains("String lang = request.getParameter(\"lang\")"), "lang must be read from the request");
        assertTrue(source.contains("if (lang != null)"), "null lang must be tolerated without redirecting");
        assertTrue(source.contains("if (target != null)"), "redirect must be guarded by a non-null validated target");
        assertTrue(source.contains("String target ="), "target must be derived from the validated lang value");
        assertTrue(source.contains("String lang = request.getParameter(\"lang\")"), "lang must be read from the request");
        assertTrue(source.contains("if (lang != null)"), "null lang must be tolerated without redirecting");
        assertTrue(source.contains(": null;"), "unknown lang values must resolve to a null target (no redirect)");
        assertTrue(source.contains("lang=fr"), "fr target must remain supported");
        assertTrue(source.contains("lang=en"), "en target must remain supported");
        assertTrue(source.contains("response.sendRedirect(target)"), "redirect must use the validated target variable");
        assertTrue(source.contains("if (target != null)"), "redirect must be guarded by a non-null validated target");
        assertTrue(source.contains("String target ="), "target must be derived from the validated lang value");
        assertTrue(source.contains("String lang = request.getParameter(\"lang\")"), "lang must be read from the request");
        assertTrue(source.contains("if (lang != null)"), "null lang must be tolerated without redirecting");
        assertTrue(source.contains(": null;"), "unknown lang values must resolve to a null target (no redirect)");
        assertTrue(source.contains("lang=fr"), "fr target must remain supported");
        assertTrue(source.contains("lang=en"), "en target must remain supported");
        assertTrue(source.contains("response.sendRedirect(target)"), "redirect must use the validated target variable");
        assertTrue(source.contains("String target ="), "target must be derived from the validated lang value");
        assertTrue(source.contains("String lang = request.getParameter(\"lang\")"), "lang must be read from the request");
        assertTrue(source.contains("if (lang != null)"), "null lang must be tolerated without redirecting");
        assertTrue(source.contains(": null;"), "unknown lang values must resolve to a null target (no redirect)");
        assertTrue(source.contains("lang=fr"), "fr target must remain supported");
        assertTrue(source.contains("lang=en"), "en target must remain supported");
        assertTrue(source.contains("response.sendRedirect(target)"), "redirect must use the validated target variable");
        assertTrue(source.contains("if (target != null)"), "redirect must be guarded by a non-null validated target");
    }

    @Test
    void customizeJspEscapesTheThemeParameter() throws Exception {
        String source = Files.readString(CUSTOMIZE_JSP, StandardCharsets.UTF_8);
        assertTrue(source.contains("<c:out value=\"${param.theme}\"/>"),
                "theme must be rendered through c:out");
    }

    @Test
    void applyJspStillRendersTheApplicantLabelAndPageChrome() throws Exception {
        String source = Files.readString(APPLY_JSP, StandardCharsets.UTF_8);
        assertTrue(source.contains("Application Status"), "the page heading must remain");
        assertTrue(source.contains("Applicant:"), "the applicant label must remain");
        assertTrue(source.contains("${param.applicant}"), "the applicant parameter must still be rendered");
        assertTrue(source.contains("contentType=\"text/html;charset=UTF-8\""),
                "the page must keep its UTF-8 HTML content type");
        assertTrue(source.contains("taglib prefix=\"c\""), "the JSTL core taglib must remain declared");
    }

    @Test
    void customizeJspStillRendersTheLanguagePageAndThemeLabel() throws Exception {
        String source = Files.readString(CUSTOMIZE_JSP, StandardCharsets.UTF_8);
        assertTrue(source.contains("Preferred Language:"), "the language label must remain");
        assertTrue(source.contains("${param.theme}"), "the theme parameter must still be rendered");
        assertTrue(source.contains("contentType=\"text/html;charset=UTF-8\""),
                "the page must keep its UTF-8 HTML content type");
        assertTrue(source.contains("taglib prefix=\"c\""), "the JSTL core taglib must remain declared");
    }

    @Test
    void customizeJspStillRedirectsKnownLanguagesToTheirRelativeTargets() throws Exception {
        String source = Files.readString(CUSTOMIZE_JSP, StandardCharsets.UTF_8);
        assertTrue(source.contains("\"en\".equals(lang) ? \"/bank/main.jsp?lang=en\""),
                "lang=en must still redirect to the relative /bank/main.jsp?lang=en target");
        assertTrue(source.contains("\"fr\".equals(lang) ? \"/bank/main.jsp?lang=fr\""),
                "lang=fr must still redirect to the relative /bank/main.jsp?lang=fr target");
        assertTrue(source.contains("response.sendRedirect(target)"),
                "the validated target must still be passed to sendRedirect");
    }

    @Test
    void customizeJspLeavesUnknownLanguagesWithoutARedirect() throws Exception {
        String source = Files.readString(CUSTOMIZE_JSP, StandardCharsets.UTF_8);
        assertTrue(source.contains(": null;"),
                "unknown lang values must resolve to a null target so no redirect is issued");
        assertTrue(source.contains("if (target != null)"),
                "sendRedirect must only run when a validated target exists");
    }
}
