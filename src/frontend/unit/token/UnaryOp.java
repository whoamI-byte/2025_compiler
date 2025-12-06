package frontend.unit.token;

import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;

public class UnaryOp extends Node {
    public UnaryOp(TokenStream tokenStream) {
        super(true, Syntype.UnaryOp);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        BasicToken token = new BasicToken(tokenStream);
        token.parse();
        addChild(token);
    }

    public BasicToken getBasicToken() {
        return (BasicToken) children.get(0);
    }
}
