package frontend.unit.funcDef;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

public class FuncFParam extends Node {
    public FuncFParam(TokenStream tokenStream) {
        super(true, Syntype.FuncFParam);
        setTokenStream(tokenStream);
    }

    //函数形参 FuncFParam → BType Ident ['[' ']'] // 1.普通变量 2.一维数组变量
    @Override
    public void parse() {
        BasicToken BType = new BasicToken(tokenStream);
        BType.parse();
        addChild(BType);

        BasicToken ident = new BasicToken(tokenStream);
        ident.parse();
        addChild(ident);

        if (getCurToken().getType() == Token.Type.LBRACK) {
            BasicToken lbrack = new BasicToken(tokenStream);
            lbrack.parse();
            addChild(lbrack);

            if (getCurToken().getType() == Token.Type.RBRACK) {
                BasicToken rbrack = new BasicToken(tokenStream);
                rbrack.parse();
                addChild(rbrack);
            } else {
                //TODO error-k
                Error error = new Error("k", beforeToken().getLine());
                AllErrors.errors.add(error);
            }
        }
    }
}
