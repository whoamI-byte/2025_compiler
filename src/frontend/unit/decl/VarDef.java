package frontend.unit.decl;

import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;

public class VarDef extends Node {

    public VarDef(TokenStream tokenStream) {
        super(true, Syntype.VarDef);
        setTokenStream(tokenStream);
    }
}
