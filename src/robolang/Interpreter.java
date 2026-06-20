package robolang;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public final class Interpreter extends CompilerComponent implements Analyzer<Ast.Program, List<String>> {
    private final Map<String, Ast.FunctionDeclaration> functions;
    private final Deque<Map<String, Object>> environments = new ArrayDeque<>();
    private final List<String> output = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);

    public Interpreter(ErrorHandler errorHandler, Map<String, Ast.FunctionDeclaration> functions) {
        super("Interpreter", errorHandler);
        this.functions = functions;
        environments.push(new HashMap<>());
    }

    @Override
    public List<String> analyze(Ast.Program input) {
        for (Ast.Statement statement : input.statements) {
            if (!(statement instanceof Ast.FunctionDeclaration) && !(statement instanceof Ast.ClassDeclaration)) {
                execute(statement);
            }
        }
        return new ArrayList<>(output);
    }

    private void execute(Ast.Statement statement) {
        if (statement instanceof Ast.VarDeclaration) executeVar((Ast.VarDeclaration) statement);
        else if (statement instanceof Ast.ObjectDeclaration) environments.peek().put(((Ast.ObjectDeclaration) statement).objectName, "<object:" + ((Ast.ObjectDeclaration) statement).className + ">");
        else if (statement instanceof Ast.Assignment) assign(((Ast.Assignment) statement).name, evaluate(((Ast.Assignment) statement).value));
        else if (statement instanceof Ast.Display) emit(stringify(evaluate(((Ast.Display) statement).expression)));
        else if (statement instanceof Ast.IfStatement) executeIf((Ast.IfStatement) statement);
        else if (statement instanceof Ast.WhileStatement) executeWhile((Ast.WhileStatement) statement);
        else if (statement instanceof Ast.ForStatement) executeFor((Ast.ForStatement) statement);
        else if (statement instanceof Ast.DoUntilStatement) executeDoUntil((Ast.DoUntilStatement) statement);
        else if (statement instanceof Ast.ReturnStatement) throw new ReturnValue(((Ast.ReturnStatement) statement).value == null ? null : evaluate(((Ast.ReturnStatement) statement).value));
        else if (statement instanceof Ast.RobotCommand) executeRobot((Ast.RobotCommand) statement);
        else if (statement instanceof Ast.ExpressionStatement) evaluate(((Ast.ExpressionStatement) statement).expression);
        else if (statement instanceof Ast.Block) executeBlock((Ast.Block) statement);
    }

    private void executeVar(Ast.VarDeclaration declaration) {
        Object value = defaultValue(declaration.type);
        if (declaration.initializer != null) value = evaluate(declaration.initializer);
        environments.peek().put(declaration.name, value);
    }

    private void executeBlock(Ast.Block block) {
        environments.push(new HashMap<>());
        try {
            for (Ast.Statement statement : block.statements) execute(statement);
        } finally {
            environments.pop();
        }
    }

    private void executeIf(Ast.IfStatement statement) {
        if (truthy(evaluate(statement.condition))) execute(statement.thenBranch);
        else if (statement.elseBranch != null) execute(statement.elseBranch);
    }

    private void executeWhile(Ast.WhileStatement statement) {
        int guard = 0;
        while (truthy(evaluate(statement.condition))) {
            execute(statement.body);
            if (++guard > 100000) throw new RuntimeException("Loop guard stopped a likely infinite PATROL loop.");
        }
    }

    private void executeFor(Ast.ForStatement statement) {
        environments.push(new HashMap<>());
        try {
            if (statement.initializer != null) execute(statement.initializer);
            int guard = 0;
            while (truthy(evaluate(statement.condition))) {
                execute(statement.body);
                if (statement.update != null) execute(statement.update);
                if (++guard > 100000) throw new RuntimeException("Loop guard stopped a likely infinite CYCLE loop.");
            }
        } finally {
            environments.pop();
        }
    }

    private void executeDoUntil(Ast.DoUntilStatement statement) {
        int guard = 0;
        do {
            execute(statement.body);
            if (++guard > 100000) throw new RuntimeException("Loop guard stopped a likely infinite EXECUTE loop.");
        } while (!truthy(evaluate(statement.condition)));
    }

    private void executeRobot(Ast.RobotCommand command) {
        Object argument = command.argument == null ? null : evaluate(command.argument);
        switch (command.command) {
            case "MOVE_FORWARD":
                emit("Robot moved forward " + stringify(argument) + " units");
                break;
            case "MOVE_BACK":
                emit("Robot moved back " + stringify(argument) + " units");
                break;
            case "TURN_LEFT":
                emit("Robot turned left " + stringify(argument) + " degrees");
                break;
            case "TURN_RIGHT":
                emit("Robot turned right " + stringify(argument) + " degrees");
                break;
            case "STOP":
                emit("Robot stopped");
                break;
            case "WAIT":
                emit("Robot waited " + stringify(argument) + " seconds");
                break;
            case "SET_SPEED":
                emit("Robot speed set to " + stringify(argument));
                break;
            default:
                emit("Robot executed " + command.command);
                break;
        }
    }

    private Object evaluate(Ast.Expression expression) {
        if (expression instanceof Ast.Literal) return ((Ast.Literal) expression).value;
        if (expression instanceof Ast.Variable) return get(((Ast.Variable) expression).name);
        if (expression instanceof Ast.ArrayLiteral) {
            List<Object> values = new ArrayList<>();
            for (Ast.Expression element : ((Ast.ArrayLiteral) expression).elements) values.add(evaluate(element));
            return values;
        }
        if (expression instanceof Ast.Unary) {
            Ast.Unary unary = (Ast.Unary) expression;
            Object value = evaluate(unary.expression);
            if ("!".equals(unary.operator)) return !truthy(value);
            if ("-".equals(unary.operator)) return -toDouble(value);
        }
        if (expression instanceof Ast.Binary) return evaluateBinary((Ast.Binary) expression);
        if (expression instanceof Ast.Call) return call((Ast.Call) expression);
        return null;
    }

    private Object evaluateBinary(Ast.Binary binary) {
        Object left = evaluate(binary.left);
        Object right = evaluate(binary.right);
        switch (binary.operator) {
            case "+":
                if (left instanceof String || right instanceof String) return stringify(left) + stringify(right);
                return numericResult(left, right, toDouble(left) + toDouble(right));
            case "-":
                return numericResult(left, right, toDouble(left) - toDouble(right));
            case "*":
                return numericResult(left, right, toDouble(left) * toDouble(right));
            case "/":
                return toDouble(left) / toDouble(right);
            case "%":
                return numericResult(left, right, toDouble(left) % toDouble(right));
            case ">":
                return toDouble(left) > toDouble(right);
            case ">=":
                return toDouble(left) >= toDouble(right);
            case "<":
                return toDouble(left) < toDouble(right);
            case "<=":
                return toDouble(left) <= toDouble(right);
            case "==":
                return left == null ? right == null : left.equals(right);
            case "!=":
                return !(left == null ? right == null : left.equals(right));
            case "&&":
                return truthy(left) && truthy(right);
            case "||":
                return truthy(left) || truthy(right);
            default:
                return null;
        }
    }

    private Object call(Ast.Call call) {
        if ("SCAN".equals(call.name)) return scanner.nextLine();
        Ast.FunctionDeclaration function = functions.get(call.name);
        List<Object> args = new ArrayList<>();
        for (Ast.Expression expression : call.arguments) args.add(evaluate(expression));
        environments.push(new HashMap<>());
        try {
            for (int i = 0; i < function.parameters.size(); i++) {
                environments.peek().put(function.parameters.get(i).name, args.get(i));
            }
            for (Ast.Statement statement : function.body.statements) execute(statement);
        } catch (ReturnValue value) {
            return value.value;
        } finally {
            environments.pop();
        }
        return null;
    }

    private Object numericResult(Object left, Object right, double value) {
        if (left instanceof Integer && right instanceof Integer && value == Math.rint(value)) return (int) value;
        return value;
    }

    private Object defaultValue(String type) {
        switch (type) {
            case "NUM":
                return 0;
            case "DECIMAL":
                return 0.0;
            case "TEXT":
            case "SIGNAL":
                return "";
            case "BOOL":
                return false;
            default:
                return null;
        }
    }

    private Object get(String name) {
        for (Map<String, Object> environment : environments) {
            if (environment.containsKey(name)) return environment.get(name);
        }
        throw new RuntimeException("Runtime variable not found: " + name);
    }

    private void assign(String name, Object value) {
        for (Map<String, Object> environment : environments) {
            if (environment.containsKey(name)) {
                environment.put(name, value);
                return;
            }
        }
        throw new RuntimeException("Runtime variable not found: " + name);
    }

    private boolean truthy(Object value) {
        if (value == null) return false;
        if (value instanceof Boolean) return (Boolean) value;
        if (value instanceof Number) return ((Number) value).doubleValue() != 0.0;
        return true;
    }

    private double toDouble(Object value) {
        return ((Number) value).doubleValue();
    }

    private String stringify(Object value) {
        if (value == null) return "null";
        if (value instanceof Double) {
            double d = (Double) value;
            if (d == Math.rint(d)) return Integer.toString((int) d);
        }
        return String.valueOf(value);
    }

    private void emit(String line) {
        output.add(line);
        System.out.println(line);
    }

    private static final class ReturnValue extends RuntimeException {
        private static final long serialVersionUID = 1L;
        private final Object value;

        private ReturnValue(Object value) {
            this.value = value;
        }
    }
}
