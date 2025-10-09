package frontend.unit.decl;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;

public class Decl extends Node {

    public Decl(TokenStream tokenStream) {
        super(false, Syntype.Decl);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        while (getCurToken() != null) {
            if (getCurToken().getType().equals(Token.Type.CONSTTK)) {
                ConstDecl constDecl = new ConstDecl(tokenStream);
                constDecl.parse();
                addChild(constDecl);
            } else if (getCurToken().getType().equals(Token.Type.STATICTK) ||
            getCurToken().getType().equals(Token.Type.INTTK)) {
                VarDecl varDecl = new VarDecl(tokenStream);
                varDecl.parse();
                addChild(varDecl);
            } else {
                break;
            }
        }
    }
}
