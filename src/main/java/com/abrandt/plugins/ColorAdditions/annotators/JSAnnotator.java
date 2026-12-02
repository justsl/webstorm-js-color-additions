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

package com.abrandt.plugins.ColorAdditions.annotators;

import com.intellij.lang.LighterASTTokenNode;
import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.Annotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.project.DumbAware;
import com.intellij.psi.PsiComment;
import com.intellij.psi.PsiElement;
import com.intellij.psi.util.PsiTreeUtil;
import org.jetbrains.annotations.NotNull;

import static com.intellij.openapi.editor.colors.TextAttributesKey.createTextAttributesKey;

public final class JSAnnotator implements Annotator, DumbAware {
    public static final TextAttributesKey JS_KEYWORD = TextAttributesKey.find("JS.KEYWORD");
    public static final TextAttributesKey JS_NUMBER = TextAttributesKey.find("JS.NUMBER");
    public static final TextAttributesKey THIS_SUPER = createTextAttributesKey("JS.THIS_SUPER", JS_KEYWORD);
    public static final TextAttributesKey MODULE = createTextAttributesKey("JS.MODULE_KEYWORD", JS_KEYWORD);
    public static final TextAttributesKey DEBUGGER = createTextAttributesKey("JS.DEBUGGER_STMT", JS_KEYWORD);
    public static final TextAttributesKey CONSOLE = createTextAttributesKey("JS.CONSOLE", JS_KEYWORD);
    public static final TextAttributesKey NULL = createTextAttributesKey("JS.NULL_UNDEFINED", JS_NUMBER);
    public static final TextAttributesKey VAL = createTextAttributesKey("JS.VAR_DEF", JS_KEYWORD);
    public static final TextAttributesKey FUNCTION = createTextAttributesKey("JS.FUNCTION", JS_KEYWORD);
    public static final TextAttributesKey PRIMITIVE = createTextAttributesKey("JS.PRIMITIVE", JS_NUMBER);

    @Override
    public void annotate(@NotNull PsiElement element, @NotNull AnnotationHolder holder) {
        if (!(element instanceof LighterASTTokenNode)) {
            return;
        }

        // All supported tokens are between "var" and "undefined" in length.
        int length = element.getTextLength();
        if (length < 3 || length > 9) {
            return;
        }

        TextAttributesKey key = switch (element.getText()) {
            case "this", "super" -> THIS_SUPER;
            case "export", "import", "require", "from", "module" -> MODULE;
            case "debugger" -> DEBUGGER;
            case "null", "undefined" -> NULL;
            case "true", "false" -> PRIMITIVE;
            case "var", "let", "const" -> VAL;
            case "function" -> FUNCTION;
            case "console" -> CONSOLE;
            default -> null;
        };
        if (key == null || PsiTreeUtil.getParentOfType(element, PsiComment.class) != null) {
            return;
        }

        holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
            .range(element)
            .textAttributes(key)
            .create();
    }
}
