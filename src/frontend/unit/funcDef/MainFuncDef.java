package frontend.unit.funcDef;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.block.Block;
import frontend.unit.token.BasicToken;

public class MainFuncDef extends Node {

    public MainFuncDef(TokenStream tokenStream) {
        super(true, Syntype.MainFuncDef);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        BasicToken intToken = new BasicToken(tokenStream);
        intToken.parse();
        addChild(intToken);

        BasicToken mainToken = new BasicToken(tokenStream);
        mainToken.parse();
        addChild(mainToken);

        BasicToken lparenToken = new BasicToken(tokenStream);
        lparenToken.parse();
        addChild(lparenToken);

        if (!(getCurToken().getType() == Token.Type.RPARENT)) {
            //TODO error-j
            Error error = new Error("j", beforeToken().getLine());
            AllErrors.errors.add(error);
        } else {
            BasicToken rparenToken = new BasicToken(tokenStream);
            rparenToken.parse();
            addChild(rparenToken);
        }

        Block block = new Block(tokenStream);
        block.parse();
        addChild(block);
    }
}
