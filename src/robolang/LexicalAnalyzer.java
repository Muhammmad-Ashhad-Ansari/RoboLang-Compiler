package robolang;

import java.util.List;

public final class LexicalAnalyzer extends CompilerComponent implements Analyzer<List<Token>, List<Token>> {
    public LexicalAnalyzer(ErrorHandler errorHandler) {
        super("Lexical Analyzer", errorHandler);
    }

    @Override
    public List<Token> analyze(List<Token> input) {
        for (Token token : input) {
            if (token.getType() == TokenType.OPERATOR && ("&".equals(token.getLexeme()) || "|".equals(token.getLexeme()))) {
                errorHandler.report(getComponentName(), "Use logical operators && or ||", token);
            }
        }
        return input;
    }
}
