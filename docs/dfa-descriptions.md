# DFA / State Machine Descriptions

## Identifier DFA

| State | Meaning | Accepting |
| --- | --- | --- |
| q0 | Start | No |
| q1 | Read a valid letter/underscore followed by letters/digits/underscores | Yes |
| qDead | Invalid identifier path | No |

| From | Input | To |
| --- | --- | --- |
| q0 | letter or underscore | q1 |
| q0 | digit or invalid symbol | qDead |
| q1 | letter, digit, underscore | q1 |
| q1 | delimiter, whitespace, operator | accept identifier |

After acceptance, the tokenizer checks whether the lexeme belongs to the keyword, datatype, access, OOP, or robot-command tables.

## Number DFA

| State | Meaning | Accepting |
| --- | --- | --- |
| q0 | Start | No |
| q1 | Integer digits | Yes |
| q2 | Decimal point seen | No |
| q3 | Fraction digits | Yes |
| qDead | Invalid number | No |

| From | Input | To |
| --- | --- | --- |
| q0 | digit | q1 |
| q1 | digit | q1 |
| q1 | . | q2 |
| q2 | digit | q3 |
| q3 | digit | q3 |
| any | second . or letter immediately after digits | qDead |

## String DFA

| State | Meaning | Accepting |
| --- | --- | --- |
| q0 | Opening quote expected | No |
| q1 | Reading string body | No |
| q2 | Closing quote reached | Yes |
| qDead | EOF before closing quote | No |

The tokenizer reports an unterminated string if EOF is reached before q2.

## Operator DFA

| State | Meaning | Accepting |
| --- | --- | --- |
| q0 | Start | No |
| q1 | Single-character operator read | Yes |
| q2 | Two-character operator read | Yes |
| qDead | Invalid operator | No |

Recognized operators are +, -, *, /, %, =, !, <, >, ==, !=, <=, >=, &&, and ||.
