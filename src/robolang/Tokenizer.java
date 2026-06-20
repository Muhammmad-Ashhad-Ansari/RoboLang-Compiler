package robolang;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Tokenizer extends CompilerComponent {
    private static final Set<String> DATATYPES = new HashSet<>(Arrays.asList(
            "NUM", "DECIMAL", "TEXT", "SIGNAL", "BOOL", "VOID"));
    private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
            "DISPLAY", "SCAN", "SENSE", "OTHERWISE", "PATROL", "CYCLE", "EXECUTE", "UNTIL",
            "ACTION", "SEND_BACK", "TRUE", "FALSE", "NEW"));
    private static final Set<String> ACCESS = new HashSet<>(Arrays.asList(
            "OPEN_ACCESS", "HIDDEN_ACCESS", "SHIELD_ACCESS"));
    private static final Set<String> OOP = new HashSet<>(Arrays.asList(
            "BOT_CLASS", "BOT_OBJECT", "BOOT_UP", "SHUT_DOWN", "EXTENDS_BOT", "SELF_BOT",
            "ABSTRACT_BOT", "BOT_INTERFACE", "REDEFINE_ACTION", "BUILD_BOT", "IMPLEMENTS_BOT"));
    private static final Set<String> ROBOT = new HashSet<>(Arrays.asList(
            "MOVE", "FORWARD", "BACK", "TURN", "LEFT", "RIGHT", "STOP", "WAIT", "SET_SPEED"));
    private static final Map<String, TokenType> WORD_TYPES = new HashMap<>();

    static {
        for (String item : DATATYPES) WORD_TYPES.put(item, TokenType.DATATYPE);
        for (String item : KEYWORDS) WORD_TYPES.put(item, TokenType.KEYWORD);
        for (String item : ACCESS) WORD_TYPES.put(item, TokenType.ACCESS_MODIFIER);
        for (String item : OOP) WORD_TYPES.put(item, TokenType.OOP_KEYWORD);
        for (String item : ROBOT) WORD_TYPES.put(item, TokenType.ROBOT_COMMAND);
    }

    private String source;
    private final List<Token> tokens = new ArrayList<>();
    private int index;
    private int line;
    private int column;

    public Tokenizer(ErrorHandler errorHandler) {
        super("Tokenizer", errorHandler);
    }

    public List<Token> tokenize(String source) {
        this.source = source == null ? "" : source;
        tokens.clear();
        index = 0;
        line = 1;
        column = 1;

        while (!isAtEnd()) {
            char c = advance();
            switch (c) {
                case ' ':
                case '\r':
                case '\t':
                    break;
                case '\n':
                    line++;
                    column = 1;
                    break;
                case '"':
                    string();
                    break;
                case '/':
                    if (match('/')) {
                        while (!isAtEnd() && peek() != '\n') advance();
                    } else if (match('*')) {
                        blockComment();
                    } else {
                        add(TokenType.OPERATOR, "/");
                    }
                    break;
                default:
                    if (isAlpha(c) || c == '_') {
                        identifier(c);
                    } else if (Character.isDigit(c)) {
                        number(c);
                    } else if (isDelimiter(c)) {
                        add(TokenType.DELIMITER, String.valueOf(c));
                    } else if (isOperatorStart(c)) {
                        operator(c);
                    } else {
                        errorHandler.report("Lexical Analyzer", "Invalid character '" + c + "'", line, column - 1);
                    }
                    break;
            }
        }

        tokens.add(new Token(TokenType.EOF, "EOF", line, column));
        return new ArrayList<>(tokens);
    }

    private void identifier(char first) {
        int startColumn = column - 1;
        StringBuilder builder = new StringBuilder();
        builder.append(first);
        while (!isAtEnd() && (isAlphaNumeric(peek()) || peek() == '_')) {
            builder.append(advance());
        }
        String lexeme = builder.toString();
        TokenType type = WORD_TYPES.get(lexeme);
        if (type != null) {
            tokens.add(new Token(type, lexeme, line, startColumn));
        } else {
            tokens.add(new Token(TokenType.IDENTIFIER, lexeme, line, startColumn));
        }
    }

    private void number(char first) {
        int startColumn = column - 1;
        StringBuilder builder = new StringBuilder();
        builder.append(first);
        boolean decimal = false;
        while (!isAtEnd() && (Character.isDigit(peek()) || peek() == '.')) {
            if (peek() == '.') {
                if (decimal) {
                    errorHandler.report("Lexical Analyzer", "Invalid number with multiple decimal points", line, column);
                }
                decimal = true;
            }
            builder.append(advance());
        }
        if (!isAtEnd() && isAlpha(peek())) {
            while (!isAtEnd() && isAlphaNumeric(peek())) builder.append(advance());
            errorHandler.report("Lexical Analyzer", "Invalid identifier starting with a number: " + builder, line, startColumn);
        }
        tokens.add(new Token(TokenType.NUMBER, builder.toString(), line, startColumn));
    }

    private void string() {
        int startLine = line;
        int startColumn = column - 1;
        StringBuilder builder = new StringBuilder();
        while (!isAtEnd() && peek() != '"') {
            char c = advance();
            if (c == '\n') {
                line++;
                column = 1;
            }
            builder.append(c);
        }
        if (isAtEnd()) {
            errorHandler.report("Lexical Analyzer", "Unterminated string literal", startLine, startColumn);
            return;
        }
        advance();
        tokens.add(new Token(TokenType.STRING, builder.toString(), startLine, startColumn));
    }

    private void blockComment() {
        while (!isAtEnd()) {
            char c = advance();
            if (c == '\n') {
                line++;
                column = 1;
            } else if (c == '*' && match('/')) {
                return;
            }
        }
        errorHandler.report("Lexical Analyzer", "Unterminated block comment", line, column);
    }

    private void operator(char first) {
        String op = String.valueOf(first);
        if ((first == '=' || first == '!' || first == '<' || first == '>') && match('=')) {
            op += "=";
        } else if ((first == '&' && match('&')) || (first == '|' && match('|'))) {
            op += first;
        }
        add(TokenType.OPERATOR, op);
    }

    private void add(TokenType type, String lexeme) {
        tokens.add(new Token(type, lexeme, line, column - lexeme.length()));
    }

    private boolean match(char expected) {
        if (isAtEnd() || source.charAt(index) != expected) return false;
        index++;
        column++;
        return true;
    }

    private char advance() {
        column++;
        return source.charAt(index++);
    }

    private char peek() {
        return source.charAt(index);
    }

    private boolean isAtEnd() {
        return index >= source.length();
    }

    private boolean isAlpha(char c) {
        return Character.isLetter(c);
    }

    private boolean isAlphaNumeric(char c) {
        return Character.isLetterOrDigit(c);
    }

    private boolean isDelimiter(char c) {
        return "(){}[];,.".indexOf(c) >= 0;
    }

    private boolean isOperatorStart(char c) {
        return "+-*%=!<>&|".indexOf(c) >= 0;
    }
}
