package com.abrandt.plugins.ColorAdditions;

import com.abrandt.plugins.ColorAdditions.annotators.JSAnnotator;
import com.abrandt.plugins.ColorAdditions.annotators.settings.JSColorSettings;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.options.colors.AttributesDescriptor;
import com.intellij.openapi.options.colors.ColorSettingsPages;
import com.intellij.openapi.project.DumbAware;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

public final class JSColorAdditionsTest extends BasePlatformTestCase {
    private static final String[] SCHEME_KEYS = {
        "JS.THIS_SUPER", "JS.MODULE_KEYWORD", "JS.DEBUGGER_STMT", "JS.NULL_UNDEFINED",
        "JS.PRIMITIVE", "JS.VAR_DEF", "JS.CONSOLE", "JS.FUNCTION"
    };

    public void testColorSettingsKeepExistingSchemeKeys() {
        var pages = Arrays.stream(ColorSettingsPages.getInstance().getRegisteredPages())
            .filter(JSColorSettings.class::isInstance)
            .toList();
        assertSize(1, pages);
        var settings = pages.getFirst();
        assertEquals("JavaScript Additions", settings.getDisplayName());
        assertOrderedEquals(Arrays.stream(settings.getAttributeDescriptors())
            .map(AttributesDescriptor::getKey)
            .map(key -> key.getExternalName())
            .toList(), SCHEME_KEYS);
    }

    public void testAnnotatorWorksDuringIndexing() {
        assertTrue(DumbAware.class.isAssignableFrom(JSAnnotator.class));
    }

    public void testHighlightsAllGroupsInJavaScript() {
        assertHighlighting("sample.js", """
            import logger from 'console';
            export function demo() {
              var value = undefined;
              let enabled = false;
              const active = true;
              debugger;
              this.value = null;
              console.log(require('module'), module, value);
              // console debugger
              /** @param {undefined} value */
              /* const */
              return "function";
            }
            class Child extends Parent { constructor() { super(); } }
            """, List.of(
            "import:JS.MODULE_KEYWORD", "from:JS.MODULE_KEYWORD", "export:JS.MODULE_KEYWORD",
            "function:JS.FUNCTION", "var:JS.VAR_DEF", "undefined:JS.NULL_UNDEFINED",
            "let:JS.VAR_DEF", "false:JS.PRIMITIVE", "const:JS.VAR_DEF", "true:JS.PRIMITIVE",
            "debugger:JS.DEBUGGER_STMT", "this:JS.THIS_SUPER", "null:JS.NULL_UNDEFINED",
            "console:JS.CONSOLE", "require:JS.MODULE_KEYWORD", "module:JS.MODULE_KEYWORD",
            "super:JS.THIS_SUPER"
        ));
    }

    public void testMatchesWholeTokensInTypeScript() {
        assertHighlighting("sample.ts", """
            const consoleLogger = (flag: boolean) => flag ? console : undefined;
            """, List.of("const:JS.VAR_DEF", "console:JS.CONSOLE", "undefined:JS.NULL_UNDEFINED"));
    }

    private void assertHighlighting(String fileName, String source, List<String> expected) {
        myFixture.configureByText(fileName, source);
        Set<String> schemeKeys = Set.of(SCHEME_KEYS);
        var actual = myFixture.doHighlighting(HighlightSeverity.INFORMATION).stream()
            .filter(info -> info.forcedTextAttributesKey != null)
            .filter(info -> schemeKeys.contains(info.forcedTextAttributesKey.getExternalName()))
            .map(info -> source.substring(info.getStartOffset(), info.getEndOffset())
                + ":" + info.forcedTextAttributesKey.getExternalName())
            .toList();
        assertEquals(expected, actual);
    }
}
