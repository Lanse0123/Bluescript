package lanse.bluescript.editor;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class BlueScriptEditorActions {

    private static final String INDENT = "    ";

    private final JTextPane editor;
    private final SyntaxHighlightedDocument document;

    private record CommentEdit(int offset, boolean remove) {}

    public BlueScriptEditorActions(JTextPane editor, SyntaxHighlightedDocument document) {
        this.editor = editor;
        this.document = document;

        installAutoClose();
        installCommentShortcut();
        installIndentation();
    }

    private void bindTyped(char character, String name, Runnable action) {
        KeyStroke stroke = KeyStroke.getKeyStroke(character);

        editor.getInputMap().put(stroke, name);
        editor.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void bind(int key, int modifiers, String name, Runnable action) {
        KeyStroke stroke = KeyStroke.getKeyStroke(key, modifiers);

        editor.getInputMap().put(stroke, name);
        editor.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    // AUTO-CLOSING CHARACTERS

    private void installAutoClose() {
        bindTyped('(', "auto-open-parenthesis", () -> insertPair('(', ')'));
        bindTyped('{', "auto-open-brace", () -> insertPair('{', '}'));
        bindTyped('[', "auto-open-bracket", () -> insertPair('[', ']'));
        bindTyped(')', "skip-parenthesis", () -> skipClosingCharacter(')'));
        bindTyped('}', "skip-brace", () -> skipClosingCharacter('}'));
        bindTyped(']', "skip-bracket", () -> skipClosingCharacter(']'));

        //TODO - this is nice for when you want no BS, so once NO_BS flag is added, this can become part of that
//        bindTyped('"', "auto-double-quote", () -> insertOrSkipQuote('"'));
//        bindTyped('\'', "auto-single-quote", () -> insertOrSkipQuote('\''));

        bind(java.awt.event.KeyEvent.VK_BACK_SPACE, 0, "paired-backspace", this::deletePairedCharacter);
    }

    private void insertPair(char opening, char closing) {
        try {
            int start = editor.getSelectionStart();
            int end = editor.getSelectionEnd();

            String selected = document.getText(start, end - start);

            document.runTransaction(() -> {
                try {
                    if (!selected.isEmpty()) {
                        document.remove(start, end - start);
                    }

                    document.insertString(start, opening + selected + closing, null);

                } catch (BadLocationException e) {
                    throw new RuntimeException(e);
                }
            });

            if (selected.isEmpty()) {
                editor.setCaretPosition(start + 1);
            } else {
                editor.select(start + 1, start + 1 + selected.length());
            }

        } catch (BadLocationException e) {
            throw new RuntimeException(e);
        }
    }

//    private void insertOrSkipQuote(char quote) {
//        int position = editor.getCaretPosition();
//
//        try {
//            if (position < document.getLength()
//                    && document.getText(position, 1).charAt(0) == quote) {
//                editor.setCaretPosition(position + 1);
//            } else {
//                insertPair(quote, quote);
//            }
//
//        } catch (BadLocationException e) {
//            throw new RuntimeException(e);
//        }
//    }

    private void skipClosingCharacter(char closing) {
        int position = editor.getCaretPosition();

        try {
            if (position < document.getLength() && document.getText(position, 1).charAt(0) == closing) {
                editor.setCaretPosition(position + 1);
            } else {
                document.insertString(position, String.valueOf(closing), null);
            }

        } catch (BadLocationException e) {
            throw new RuntimeException(e);
        }
    }

    private void deletePairedCharacter() {
        int start = editor.getSelectionStart();
        int end = editor.getSelectionEnd();

        try {
            if (start != end) {
                document.remove(start, end - start);
                editor.setCaretPosition(start);
                return;
            }

            int position = editor.getCaretPosition();

            if (position > 0 && position < document.getLength()) {
                char previous = document.getText(position - 1, 1).charAt(0);
                char next = document.getText(position, 1).charAt(0);

                if (isPair(previous, next)) {
                    document.remove(position - 1, 2);
                    editor.setCaretPosition(position - 1);
                    return;
                }
            }

            if (position > 0) {
                document.remove(position - 1, 1);
                editor.setCaretPosition(position - 1);
            }

        } catch (BadLocationException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean isPair(char opening, char closing) {
        return opening == '(' && closing == ')' || opening == '{' && closing == '}' || opening == '[' && closing == ']'
                /*|| opening == '"' && closing == '"' || opening == '\'' && closing == '\''*/;
    }

    private void installCommentShortcut() {
        bind(KeyEvent.VK_SLASH, InputEvent.CTRL_DOWN_MASK, "toggle-comments", this::toggleComments);
    }

    private void toggleComments() {
        try {
            int selectionStart = editor.getSelectionStart();
            int selectionEnd = editor.getSelectionEnd();

            Element root = document.getDefaultRootElement();

            int firstLine = root.getElementIndex(selectionStart);
            int lastLine = root.getElementIndex(selectionEnd);

            // Don't include the next line if the selection ends exactly at its beginning.
            if (selectionEnd > selectionStart && root.getElement(lastLine).getStartOffset() == selectionEnd) {
                lastLine--;
            }

            List<CommentEdit> edits = new ArrayList<>();

            boolean allCommented = true;
            boolean hasContent = false;

            for (int line = firstLine; line <= lastLine; line++) {
                Element element = root.getElement(line);

                int lineStart = element.getStartOffset();
                int lineEnd = Math.min(element.getEndOffset(), document.getLength());

                String text = document.getText(lineStart, lineEnd - lineStart);

                int indent = 0;

                while (indent < text.length() && (text.charAt(indent) == ' ' || text.charAt(indent) == '\t')) {
                    indent++;
                }

                // Ignore empty lines.
                if (text.substring(indent).isBlank()) {
                    continue;
                }

                hasContent = true;

                boolean commented = text.startsWith("//", indent);

                if (!commented) {
                    allCommented = false;
                }

                edits.add(new CommentEdit(lineStart + indent, commented));
            }

            if (!hasContent) {
                return;
            }

            // Adjust the selection to account for the inserted/removed comments.
            int newStart = selectionStart;
            int newEnd = selectionEnd;

            for (CommentEdit edit : edits) {
                int delta = edit.remove() ? -2 : 2;

                if (selectionStart == selectionEnd) {
                    if (edit.offset() <= selectionStart) {
                        newStart += delta;
                        newEnd += delta;
                    }
                } else {
                    if (edit.offset() <= selectionStart) {
                        newStart += delta;
                    }

                    if (edit.offset() < selectionEnd) {
                        newEnd += delta;
                    }
                }
            }

            // Edit backwards so earlier offsets remain valid.
            boolean finalAllCommented = allCommented;
            document.runTransaction(() -> {
                try {
                    for (int i = edits.size() - 1; i >= 0; i--) {
                        CommentEdit edit = edits.get(i);

                        if (finalAllCommented) {
                            document.remove(edit.offset(), 2);
                        } else {
                            document.insertString(edit.offset(), "//", null);
                        }
                    }
                } catch (BadLocationException e) {
                    throw new RuntimeException(e);
                }
            });

            if (selectionStart == selectionEnd) {
                editor.setCaretPosition(Math.clamp(newStart, 0, document.getLength()));
            } else {
                editor.select(Math.clamp(newStart, 0, document.getLength()), Math.clamp(newEnd, 0, document.getLength()));
            }

        } catch (BadLocationException e) {
            throw new RuntimeException(e);
        }
    }

    private void installIndentation() {
        bind(KeyEvent.VK_ENTER, 0, "auto-indent", this::insertNewline);
    }

    private void insertNewline() {
        try {
            int position = editor.getCaretPosition();

            Element root = document.getDefaultRootElement();
            Element line = root.getElement(root.getElementIndex(position));

            int lineStart = line.getStartOffset();

            String beforeCaret = document.getText(lineStart, position - lineStart);

            int indentLength = 0;
            while (indentLength < beforeCaret.length() && (beforeCaret.charAt(indentLength) == ' ' || beforeCaret.charAt(indentLength) == '\t')) {
                indentLength++;
            }

            String indent = beforeCaret.substring(0, indentLength);

            char previous = position > 0 ? document.getText(position - 1, 1).charAt(0) : '\0';
            char next = position < document.getLength() ? document.getText(position, 1).charAt(0) : '\0';

            if (previous == '{' && next == '}') {
                String insertion = "\n" + indent + INDENT + "\n" + indent;
                document.insertString(position, insertion, null);
                editor.setCaretPosition(position + 1 + indent.length() + INDENT.length());

            } else if (previous == '{') {
                String insertion = "\n" + indent + INDENT;
                document.insertString(position, insertion, null);
                editor.setCaretPosition(position + insertion.length());

            } else {
                String insertion = "\n" + indent;
                document.insertString(position, insertion, null);
                editor.setCaretPosition(position + insertion.length());
            }

        } catch (BadLocationException e) {
            throw new RuntimeException(e);
        }
    }
}
