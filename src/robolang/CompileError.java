package robolang;

public final class CompileError {
    private final String phase;
    private final String message;
    private final int line;
    private final int column;

    public CompileError(String phase, String message, int line, int column) {
        this.phase = phase;
        this.message = message;
        this.line = line;
        this.column = column;
    }

    @Override
    public String toString() {
        return String.format("[%s] line %d, column %d: %s", phase, line, column, message);
    }
}
