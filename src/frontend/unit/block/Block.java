package frontend.unit.block;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

import java.util.ArrayList;

public class Block extends Node {
    private int endLine;
    private ArrayList<Node> contents = new ArrayList<>();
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
            contents.add(blockitem.getContent());
        }

        BasicToken right = new BasicToken(tokenStream);
        right.parse();
        addChild(right);
        endLine = right.getLine();
    }

    public int getEndLine() {
        return endLine;
    }

    public ArrayList<Node> getContents() {
        return contents;
    }
}
