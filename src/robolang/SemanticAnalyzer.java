package robolang;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class SemanticAnalyzer extends CompilerComponent implements Analyzer<Ast.Program, Ast.Program> {
    private final SymbolTable symbolTable = new SymbolTable();
    private final Map<String, Ast.FunctionDeclaration> functions = new HashMap<>();
    private final Set<String> classes = new HashSet<>();
    private String currentFunctionReturnType;

    public SemanticAnalyzer(ErrorHandler errorHandler) {
        super("Semantic Analyzer", errorHandler);
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }

    public Map<String, Ast.FunctionDeclaration> getFunctions() {
        return functions;
    }

    @Override
    public Ast.Program analyze(Ast.Program input) {
        predeclare(input);
        for (Ast.Statement statement : input.statements) analyzeStatement(statement);
        return input;
    }

    private void predeclare(Ast.Program program) {
        for (Ast.Statement statement : program.statements) {
            if (statement instanceof Ast.ClassDeclaration) {
                Ast.ClassDeclaration klass = (Ast.ClassDeclaration) statement;
                if (!classes.add(klass.name)) error(klass.line(), "Duplicate class declaration: " + klass.name);
                if (!symbolTable.declare(new Symbol(klass.name, klass.interfaceType ? "INTERFACE" : "CLASS", Symbol.Kind.CLASS))) {
                    error(klass.line(), "Duplicate class symbol: " + klass.name);
                }
            } else if (statement instanceof Ast.FunctionDeclaration) {
                Ast.FunctionDeclaration function = (Ast.FunctionDeclaration) statement;
                if (functions.containsKey(function.name)) error(function.line(), "Duplicate function declaration: " + function.name);
                functions.put(function.name, function);
                symbolTable.declare(new Symbol(function.name, function.returnType, Symbol.Kind.FUNCTION));
            }
        }
    }

    private void analyzeStatement(Ast.Statement statement) {
        if (statement instanceof Ast.VarDeclaration) analyzeVar((Ast.VarDeclaration) statement);
        else if (statement instanceof Ast.ObjectDeclaration) analyzeObject((Ast.ObjectDeclaration) statement);
        else if (statement instanceof Ast.Assignment) analyzeAssignment((Ast.Assignment) statement);
        else if (statement instanceof Ast.Display) expressionType(((Ast.Display) statement).expression);
        else if (statement instanceof Ast.IfStatement) analyzeIf((Ast.IfStatement) statement);
        else if (statement instanceof Ast.WhileStatement) analyzeWhile((Ast.WhileStatement) statement);
        else if (statement instanceof Ast.ForStatement) analyzeFor((Ast.ForStatement) statement);
        else if (statement instanceof Ast.DoUntilStatement) analyzeDoUntil((Ast.DoUntilStatement) statement);
        else if (statement instanceof Ast.FunctionDeclaration) analyzeFunction((Ast.FunctionDeclaration) statement);
        else if (statement instanceof Ast.ReturnStatement) analyzeReturn((Ast.ReturnStatement) statement);
        else if (statement instanceof Ast.ClassDeclaration) analyzeClass((Ast.ClassDeclaration) statement);
        else if (statement instanceof Ast.RobotCommand) {
            Ast.RobotCommand robot = (Ast.RobotCommand) statement;
            if (robot.argument != null && !isNumeric(expressionType(robot.argument))) error(robot.line(), "Robot command argument must be numeric.");
        } else if (statement instanceof Ast.ExpressionStatement) expressionType(((Ast.ExpressionStatement) statement).expression);
        else if (statement instanceof Ast.Block) analyzeBlock((Ast.Block) statement);
    }

    private void analyzeBlock(Ast.Block block) {
        symbolTable.enterScope();
        for (Ast.Statement statement : block.statements) analyzeStatement(statement);
        symbolTable.exitScope();
    }

    private void analyzeVar(Ast.VarDeclaration declaration) {
        if (!symbolTable.declare(new Symbol(declaration.name, declaration.type, Symbol.Kind.VARIABLE))) {
            error(declaration.line(), "Duplicate declaration: " + declaration.name);
        }
        if (declaration.initializer != null) {
            String valueType = expressionType(declaration.initializer);
            if (!compatible(declaration.type, valueType)) {
                error(declaration.line(), "Type mismatch. Cannot assign " + valueType + " to " + declaration.type + " variable " + declaration.name);
            }
        }
    }

    private void analyzeObject(Ast.ObjectDeclaration declaration) {
        if (!classes.contains(declaration.className)) {
            error(declaration.line(), "Undefined class in object creation: " + declaration.className);
        }
        if (!symbolTable.declare(new Symbol(declaration.objectName, declaration.className, Symbol.Kind.OBJECT))) {
            error(declaration.line(), "Duplicate object declaration: " + declaration.objectName);
        }
    }

    private void analyzeAssignment(Ast.Assignment assignment) {
        Symbol symbol = symbolTable.resolve(assignment.name);
        if (symbol == null) {
            error(assignment.line(), "Undeclared variable: " + assignment.name);
            expressionType(assignment.value);
            return;
        }
        String valueType = expressionType(assignment.value);
        if (!compatible(symbol.getType(), valueType)) {
            error(assignment.line(), "Type mismatch. Cannot assign " + valueType + " to " + symbol.getType() + " variable " + assignment.name);
        }
    }

    private void analyzeIf(Ast.IfStatement statement) {
        requireBool(statement.condition, statement.line(), "SENSE condition must be BOOL.");
        analyzeStatement(statement.thenBranch);
        if (statement.elseBranch != null) analyzeStatement(statement.elseBranch);
    }

    private void analyzeWhile(Ast.WhileStatement statement) {
        requireBool(statement.condition, statement.line(), "PATROL condition must be BOOL.");
        analyzeStatement(statement.body);
    }

    private void analyzeFor(Ast.ForStatement statement) {
        symbolTable.enterScope();
        if (statement.initializer != null) analyzeStatement(statement.initializer);
        requireBool(statement.condition, statement.line(), "CYCLE condition must be BOOL.");
        if (statement.update != null) analyzeAssignment(statement.update);
        analyzeStatement(statement.body);
        symbolTable.exitScope();
    }

    private void analyzeDoUntil(Ast.DoUntilStatement statement) {
        analyzeStatement(statement.body);
        requireBool(statement.condition, statement.line(), "UNTIL condition must be BOOL.");
    }

    private void analyzeFunction(Ast.FunctionDeclaration function) {
        String previousReturn = currentFunctionReturnType;
        currentFunctionReturnType = function.returnType;
        symbolTable.enterScope();
        for (Ast.Parameter parameter : function.parameters) {
            if (!symbolTable.declare(new Symbol(parameter.name, parameter.type, Symbol.Kind.VARIABLE))) {
                error(function.line(), "Duplicate parameter: " + parameter.name);
            }
        }
        for (Ast.Statement statement : function.body.statements) analyzeStatement(statement);
        symbolTable.exitScope();
        currentFunctionReturnType = previousReturn;
    }

    private void analyzeReturn(Ast.ReturnStatement statement) {
        if (currentFunctionReturnType == null) {
            error(statement.line(), "SEND_BACK used outside ACTION.");
            return;
        }
        String valueType = statement.value == null ? "VOID" : expressionType(statement.value);
        if (!compatible(currentFunctionReturnType, valueType)) {
            error(statement.line(), "Return type mismatch. Expected " + currentFunctionReturnType + " but found " + valueType);
        }
    }

    private void analyzeClass(Ast.ClassDeclaration klass) {
        if (klass.parent != null) {
            if (!classes.contains(klass.parent)) error(klass.line(), "Invalid inheritance. Parent class not found: " + klass.parent);
            if (klass.parent.equals(klass.name)) error(klass.line(), "Invalid inheritance. A class cannot extend itself.");
        }
        symbolTable.enterScope();
        for (Ast.Statement member : klass.members) {
            if (member instanceof Ast.FunctionDeclaration) {
                Ast.FunctionDeclaration f = (Ast.FunctionDeclaration) member;
                if (f.override && klass.parent == null) error(f.line(), "REDEFINE_ACTION requires a parent class.");
            }
            analyzeStatement(member);
        }
        symbolTable.exitScope();
    }

    private void requireBool(Ast.Expression expression, int line, String message) {
        String type = expressionType(expression);
        if (!"BOOL".equals(type)) error(line, message + " Found " + type + ".");
    }

    private String expressionType(Ast.Expression expression) {
        if (expression instanceof Ast.Literal) return ((Ast.Literal) expression).type;
        if (expression instanceof Ast.Variable) {
            Ast.Variable variable = (Ast.Variable) expression;
            Symbol symbol = symbolTable.resolve(variable.name);
            if (symbol == null) {
                error(variable.line(), "Undeclared variable: " + variable.name);
                return "UNKNOWN";
            }
            return symbol.getType();
        }
        if (expression instanceof Ast.ArrayLiteral) return "ARRAY";
        if (expression instanceof Ast.Unary) {
            Ast.Unary unary = (Ast.Unary) expression;
            String type = expressionType(unary.expression);
            if ("!".equals(unary.operator) && !"BOOL".equals(type)) error(unary.line(), "Operator ! requires BOOL.");
            if ("-".equals(unary.operator) && !isNumeric(type)) error(unary.line(), "Unary - requires NUM or DECIMAL.");
            return "!".equals(unary.operator) ? "BOOL" : type;
        }
        if (expression instanceof Ast.Call) {
            Ast.Call call = (Ast.Call) expression;
            if ("SCAN".equals(call.name)) return "TEXT";
            Ast.FunctionDeclaration function = functions.get(call.name);
            if (function == null) {
                error(call.line(), "Undefined function: " + call.name);
                return "UNKNOWN";
            }
            if (function.parameters.size() != call.arguments.size()) {
                error(call.line(), "Invalid method call. " + call.name + " expects " + function.parameters.size() + " argument(s).");
            }
            for (int i = 0; i < Math.min(function.parameters.size(), call.arguments.size()); i++) {
                String actual = expressionType(call.arguments.get(i));
                String expected = function.parameters.get(i).type;
                if (!compatible(expected, actual)) error(call.line(), "Argument " + (i + 1) + " of " + call.name + " expects " + expected + " but found " + actual);
            }
            return function.returnType;
        }
        if (expression instanceof Ast.Binary) {
            Ast.Binary binary = (Ast.Binary) expression;
            String left = expressionType(binary.left);
            String right = expressionType(binary.right);
            switch (binary.operator) {
                case "+":
                    if ("TEXT".equals(left) || "TEXT".equals(right)) return "TEXT";
                    if (isNumeric(left) && isNumeric(right)) return "DECIMAL".equals(left) || "DECIMAL".equals(right) ? "DECIMAL" : "NUM";
                    break;
                case "-":
                case "*":
                case "/":
                case "%":
                    if (isNumeric(left) && isNumeric(right)) return "DECIMAL".equals(left) || "DECIMAL".equals(right) ? "DECIMAL" : "NUM";
                    break;
                case ">":
                case ">=":
                case "<":
                case "<=":
                    if (isNumeric(left) && isNumeric(right)) return "BOOL";
                    break;
                case "==":
                case "!=":
                    if (compatible(left, right) || compatible(right, left)) return "BOOL";
                    break;
                case "&&":
                case "||":
                    if ("BOOL".equals(left) && "BOOL".equals(right)) return "BOOL";
                    break;
                default:
                    break;
            }
            error(binary.line(), "Invalid operator '" + binary.operator + "' for " + left + " and " + right);
            return "UNKNOWN";
        }
        return "UNKNOWN";
    }

    private boolean compatible(String expected, String actual) {
        if (expected.equals(actual)) return true;
        return "DECIMAL".equals(expected) && "NUM".equals(actual);
    }

    private boolean isNumeric(String type) {
        return "NUM".equals(type) || "DECIMAL".equals(type);
    }

    private void error(int line, String message) {
        errorHandler.report(getComponentName(), message, line, 1);
    }
}
