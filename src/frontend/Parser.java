package frontend;

import frontend.lexer.Lexer;
import frontend.lexer.TokenStream;
import frontend.unit.CompUnit;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PushbackReader;
import java.util.PriorityQueue;

public class Parser {
    private final Lexer lexer;
    private final PushbackReader reader;
    private final BufferedWriter writer;
    private final BufferedWriter errorWriter;
    private TokenStream tokenStream;
    private CompUnit rootUnit;
    private final PriorityQueue<Error> errors = new PriorityQueue<>(new ErrorComparator());
    public Parser(PushbackReader reader, BufferedWriter writer, BufferedWriter errorWriter) {
        this.reader = reader;
        this.errorWriter = errorWriter;
        this.writer = writer;
        lexer = new Lexer(this.reader, errors);
    }

    public void parse() throws IOException {
        lexer.lexer();
        tokenStream = new TokenStream(lexer.getTokens());
        rootUnit = new CompUnit(tokenStream);
        rootUnit.parse();
        if (errors.isEmpty()) {
            rootUnit.print(writer);
        } else {
            printErrors();
        }
    }

    private void printErrors() throws IOException {
        for (Error error : errors) {
            errorWriter.write(error.toString());
            errorWriter.newLine();
        }
    }
}
