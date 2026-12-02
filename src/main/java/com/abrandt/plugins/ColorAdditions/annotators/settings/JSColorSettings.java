/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2015-2021 Elior "Mallowigi" Boukhobza
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 *
 *
 */

package com.abrandt.plugins.ColorAdditions.annotators.settings;

import com.abrandt.plugins.ColorAdditions.Bundle;
import com.intellij.icons.AllIcons;
import com.intellij.lang.Language;
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.SyntaxHighlighter;
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory;
import com.intellij.openapi.options.colors.AttributesDescriptor;
import com.intellij.openapi.options.colors.ColorDescriptor;
import com.intellij.openapi.options.colors.ColorSettingsPage;
import com.intellij.psi.codeStyle.DisplayPriority;
import com.intellij.psi.codeStyle.DisplayPrioritySortable;
import org.jetbrains.annotations.NotNull;

import javax.swing.Icon;
import java.util.Map;

import static com.abrandt.plugins.ColorAdditions.annotators.JSAnnotator.*;

public final class JSColorSettings implements ColorSettingsPage, DisplayPrioritySortable {
    private static final Map<String, TextAttributesKey> PREVIEW_TAGS = Map.ofEntries(
        Map.entry("string", DefaultLanguageHighlighterColors.STRING),
        Map.entry("keyword", JS_KEYWORD),
        Map.entry("function", FUNCTION),
        Map.entry("function_name", FUNCTION),
        Map.entry("val", VAL),
        Map.entry("local_variable", TextAttributesKey.find("JS.LOCAL_VARIABLE")),
        Map.entry("this", THIS_SUPER),
        Map.entry("null", NULL),
        Map.entry("primitive", PRIMITIVE),
        Map.entry("debugger", DEBUGGER),
        Map.entry("import", MODULE),
        Map.entry("console", CONSOLE),
        Map.entry("number", JS_NUMBER),
        Map.entry("inst_field", DefaultLanguageHighlighterColors.INSTANCE_FIELD)
    );

    private final AttributesDescriptor[] attributes = {
        new AttributesDescriptor(Bundle.message("keywords.this.super"), THIS_SUPER),
        new AttributesDescriptor(Bundle.message("keywords.module.import.export.from"), MODULE),
        new AttributesDescriptor(Bundle.message("keywords.debugger"), DEBUGGER),
        new AttributesDescriptor(Bundle.message("keywords.null.undefined"), NULL),
        new AttributesDescriptor(Bundle.message("keywords.true.false"), PRIMITIVE),
        new AttributesDescriptor(Bundle.message("keywords.var.let.const"), VAL),
        new AttributesDescriptor(Bundle.message("keywords.var.console"), CONSOLE),
        new AttributesDescriptor(Bundle.message("keywords.function"), FUNCTION)
    };

    @Override
    public @NotNull Icon getIcon() {
        return AllIcons.FileTypes.JavaScript;
    }

    @Override
    public @NotNull SyntaxHighlighter getHighlighter() {
        Language javaScript = Language.findLanguageByID("JavaScript");
        return SyntaxHighlighterFactory.getSyntaxHighlighter(javaScript == null ? Language.ANY : javaScript, null, null);
    }

    @Override
    public @NotNull String getDemoText() {
        return """
            <import>import</import> <local_variable>_</local_variable> <import>from</import> <string>'lodash'</string>;

            <function>function</function> <function_name>foo</function_name>() {
              <val>var</val> <local_variable>x</local_variable> = <number>10</number>;
              <this>this</this>.<inst_field>x</inst_field> = <null>null</null>;
              <keyword>if</keyword> (<local_variable>x</local_variable> === <null>undefined</null>) {
                <console>console</console>.<function>log</function>(<string>'foo'</string>);
                <debugger>debugger</debugger>;
                <keyword>return</keyword> <primitive>false</primitive>;
              }
              <keyword>return</keyword> <primitive>true</primitive>;
            }
            """;
    }

    @Override
    public @NotNull Map<String, TextAttributesKey> getAdditionalHighlightingTagToDescriptorMap() {
        return PREVIEW_TAGS;
    }

    @Override
    public AttributesDescriptor @NotNull [] getAttributeDescriptors() {
        return attributes.clone();
    }

    @Override
    public ColorDescriptor @NotNull [] getColorDescriptors() {
        return ColorDescriptor.EMPTY_ARRAY;
    }

    @Override
    public @NotNull String getDisplayName() {
        return Bundle.message("keywords.javascript.additions");
    }

    @Override
    public @NotNull DisplayPriority getPriority() {
        return DisplayPriority.KEY_LANGUAGE_SETTINGS;
    }
}
