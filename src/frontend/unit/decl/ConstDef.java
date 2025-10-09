package frontend.unit.decl;

import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;

public class ConstDef extends Node {

    public ConstDef(TokenStream tokenStream) {
        super(true, Syntype.ConstDef);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {

    }
}
