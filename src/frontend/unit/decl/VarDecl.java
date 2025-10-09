package frontend.unit.decl;

import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;

public class VarDecl extends Node {

    public VarDecl(TokenStream tokenStream) {
        super(true, Syntype.VarDecl);
        setTokenStream(tokenStream);
    }
}
