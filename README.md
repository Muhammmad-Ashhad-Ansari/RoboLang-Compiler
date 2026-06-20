# RoboLang Compiler Construction Project

RoboLang is a custom Java compiler/interpreter for an object-oriented robot-control language. It is designed as a complete educational Compiler Construction CCP with tokenizer, lexical analyzer, syntax analyzer, semantic analyzer, symbol table, error handler, and interpreter.

## Folder Structure

\`\`\`text
RoboLangCompiler/
  .classpath
  .project
  README.md
  docs/
    dfa-descriptions.md
    expected-outputs.md
    grammar.md
    keyword-table.md
    language-specification.md
    presentation-summary.md
    report-sections.md
    token-table.md
  samples/
    01_variables.robo
    02_conditionals.robo
    03_loops.robo
    04_oop.robo
    05_robot_commands.robo
    06_functions.robo
    07_arrays.robo
    08_boolean_logic.robo
    09_decimal_math.robo
    10_scan_input.robo
    11_complete_demo.robo
    error_lexical.robo
    error_syntax.robo
    error_semantic.robo
    error_duplicate_variable.robo
    error_function_arguments.robo
    error_inheritance.robo
    error_robot_command.robo
  src/robolang/
    Main.java
    Token.java
    TokenType.java
    Tokenizer.java
    LexicalAnalyzer.java
    SyntaxAnalyzer.java
    SemanticAnalyzer.java
    SymbolTable.java
    Interpreter.java
    ErrorHandler.java
    Ast.java
    CompilerComponent.java
    Analyzer.java
\`\`\`

## Run in Eclipse

1. Open Eclipse.
2. Choose File > Import > Existing Projects into Workspace.
3. Select this RoboLangCompiler folder.
4. Open `src/robolang/Main.java`.
5. Click Run.
6. In the Console, type a RoboLang program.
7. When the program is complete, type `RUN` on a new line and press Enter.
8. The compiler shows the source program, tokenizer output, lexical analysis, syntax analysis, semantic analysis, symbol table, and final interpreter output.

Example interactive input:

\`\`\`text
NUM x = 10;
NUM y = 20;
DISPLAY("Total = " + (x + y));
RUN
\`\`\`

To run a saved file instead of typing interactively, use Run Configurations and add one program argument, for example:

\`\`\`text
samples/01_variables.robo
\`\`\`

You can also run the shared launch configuration named `Run RoboLang Interactive`.

## Run from Command Line

If JDK is installed and javac is on PATH:

\`\`\`powershell
javac -d bin (Get-ChildItem -Recurse -Filter *.java -Path src | ForEach-Object { $_.FullName })
java -cp bin robolang.Main samples/05_robot_commands.robo
\`\`\`

## Compiler Pipeline

1. Source program is read from a .robo file.
2. Tokenizer generates categorized tokens.
3. Lexical analyzer validates token-level rules.
4. Syntax analyzer validates RoboLang grammar and builds an AST.
5. Semantic analyzer validates declarations, types, calls, classes, objects, and inheritance.
6. Interpreter executes the program if all previous phases pass.
7. Final output is displayed in the console.

## RoboLang Feature Coverage

- Variables and data types: NUM, DECIMAL, TEXT, SIGNAL, BOOL
- Arithmetic and logical expressions
- DISPLAY and SCAN
- SENSE/OTHERWISE conditionals
- PATROL, CYCLE, EXECUTE/UNTIL loops
- ACTION functions and SEND_BACK returns
- Arrays through array literals
- BOT_CLASS, BOT_OBJECT, EXTENDS_BOT, access modifiers, ABSTRACT_BOT, BOT_INTERFACE, REDEFINE_ACTION
- Robot commands: MOVE FORWARD, MOVE BACK, TURN LEFT, TURN RIGHT, STOP, WAIT, SET_SPEED

## Sample Programs

- `01_variables.robo`: variable declarations, arithmetic, DISPLAY
- `02_conditionals.robo`: SENSE/OTHERWISE
- `03_loops.robo`: PATROL, CYCLE, EXECUTE/UNTIL
- `04_oop.robo`: class/object syntax
- `05_robot_commands.robo`: robot command execution
- `06_functions.robo`: ACTION calls and SEND_BACK
- `07_arrays.robo`: array literals
- `08_boolean_logic.robo`: TRUE/FALSE, &&, ||
- `09_decimal_math.robo`: DECIMAL calculations
- `10_scan_input.robo`: SCAN console input
- `11_complete_demo.robo`: combined language demo
- `error_*.robo`: lexical, syntax, semantic, inheritance, duplicate declaration, argument, and robot command validation tests

## Notes

The implementation avoids external parser-generator libraries and uses manual Java code for all compiler phases. The OOP system is parsed and semantically checked for educational compiler coverage; executable behavior focuses on top-level code, functions, loops, expressions, and robot command simulation.
