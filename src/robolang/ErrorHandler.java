package robolang;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ErrorHandler {
    private final List<CompileError> errors = new ArrayList<>();

    public void report(String phase, String message, Token token) {
        report(phase, message, token.getLine(), token.getColumn());
    }

    public void report(String phase, String message, int line, int column) {
        errors.add(new CompileError(phase, message, line, column));
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public List<CompileError> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    public void printErrors() {
        for (CompileError error : errors) {
            System.out.println(error);
        }
    }
}
