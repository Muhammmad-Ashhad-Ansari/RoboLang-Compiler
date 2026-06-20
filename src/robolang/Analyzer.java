package robolang;

public interface Analyzer<I, O> {
    O analyze(I input);
}
