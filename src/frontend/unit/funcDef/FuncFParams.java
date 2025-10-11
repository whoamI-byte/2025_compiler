package frontend.unit.funcDef;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

public class FuncFParams extends Node {
    public FuncFParams(TokenStream tokenStream) {
        super(true, Syntype.FuncFParams);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        FuncFParam funcFParam = new FuncFParam(tokenStream);
        funcFParam.parse();
        addChild(funcFParam);

        while (getCurToken().getType() == Token.Type.COMMA) {
            BasicToken commaToken = new BasicToken(tokenStream);
            commaToken.parse();
            addChild(commaToken);

            funcFParam = new FuncFParam(tokenStream);
            funcFParam.parse();
            addChild(funcFParam);
        }
    }
}
