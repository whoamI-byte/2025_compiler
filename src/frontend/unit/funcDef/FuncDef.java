package frontend.unit.funcDef;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.block.Block;
import frontend.unit.token.BasicToken;

public class FuncDef extends Node {

    public FuncDef(TokenStream tokenStream) {
        super(true, Syntype.FuncDef);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        FuncType funcType = new FuncType(tokenStream);
        funcType.parse();
        addChild(funcType);

        BasicToken ident =  new BasicToken(tokenStream);
        ident.parse();
        addChild(ident);

        BasicToken lparent =  new BasicToken(tokenStream);
        lparent.parse();
        addChild(lparent);

        if (getCurToken().getType() == Token.Type.INTTK) {
            FuncFParams funcFParams = new FuncFParams(tokenStream);
            funcFParams.parse();
            addChild(funcFParams);

            if (getCurToken().getType() == Token.Type.RPARENT) {
                BasicToken rparent = new BasicToken(tokenStream);
                rparent.parse();
                addChild(rparent);
            } else {
                //TODO error-j
                Error error = new Error("j", beforeToken().getLine());
                AllErrors.errors.add(error);
            }
        } else {
            if (getCurToken().getType() == Token.Type.RPARENT) {
                BasicToken rparent = new BasicToken(tokenStream);
                rparent.parse();
                addChild(rparent);
            } else {
                //TODO error-j
                Error error = new Error("j", beforeToken().getLine());
                AllErrors.errors.add(error);
            }
        }

        Block block = new Block(tokenStream);
        block.parse();
        addChild(block);
    }
}
