package robolang;

import java.util.ArrayList;
import java.util.List;

public final class SyntaxAnalyzer extends CompilerComponent implements Analyzer<List<Token>, Ast.Program> {
    private List<Token> tokens;
    private int current;

    public SyntaxAnalyzer(ErrorHandler errorHandler) {
        super("Syntax Analyzer", errorHandler);
    }

    @Override
    public Ast.Program analyze(List<Token> input) {
        tokens = input;
        current = 0;
        List<Ast.Statement> statements = new ArrayList<>();
        while (!isAtEnd()) {
            Ast.Statement declaration = declaration();
            if (declaration != null) statements.add(declaration);
        }
        return new Ast.Program(statements);
    }

    private Ast.Statement declaration() {
        try {
            boolean isAbstract = match("ABSTRACT_BOT");
            if (isAbstract || check("BOT_CLASS") || check("BOT_INTERFACE")) return classDeclaration(isAbstract);
            if (match("REDEFINE_ACTION")) return functionDeclaration(true);
            if (check("ACTION")) return functionDeclaration(false);
            if (checkType()) return varDeclaration(true);
            if (check("BOT_OBJECT")) return objectDeclaration();
            return statement();
        } catch (ParseException ex) {
            synchronize();
            return null;
        }
    }

    private Ast.Statement classDeclaration(boolean isAbstract) {
        int line = peek().getLine();
        boolean isInterface = false;
        if (match("BOT_INTERFACE")) {
            isInterface = true;
        } else {
            consume("BOT_CLASS", "Invalid class declaration. Expected BOT_CLASS.");
        }
        Token name = consume(TokenType.IDENTIFIER, "Invalid class declaration. Expected class name.");
        String parent = null;
        if (match("EXTENDS_BOT")) parent = consume(TokenType.IDENTIFIER, "Expected parent class name after EXTENDS_BOT.").getLexeme();
        consume("{", "Missing opening bracket '{' in class declaration.");
        List<Ast.Statement> members = new ArrayList<>();
        while (!check("}") && !isAtEnd()) {
            matchType(TokenType.ACCESS_MODIFIER);
            if (match("REDEFINE_ACTION")) {
                members.add(functionDeclaration(true));
            } else if (check("ACTION")) {
                members.add(functionDeclaration(false));
            } else if (checkType()) {
                members.add(varDeclaration(true));
            } else if (check("BUILD_BOT")) {
                members.add(constructorAsFunction(name.getLexeme()));
            } else {
                error(peek(), "Invalid class member. Expected variable, ACTION, REDEFINE_ACTION, or BUILD_BOT.");
                advance();
            }
        }
        consume("}", "Missing closing bracket '}' in class declaration.");
        return new Ast.ClassDeclaration(name.getLexeme(), parent, isAbstract, isInterface, members, line);
    }

    private Ast.FunctionDeclaration constructorAsFunction(String className) {
        int line = peek().getLine();
        consume("BUILD_BOT", "Expected BUILD_BOT constructor.");
        if (check(TokenType.IDENTIFIER)) advance();
        consume("(", "Expected '(' after constructor name.");
        consume(")", "Expected ')' after constructor parameters.");
        Ast.Block body = block();
        return new Ast.FunctionDeclaration("VOID", "BUILD_BOT_" + className, new ArrayList<>(), body, false, line);
    }

    private Ast.FunctionDeclaration functionDeclaration(boolean override) {
        int line = peek().getLine();
        consume("ACTION", "Invalid function declaration. Expected ACTION.");
        String returnType = "VOID";
        if (checkType()) returnType = advance().getLexeme();
        Token name = consume(TokenType.IDENTIFIER, "Invalid function declaration. Expected function name.");
        consume("(", "Invalid function declaration. Expected '(' after function name.");
        List<Ast.Parameter> parameters = new ArrayList<>();
        if (!check(")")) {
            do {
                Token type = consume(TokenType.DATATYPE, "Expected parameter datatype.");
                Token paramName = consume(TokenType.IDENTIFIER, "Expected parameter name.");
                parameters.add(new Ast.Parameter(type.getLexeme(), paramName.getLexeme()));
            } while (match(","));
        }
        consume(")", "Missing ')' after function parameters.");
        Ast.Block body = block();
        return new Ast.FunctionDeclaration(returnType, name.getLexeme(), parameters, body, override, line);
    }

    private Ast.VarDeclaration varDeclaration(boolean requireSemicolon) {
        Token type = consume(TokenType.DATATYPE, "Expected datatype.");
        Token name = consume(TokenType.IDENTIFIER, "Expected variable name.");
        boolean array = false;
        if (match("[")) {
            consume("]", "Expected ']' after array datatype.");
            array = true;
        }
        Ast.Expression initializer = null;
        if (match("=")) initializer = expression();
        if (requireSemicolon) consume(";", "Missing semicolon after variable declaration.");
        return new Ast.VarDeclaration(type.getLexeme(), name.getLexeme(), array, initializer, type.getLine());
    }

    private Ast.ObjectDeclaration objectDeclaration() {
        Token start = consume("BOT_OBJECT", "Expected BOT_OBJECT.");
        Token className = consume(TokenType.IDENTIFIER, "Expected class name in object declaration.");
        Token objectName = consume(TokenType.IDENTIFIER, "Expected object variable name.");
        if (match("=")) {
            consume("BUILD_BOT", "Incorrect object creation. Expected BUILD_BOT.");
            if (check(TokenType.IDENTIFIER)) advance();
            consume("(", "Expected '(' after BUILD_BOT.");
            consume(")", "Expected ')' after BUILD_BOT.");
        }
        consume(";", "Missing semicolon after object declaration.");
        return new Ast.ObjectDeclaration(className.getLexeme(), objectName.getLexeme(), start.getLine());
    }

    private Ast.Statement statement() {
        if (match("{")) return finishBlock(previous().getLine());
        if (match("DISPLAY")) return displayStatement();
        if (match("SENSE")) return ifStatement();
        if (match("PATROL")) return whileStatement();
        if (match("CYCLE")) return forStatement();
        if (match("EXECUTE")) return doUntilStatement();
        if (match("SEND_BACK")) return returnStatement();
        if (checkType(TokenType.ROBOT_COMMAND)) return robotStatement();
        return expressionOrAssignmentStatement();
    }

    private Ast.Block block() {
        consume("{", "Missing opening bracket '{' before block.");
        return finishBlock(previous().getLine());
    }

    private Ast.Block finishBlock(int line) {
        List<Ast.Statement> statements = new ArrayList<>();
        while (!check("}") && !isAtEnd()) {
            Ast.Statement declaration = declaration();
            if (declaration != null) statements.add(declaration);
        }
        consume("}", "Missing closing bracket '}' after block.");
        return new Ast.Block(statements, line);
    }

    private Ast.Statement displayStatement() {
        Token start = previous();
        consume("(", "Expected '(' after DISPLAY.");
        Ast.Expression value = expression();
        consume(")", "Expected ')' after DISPLAY expression.");
        consume(";", "Missing semicolon after DISPLAY statement.");
        return new Ast.Display(value, start.getLine());
    }

    private Ast.Statement ifStatement() {
        Token start = previous();
        consume("(", "Invalid conditional syntax. Expected '(' after SENSE.");
        Ast.Expression condition = expression();
        consume(")", "Invalid conditional syntax. Expected ')' after condition.");
        Ast.Statement thenBranch = statement();
        Ast.Statement elseBranch = null;
        if (match("OTHERWISE")) elseBranch = statement();
        return new Ast.IfStatement(condition, thenBranch, elseBranch, start.getLine());
    }

    private Ast.Statement whileStatement() {
        Token start = previous();
        consume("(", "Invalid loop syntax. Expected '(' after PATROL.");
        Ast.Expression condition = expression();
        consume(")", "Invalid loop syntax. Expected ')' after condition.");
        return new Ast.WhileStatement(condition, statement(), start.getLine());
    }

    private Ast.Statement forStatement() {
        Token start = previous();
        consume("(", "Invalid loop syntax. Expected '(' after CYCLE.");
        Ast.Statement initializer = null;
        if (checkType()) initializer = varDeclaration(false);
        else if (!check(";")) initializer = assignmentNoSemicolon();
        consume(";", "Invalid loop syntax. Expected ';' after initializer.");
        Ast.Expression condition = check(";") ? new Ast.Literal(true, "BOOL", start.getLine()) : expression();
        consume(";", "Invalid loop syntax. Expected ';' after condition.");
        Ast.Assignment update = null;
        if (!check(")")) update = assignmentNoSemicolon();
        consume(")", "Invalid loop syntax. Expected ')' after update.");
        return new Ast.ForStatement(initializer, condition, update, statement(), start.getLine());
    }

    private Ast.Statement doUntilStatement() {
        Token start = previous();
        Ast.Statement body = statement();
        consume("UNTIL", "Invalid do-until syntax. Expected UNTIL after EXECUTE body.");
        consume("(", "Expected '(' after UNTIL.");
        Ast.Expression condition = expression();
        consume(")", "Expected ')' after UNTIL condition.");
        consume(";", "Missing semicolon after UNTIL statement.");
        return new Ast.DoUntilStatement(body, condition, start.getLine());
    }

    private Ast.Statement returnStatement() {
        Token start = previous();
        Ast.Expression value = check(";") ? null : expression();
        consume(";", "Missing semicolon after SEND_BACK.");
        return new Ast.ReturnStatement(value, start.getLine());
    }

    private Ast.Statement robotStatement() {
        Token first = advance();
        String command = first.getLexeme();
        Ast.Expression argument = null;
        if ("MOVE".equals(command)) {
            Token direction = consume(TokenType.ROBOT_COMMAND, "Expected FORWARD or BACK after MOVE.");
            command += "_" + direction.getLexeme();
            argument = expression();
        } else if ("TURN".equals(command)) {
            Token direction = consume(TokenType.ROBOT_COMMAND, "Expected LEFT or RIGHT after TURN.");
            command += "_" + direction.getLexeme();
            argument = expression();
        } else if ("WAIT".equals(command)) {
            argument = expression();
        } else if ("SET_SPEED".equals(command)) {
            if (match("(")) {
                argument = expression();
                consume(")", "Expected ')' after SET_SPEED argument.");
            } else {
                argument = expression();
            }
        }
        consume(";", "Missing semicolon after robot command.");
        return new Ast.RobotCommand(command, argument, first.getLine());
    }

    private Ast.Statement expressionOrAssignmentStatement() {
        if (check(TokenType.IDENTIFIER) && checkNext("=")) {
            Ast.Assignment assignment = assignmentNoSemicolon();
            consume(";", "Missing semicolon after assignment.");
            return assignment;
        }
        Ast.Expression expression = expression();
        consume(";", "Missing semicolon after statement.");
        return new Ast.ExpressionStatement(expression, expression.line());
    }

    private Ast.Assignment assignmentNoSemicolon() {
        Token name = consume(TokenType.IDENTIFIER, "Expected variable name.");
        consume("=", "Expected '=' in assignment.");
        return new Ast.Assignment(name.getLexeme(), expression(), name.getLine());
    }

    private Ast.Expression expression() {
        return or();
    }

    private Ast.Expression or() {
        Ast.Expression expr = and();
        while (match("||")) {
            Token operator = previous();
            expr = new Ast.Binary(expr, operator.getLexeme(), and(), operator.getLine());
        }
        return expr;
    }

    private Ast.Expression and() {
        Ast.Expression expr = equality();
        while (match("&&")) {
            Token operator = previous();
            expr = new Ast.Binary(expr, operator.getLexeme(), equality(), operator.getLine());
        }
        return expr;
    }

    private Ast.Expression equality() {
        Ast.Expression expr = comparison();
        while (match("!=") || match("==")) {
            Token operator = previous();
            expr = new Ast.Binary(expr, operator.getLexeme(), comparison(), operator.getLine());
        }
        return expr;
    }

    private Ast.Expression comparison() {
        Ast.Expression expr = term();
        while (match(">") || match(">=") || match("<") || match("<=")) {
            Token operator = previous();
            expr = new Ast.Binary(expr, operator.getLexeme(), term(), operator.getLine());
        }
        return expr;
    }

    private Ast.Expression term() {
        Ast.Expression expr = factor();
        while (match("-") || match("+")) {
            Token operator = previous();
            expr = new Ast.Binary(expr, operator.getLexeme(), factor(), operator.getLine());
        }
        return expr;
    }

    private Ast.Expression factor() {
        Ast.Expression expr = unary();
        while (match("/") || match("*") || match("%")) {
            Token operator = previous();
            expr = new Ast.Binary(expr, operator.getLexeme(), unary(), operator.getLine());
        }
        return expr;
    }

    private Ast.Expression unary() {
        if (match("!") || match("-")) {
            Token operator = previous();
            return new Ast.Unary(operator.getLexeme(), unary(), operator.getLine());
        }
        return primary();
    }

    private Ast.Expression primary() {
        if (match("FALSE")) return new Ast.Literal(false, "BOOL", previous().getLine());
        if (match("TRUE")) return new Ast.Literal(true, "BOOL", previous().getLine());
        if (match(TokenType.NUMBER)) {
            String value = previous().getLexeme();
            if (value.contains(".")) return new Ast.Literal(Double.parseDouble(value), "DECIMAL", previous().getLine());
            return new Ast.Literal(Integer.parseInt(value), "NUM", previous().getLine());
        }
        if (match(TokenType.STRING)) return new Ast.Literal(previous().getLexeme(), "TEXT", previous().getLine());
        if (match("SCAN")) {
            consume("(", "Expected '(' after SCAN.");
            consume(")", "Expected ')' after SCAN.");
            return new Ast.Call("SCAN", new ArrayList<>(), previous().getLine());
        }
        if (match(TokenType.IDENTIFIER)) {
            Token name = previous();
            if (match("(")) {
                List<Ast.Expression> arguments = new ArrayList<>();
                if (!check(")")) {
                    do arguments.add(expression()); while (match(","));
                }
                consume(")", "Expected ')' after function arguments.");
                return new Ast.Call(name.getLexeme(), arguments, name.getLine());
            }
            return new Ast.Variable(name.getLexeme(), name.getLine());
        }
        if (match("[")) {
            Ast.ArrayLiteral literal = new Ast.ArrayLiteral(previous().getLine());
            if (!check("]")) {
                do literal.elements.add(expression()); while (match(","));
            }
            consume("]", "Expected ']' after array literal.");
            return literal;
        }
        if (match("(")) {
            Ast.Expression expr = expression();
            consume(")", "Expected ')' after expression.");
            return expr;
        }
        throw error(peek(), "Invalid statement or expression near '" + peek().getLexeme() + "'.");
    }

    private boolean match(String lexeme) {
        if (check(lexeme)) {
            advance();
            return true;
        }
        return false;
    }

    private boolean match(TokenType type) {
        if (check(type)) {
            advance();
            return true;
        }
        return false;
    }

    private boolean matchType(TokenType type) {
        return match(type);
    }

    private Token consume(String lexeme, String message) {
        if (check(lexeme)) return advance();
        throw error(peek(), message);
    }

    private Token consume(TokenType type, String message) {
        if (check(type)) return advance();
        throw error(peek(), message);
    }

    private boolean check(String lexeme) {
        if (isAtEnd()) return false;
        return peek().getLexeme().equals(lexeme);
    }

    private boolean check(TokenType type) {
        if (isAtEnd()) return false;
        return peek().getType() == type;
    }

    private boolean checkType() {
        return check(TokenType.DATATYPE);
    }

    private boolean checkType(TokenType tokenType) {
        return check(tokenType);
    }

    private boolean checkNext(String lexeme) {
        if (current + 1 >= tokens.size()) return false;
        return tokens.get(current + 1).getLexeme().equals(lexeme);
    }

    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    private boolean isAtEnd() {
        return peek().getType() == TokenType.EOF;
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    private ParseException error(Token token, String message) {
        errorHandler.report(getComponentName(), message, token);
        return new ParseException();
    }

    private void synchronize() {
        advance();
        while (!isAtEnd()) {
            if (previous().getLexeme().equals(";")) return;
            switch (peek().getLexeme()) {
                case "BOT_CLASS":
                case "ACTION":
                case "NUM":
                case "DECIMAL":
                case "TEXT":
                case "SIGNAL":
                case "BOOL":
                case "DISPLAY":
                case "SENSE":
                case "PATROL":
                case "CYCLE":
                case "EXECUTE":
                    return;
                default:
                    advance();
            }
        }
    }

    private static final class ParseException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
