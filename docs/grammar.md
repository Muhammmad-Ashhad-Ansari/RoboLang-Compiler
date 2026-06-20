# RoboLang Grammar

This grammar is implemented manually by SyntaxAnalyzer.java.

\`\`\`ebnf
program        = { declaration } EOF ;
declaration    = classDecl | functionDecl | varDecl | objectDecl | statement ;

classDecl      = [ "ABSTRACT_BOT" ] ( "BOT_CLASS" | "BOT_INTERFACE" ) IDENTIFIER
                 [ "EXTENDS_BOT" IDENTIFIER ] "{" { classMember } "}" ;
classMember    = [ access ] ( varDecl | functionDecl | redefineDecl | constructorDecl ) ;
access         = "OPEN_ACCESS" | "HIDDEN_ACCESS" | "SHIELD_ACCESS" ;
constructorDecl= "BUILD_BOT" [ IDENTIFIER ] "(" ")" block ;

functionDecl   = "ACTION" [ datatype ] IDENTIFIER "(" [ parameters ] ")" block ;
redefineDecl   = "REDEFINE_ACTION" functionDecl ;
parameters     = datatype IDENTIFIER { "," datatype IDENTIFIER } ;

objectDecl     = "BOT_OBJECT" IDENTIFIER IDENTIFIER
                 [ "=" "BUILD_BOT" [ IDENTIFIER ] "(" ")" ] ";" ;
varDecl        = datatype IDENTIFIER [ "[]" ] [ "=" expression ] ";" ;
datatype       = "NUM" | "DECIMAL" | "TEXT" | "SIGNAL" | "BOOL" | "VOID" ;

statement      = block | displayStmt | ifStmt | whileStmt | forStmt | doUntilStmt
                 | returnStmt | robotStmt | assignment | expressionStmt ;
block          = "{" { declaration } "}" ;
displayStmt    = "DISPLAY" "(" expression ")" ";" ;
ifStmt         = "SENSE" "(" expression ")" statement [ "OTHERWISE" statement ] ;
whileStmt      = "PATROL" "(" expression ")" statement ;
forStmt        = "CYCLE" "(" [ varDeclNoSemi | assignmentNoSemi ] ";"
                 [ expression ] ";" [ assignmentNoSemi ] ")" statement ;
doUntilStmt    = "EXECUTE" statement "UNTIL" "(" expression ")" ";" ;
returnStmt     = "SEND_BACK" [ expression ] ";" ;
robotStmt      = "MOVE" ( "FORWARD" | "BACK" ) expression ";"
               | "TURN" ( "LEFT" | "RIGHT" ) expression ";"
               | "STOP" ";"
               | "WAIT" expression ";"
               | "SET_SPEED" [ "(" ] expression [ ")" ] ";" ;
assignment     = IDENTIFIER "=" expression ";" ;
expressionStmt = expression ";" ;

expression     = or ;
or             = and { "||" and } ;
and            = equality { "&&" equality } ;
equality       = comparison { ( "==" | "!=" ) comparison } ;
comparison     = term { ( ">" | ">=" | "<" | "<=" ) term } ;
term           = factor { ( "+" | "-" ) factor } ;
factor         = unary { ( "*" | "/" | "%" ) unary } ;
unary          = ( "!" | "-" ) unary | primary ;
primary        = NUMBER | STRING | "TRUE" | "FALSE" | IDENTIFIER
               | IDENTIFIER "(" [ arguments ] ")"
               | "SCAN" "(" ")" | arrayLiteral | "(" expression ")" ;
arrayLiteral   = "[" [ expression { "," expression } ] "]" ;
arguments      = expression { "," expression } ;
\`\`\`

# FIRST/FOLLOW Summary

| Non-terminal | FIRST | FOLLOW |
| --- | --- | --- |
| program | BOT_CLASS, ABSTRACT_BOT, ACTION, datatype, BOT_OBJECT, statement starters, EOF | EOF |
| declaration | BOT_CLASS, BOT_INTERFACE, ABSTRACT_BOT, ACTION, REDEFINE_ACTION, datatype, BOT_OBJECT, statement starters | EOF, } |
| statement | {, DISPLAY, SENSE, PATROL, CYCLE, EXECUTE, SEND_BACK, robot command, IDENTIFIER, literals, ( | EOF, } |
| expression | NUMBER, STRING, TRUE, FALSE, IDENTIFIER, SCAN, [, (, !, - | ), ], comma, ; |
| robotStmt | MOVE, TURN, STOP, WAIT, SET_SPEED | declaration starters, statement starters, } |

The parser uses recursive descent with precedence functions, so expression ambiguity is removed by the call order from or down to primary.
