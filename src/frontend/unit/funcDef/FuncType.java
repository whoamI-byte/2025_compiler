package frontend.unit.funcDef;

import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

public class FuncType extends Node {
    public FuncType(TokenStream tokenStream) {
        super(true, Syntype.FuncType);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        BasicToken token = new BasicToken(tokenStream);
        token.parse();
        addChild(token);
    }
}
