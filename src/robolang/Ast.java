package robolang;

import java.util.ArrayList;
import java.util.List;

public final class Ast {
    private Ast() {
    }

    public interface Node {
        int line();
    }

    public interface Statement extends Node {
    }

    public interface Expression extends Node {
    }

    public static final class Program implements Node {
        public final List<Statement> statements;

        public Program(List<Statement> statements) {
            this.statements = statements;
        }

        @Override
        public int line() {
            return statements.isEmpty() ? 1 : statements.get(0).line();
        }
    }

    public static final class Block implements Statement {
        public final List<Statement> statements;
        private final int line;

        public Block(List<Statement> statements, int line) {
            this.statements = statements;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class VarDeclaration implements Statement {
        public final String type;
        public final String name;
        public final boolean array;
        public final Expression initializer;
        private final int line;

        public VarDeclaration(String type, String name, boolean array, Expression initializer, int line) {
            this.type = type;
            this.name = name;
            this.array = array;
            this.initializer = initializer;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class ObjectDeclaration implements Statement {
        public final String className;
        public final String objectName;
        private final int line;

        public ObjectDeclaration(String className, String objectName, int line) {
            this.className = className;
            this.objectName = objectName;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class Assignment implements Statement {
        public final String name;
        public final Expression value;
        private final int line;

        public Assignment(String name, Expression value, int line) {
            this.name = name;
            this.value = value;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class Display implements Statement {
        public final Expression expression;
        private final int line;

        public Display(Expression expression, int line) {
            this.expression = expression;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class IfStatement implements Statement {
        public final Expression condition;
        public final Statement thenBranch;
        public final Statement elseBranch;
        private final int line;

        public IfStatement(Expression condition, Statement thenBranch, Statement elseBranch, int line) {
            this.condition = condition;
            this.thenBranch = thenBranch;
            this.elseBranch = elseBranch;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class WhileStatement implements Statement {
        public final Expression condition;
        public final Statement body;
        private final int line;

        public WhileStatement(Expression condition, Statement body, int line) {
            this.condition = condition;
            this.body = body;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class ForStatement implements Statement {
        public final Statement initializer;
        public final Expression condition;
        public final Assignment update;
        public final Statement body;
        private final int line;

        public ForStatement(Statement initializer, Expression condition, Assignment update, Statement body, int line) {
            this.initializer = initializer;
            this.condition = condition;
            this.update = update;
            this.body = body;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class DoUntilStatement implements Statement {
        public final Statement body;
        public final Expression condition;
        private final int line;

        public DoUntilStatement(Statement body, Expression condition, int line) {
            this.body = body;
            this.condition = condition;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class FunctionDeclaration implements Statement {
        public final String returnType;
        public final String name;
        public final List<Parameter> parameters;
        public final Block body;
        public final boolean override;
        private final int line;

        public FunctionDeclaration(String returnType, String name, List<Parameter> parameters, Block body, boolean override, int line) {
            this.returnType = returnType;
            this.name = name;
            this.parameters = parameters;
            this.body = body;
            this.override = override;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class Parameter {
        public final String type;
        public final String name;

        public Parameter(String type, String name) {
            this.type = type;
            this.name = name;
        }
    }

    public static final class ReturnStatement implements Statement {
        public final Expression value;
        private final int line;

        public ReturnStatement(Expression value, int line) {
            this.value = value;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class ClassDeclaration implements Statement {
        public final String name;
        public final String parent;
        public final boolean abstractClass;
        public final boolean interfaceType;
        public final List<Statement> members;
        private final int line;

        public ClassDeclaration(String name, String parent, boolean abstractClass, boolean interfaceType, List<Statement> members, int line) {
            this.name = name;
            this.parent = parent;
            this.abstractClass = abstractClass;
            this.interfaceType = interfaceType;
            this.members = members;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class RobotCommand implements Statement {
        public final String command;
        public final Expression argument;
        private final int line;

        public RobotCommand(String command, Expression argument, int line) {
            this.command = command;
            this.argument = argument;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class ExpressionStatement implements Statement {
        public final Expression expression;
        private final int line;

        public ExpressionStatement(Expression expression, int line) {
            this.expression = expression;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class Literal implements Expression {
        public final Object value;
        public final String type;
        private final int line;

        public Literal(Object value, String type, int line) {
            this.value = value;
            this.type = type;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class Variable implements Expression {
        public final String name;
        private final int line;

        public Variable(String name, int line) {
            this.name = name;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class Binary implements Expression {
        public final Expression left;
        public final String operator;
        public final Expression right;
        private final int line;

        public Binary(Expression left, String operator, Expression right, int line) {
            this.left = left;
            this.operator = operator;
            this.right = right;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class Unary implements Expression {
        public final String operator;
        public final Expression expression;
        private final int line;

        public Unary(String operator, Expression expression, int line) {
            this.operator = operator;
            this.expression = expression;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class Call implements Expression {
        public final String name;
        public final List<Expression> arguments;
        private final int line;

        public Call(String name, List<Expression> arguments, int line) {
            this.name = name;
            this.arguments = arguments;
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }

    public static final class ArrayLiteral implements Expression {
        public final List<Expression> elements = new ArrayList<>();
        private final int line;

        public ArrayLiteral(int line) {
            this.line = line;
        }

        @Override
        public int line() {
            return line;
        }
    }
}
