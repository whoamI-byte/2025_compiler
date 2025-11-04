package frontend.unit.decl;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;

public class Decl extends Node {
    private boolean isConstDecl = false;
    public Decl(TokenStream tokenStream) {
        super(false, Syntype.Decl);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        if (getCurToken().getType().equals(Token.Type.CONSTTK)) {
            ConstDecl constDecl = new ConstDecl(tokenStream);
            constDecl.parse();
            addChild(constDecl);
            isConstDecl = true;
        } else if (getCurToken().getType().equals(Token.Type.STATICTK) ||
                getCurToken().getType().equals(Token.Type.INTTK)) {
            VarDecl varDecl = new VarDecl(tokenStream);
            varDecl.parse();
            addChild(varDecl);
        }
    }

    public boolean isConstDecl() {
        return isConstDecl;
    }

    public Node getChild() {
        return children.get(0);
    }
}
