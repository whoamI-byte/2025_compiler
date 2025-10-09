package frontend.unit.funcDef;

import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;

public class MainFuncDef extends Node {

    public MainFuncDef(TokenStream tokenStream) {
        super(true, Syntype.MainFuncDef);
        setTokenStream(tokenStream);
    }
}
