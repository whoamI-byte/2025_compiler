package frontend.unit.token;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;

import java.io.BufferedWriter;
import java.io.IOException;

public class BasicToken extends Node {
    private Token token;
    public BasicToken(TokenStream tokenStream) {
        super(true, Syntype.BasicToken);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        token = getCurToken();
        nextToken();
    }

    @Override
    public void print(BufferedWriter writer) throws IOException {
        String str;
        str = token.getName() + " " + token.getValue();
        writer.write(str);
        writer.newLine();
    }

    public String getName() {
        return token.getValue();
    }

    public int getLine() {
        return token.getLine();
    }
}
