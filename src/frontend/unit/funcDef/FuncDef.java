package frontend.unit.funcDef;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;

public class FuncDef extends Node {

    public FuncDef(TokenStream tokenStream) {
        super(true, Syntype.FuncDef);
        setTokenStream(tokenStream);
    }
}
