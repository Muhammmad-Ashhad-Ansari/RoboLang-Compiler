package robolang;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            runInteractiveConsole();
            return;
        }

        Path sourcePath = resolveSourcePath(args[0]);
        try {
            String source = new String(Files.readAllBytes(sourcePath), StandardCharsets.UTF_8);
            compileAndRun(source);
        } catch (IOException ex) {
            System.out.println("Could not read source file: " + sourcePath);
            System.out.println(ex.getMessage());
        }
    }

    private static void runInteractiveConsole() {
        printInteractiveInstructions();

        StringBuilder source = new StringBuilder();
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            String line;
            while ((line = reader.readLine()) != null) {
                if ("RUN".equalsIgnoreCase(line.trim())) {
                    break;
                }
                source.append(line).append(System.lineSeparator());
            }
        } catch (IOException ex) {
            System.out.println("Could not read program from console.");
            System.out.println(ex.getMessage());
            return;
        }

        if (source.toString().trim().isEmpty()) {
            System.out.println("No RoboLang program was entered.");
            return;
        }

        System.out.println();
        System.out.println("========== SOURCE PROGRAM ==========");
        System.out.println(source);
        compileAndRun(source.toString());
    }

    private static void printInteractiveInstructions() {
        System.out.println("========== ROBOLANG INTERACTIVE COMPILER ==========");
        System.out.println("Type your RoboLang program below.");
        System.out.println("When finished, type RUN on a new line and press Enter.");
        System.out.println();
        System.out.println("Example:");
        System.out.println("NUM x = 10;");
        System.out.println("DISPLAY(\"Value = \" + x);");
        System.out.println("RUN");
        System.out.println();
        System.out.println("Enter program:");
    }

    private static Path resolveSourcePath(String sourceArgument) {
        Path directPath = Paths.get(sourceArgument);
        if (Files.exists(directPath)) return directPath;

        Path projectFolderPath = Paths.get("RoboLangCompiler", sourceArgument);
        if (Files.exists(projectFolderPath)) return projectFolderPath;

        return directPath;
    }

    private static void compileAndRun(String source) {
        ErrorHandler errors = new ErrorHandler();

        System.out.println("========== TOKENIZER ==========");
        Tokenizer tokenizer = new Tokenizer(errors);
        List<Token> tokens = tokenizer.tokenize(source);
        for (Token token : tokens) {
            if (token.getType() != TokenType.EOF) System.out.println(token);
        }

        System.out.println("\n========== LEXICAL ANALYZER ==========");
        LexicalAnalyzer lexicalAnalyzer = new LexicalAnalyzer(errors);
        lexicalAnalyzer.analyze(tokens);
        if (stopIfErrors(errors)) return;
        System.out.println("Lexical analysis passed.");

        System.out.println("\n========== SYNTAX ANALYZER ==========");
        SyntaxAnalyzer syntaxAnalyzer = new SyntaxAnalyzer(errors);
        Ast.Program program = syntaxAnalyzer.analyze(tokens);
        if (stopIfErrors(errors)) return;
        System.out.println("Syntax analysis passed.");

        System.out.println("\n========== SEMANTIC ANALYZER ==========");
        SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer(errors);
        semanticAnalyzer.analyze(program);
        if (stopIfErrors(errors)) return;
        System.out.println("Semantic analysis passed.");
        System.out.println("Symbol table:");
        for (Symbol symbol : semanticAnalyzer.getSymbolTable().allSymbols()) {
            System.out.println("  " + symbol);
        }

        System.out.println("\n========== INTERPRETER OUTPUT ==========");
        Interpreter interpreter = new Interpreter(errors, semanticAnalyzer.getFunctions());
        interpreter.analyze(program);
        System.out.println("========== END ==========");
    }

    private static boolean stopIfErrors(ErrorHandler errors) {
        if (!errors.hasErrors()) return false;
        System.out.println("Compilation stopped because errors were found:");
        errors.printErrors();
        return true;
    }
}
