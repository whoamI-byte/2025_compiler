package frontend.unit.value;

import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

public class Number extends Node {
    public Number(TokenStream tokenStream) {
        super(true, Syntype.Number);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        BasicToken intConst = new BasicToken(tokenStream);
        intConst.parse();
        addChild(intConst);
    }

    public BasicToken getIntConst() {
        return (BasicToken) children.get(0);
    }
}
