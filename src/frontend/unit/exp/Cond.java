package frontend.unit.exp;

import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;

public class Cond extends Node {
    public Cond(TokenStream tokenStream) {
        super(true, Syntype.Cond);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        LOrExp lOrExp = new LOrExp(tokenStream);
        lOrExp.parse();
        addChild(lOrExp);
    }

    public LOrExp getLOrExp() {
        return (LOrExp) children.get(0);
    }
}
