package frontend.unit.block;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.decl.Decl;
import frontend.unit.stmt.Stmt;

import java.util.ArrayList;

public class BlockItem extends Node {
    public BlockItem(TokenStream tokenStream) {
        super(false, Syntype.BlockItem);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        if (Token.Type.CONSTTK.equals(getCurToken().getType()) ||
            Token.Type.STATICTK.equals(getCurToken().getType()) ||
            Token.Type.INTTK.equals(getCurToken().getType())) {
            Decl decl = new Decl(tokenStream);
            decl.parse();
            addChild(decl);
        } else {
            Stmt stmt = new Stmt(tokenStream);
            stmt.parse();
            addChild(stmt);
        }
    }

    public Node getContent() {
        return children.get(0);
    }
}
