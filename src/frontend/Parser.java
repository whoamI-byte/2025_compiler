package frontend;

import frontend.lexer.Lexer;
import frontend.lexer.TokenStream;
import frontend.unit.CompUnit;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PushbackReader;

public class Parser {
    private final Lexer lexer;
    private final PushbackReader reader;
    private final BufferedWriter writer;
    private final BufferedWriter errorWriter;
    private TokenStream tokenStream;
    private CompUnit rootUnit;
    public Parser(PushbackReader reader, BufferedWriter writer, BufferedWriter errorWriter) {
        this.reader = reader;
        this.errorWriter = errorWriter;
        this.writer = writer;
        lexer = new Lexer(this.reader, this.errorWriter);
    }

    public void parse() throws IOException {
        lexer.lexer();
        tokenStream = new TokenStream(lexer.getTokens());
        rootUnit = new CompUnit(tokenStream);
        rootUnit.parse();
        rootUnit.print(writer);
    }
}
