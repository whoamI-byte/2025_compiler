package frontend.unit.exp;

import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;

public class ConstExp extends Node {
    public ConstExp(TokenStream tokenStream) {
        super(true, Syntype.ConstExp);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        AddExp exp = new AddExp(tokenStream);
        exp.parse();
        addChild(exp);
    }

    public AddExp getAddExp() {
        return (AddExp) children.get(0);
    }
}
