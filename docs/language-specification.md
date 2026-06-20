# RoboLang Language Specification

## Purpose

RoboLang is a custom object-oriented programming language for robot-control programs. It is inspired by C, C++, and Java syntax, but uses unique compiler-construction keywords such as SENSE, PATROL, ACTION, BOT_CLASS, and MOVE FORWARD.

## File Extension

RoboLang source files use the .robo extension.

## Data Types

| Type | Meaning | Example |
| --- | --- | --- |
| NUM | Integer number | NUM x = 10; |
| DECIMAL | Floating-point number | DECIMAL speed = 4.5; |
| TEXT | String data | TEXT name = "Robo"; |
| SIGNAL | Text-like robot signal/status | SIGNAL state = "READY"; |
| BOOL | Boolean value | BOOL active = TRUE; |

## Statements

- Variable declaration: NUM x = 10;
- Assignment: x = x + 1;
- Output: DISPLAY("Hello");
- Input: TEXT name = SCAN();
- Conditional: SENSE (x > 0) { ... } OTHERWISE { ... }
- While loop: PATROL (x < 10) { ... }
- For loop: CYCLE (NUM i = 0; i < 5; i = i + 1) { ... }
- Do-until loop: EXECUTE { ... } UNTIL (done == TRUE);
- Function: ACTION NUM add(NUM a, NUM b) { SEND_BACK a + b; }

## Object-Oriented Features

Classes are declared with BOT_CLASS. Inheritance uses EXTENDS_BOT. Object declarations use BOT_OBJECT and BUILD_BOT. Access modifiers are OPEN_ACCESS, HIDDEN_ACCESS, and SHIELD_ACCESS. ABSTRACT_BOT and BOT_INTERFACE are included for abstraction/interface declarations, and REDEFINE_ACTION represents method redefinition/polymorphism.

## Robot Commands

| Command | Meaning |
| --- | --- |
| MOVE FORWARD n; | Move forward n units |
| MOVE BACK n; | Move backward n units |
| TURN LEFT n; | Turn left n degrees |
| TURN RIGHT n; | Turn right n degrees |
| STOP; | Stop robot |
| WAIT n; | Wait n seconds |
| SET_SPEED(n); | Set robot speed |

## Compiler Phases

1. Tokenizer reads characters and produces tokens.
2. Lexical analyzer validates token-level correctness.
3. Syntax analyzer validates grammar and builds the AST.
4. Semantic analyzer validates declarations, type rules, classes, functions, and object creation.
5. Interpreter executes valid programs and prints output.
