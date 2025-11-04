package frontend.unit.funcDef;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

public class FuncType extends Node {
    private boolean isInt = false;
    public FuncType(TokenStream tokenStream) {
        super(true, Syntype.FuncType);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        if (getCurToken().getType() == Token.Type.INTTK) {
            isInt = true;
        }
        BasicToken token = new BasicToken(tokenStream);
        token.parse();
        addChild(token);
    }

    public boolean isInt() {
        return isInt;
    }
}
