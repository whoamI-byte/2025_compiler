package frontend.unit.exp;

import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;

public class Exp extends Node {
    public Exp(TokenStream tokenStream) {
        super(true, Syntype.Exp);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        AddExp addExp = new AddExp(tokenStream);
        addExp.parse();
        addChild(addExp);
    }

    public AddExp getAddExp() {
        return (AddExp) children.get(0);
    }
}
