package frontend.unit.block;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

public class Block extends Node {
    public Block(TokenStream tokenStream) {
        super(true, Syntype.Block);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        BasicToken left = new BasicToken(tokenStream);
        left.parse();
        addChild(left);

        while (getCurToken().getType() != Token.Type.RBRACE) {
            BlockItem blockitem = new BlockItem(tokenStream);
            blockitem.parse();
            addChild(blockitem);
        }

        BasicToken right = new BasicToken(tokenStream);
        right.parse();
        addChild(right);
    }
}
