package lanse.bluescript.editor;

import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.BlueScriptTokenizer;
import lanse.bluescript.Main;
import lanse.bluescript.keywordlike.BluescriptKeywords;

import javax.swing.*;
import javax.swing.event.UndoableEditEvent;
import javax.swing.text.*;
import javax.swing.undo.CompoundEdit;
import java.awt.*;
import java.util.List;

import static lanse.bluescript.editor.EditorUtils.MUTED;

public class SyntaxHighlightedDocument extends DefaultStyledDocument {
    private int transactionDepth;
    private CompoundEdit transaction;
    private boolean highlighting;
    private Runnable onAutoCloseParenthesis;

    @Override
    protected void fireUndoableEditUpdate(UndoableEditEvent e) {
        if (transactionDepth > 0) {
            transaction.addEdit(e.getEdit());
        } else {
            super.fireUndoableEditUpdate(e);
        }
    }

    private void beginTransaction() {
        if (transactionDepth++ == 0) {
            transaction = new CompoundEdit();
        }
    }

    private void endTransaction() {
        if (--transactionDepth == 0) {
            transaction.end();
            super.fireUndoableEditUpdate(new UndoableEditEvent(this, transaction));
            transaction = null;
        }
    }

    @Override
    public void insertString(int offset, String text, AttributeSet attrs) throws BadLocationException {
        beginTransaction();
        try {
            super.insertString(offset, text, attrs);

            if (text.equals("(")) {
                super.insertString(offset + 1, ")", attrs);

                if (onAutoCloseParenthesis != null) {
                    SwingUtilities.invokeLater(onAutoCloseParenthesis);
                }
            }

            highlightAffectedLines(offset, text.length());
        } finally {
            endTransaction();
        }
    }

    @Override
    public void remove(int offset, int length) throws BadLocationException {
        beginTransaction();
        try {
            if (length == 1 && offset + 1 < getLength()) {
                String deleted = getText(offset, 1);
                String next = getText(offset + 1, 1);
                if (deleted.equals("(") && next.equals(")")) {
                    length++;
                }
            }

            super.remove(offset, length);
            highlightAffectedLines(offset, 0);
        } finally {
            endTransaction();
        }
    }

    private void highlightAffectedLines(int offset, int length) throws BadLocationException {
        if (highlighting) return;

        highlighting = true;
        try {
            //TODO: only retokenize affected lines
            String source = getText(0, getLength());

            // Reset everything to the default text color. (MUTED BECAUSE DEFAULT IS COMMENTED OUT. IF IT'S NOT A
            // bs FILE, USE TEXT INSTEAD OF MUTED.)
            SimpleAttributeSet defaultStyle = new SimpleAttributeSet();
            StyleConstants.setForeground(defaultStyle, MUTED);

            List<BlueScriptParser.Token> tokenList;
            try {
                tokenList = BlueScriptTokenizer.tokenize(source);
            } catch (RuntimeException e) {
                return;
            }

            Main.blueScriptEditor.clearErrorHighlights();

            // clear existing styles only after it tokenizes
            setCharacterAttributes(0, getLength(), defaultStyle, true);

            Element root = getDefaultRootElement();

            for (BlueScriptParser.Token token : tokenList) {
                Color color = BluescriptKeywords.keywordColor(token);

                if (color == null) {
                    continue;
                }

                int line = token.line() - 1;
                int column = token.column() - 1;

                if (line < 0 || line >= root.getElementCount()) {
                    continue;
                }

                int tokenOffset = root.getElement(line).getStartOffset() + column;
                int tokenLength = token.text().length();

                if (tokenOffset < 0 || tokenOffset >= getLength()) {
                    continue;
                }

                tokenLength = Math.min(tokenLength, getLength() - tokenOffset);

                SimpleAttributeSet style = new SimpleAttributeSet();
                StyleConstants.setForeground(style, color);

                setCharacterAttributes(tokenOffset, tokenLength, style, true);
            }
        } finally {
            highlighting = false;
        }
    }

    public void setOnAutoCloseParenthesis(Runnable callback) {
        this.onAutoCloseParenthesis = callback;
    }
}
