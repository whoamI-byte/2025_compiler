package frontend.unit.funcDef;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.exp.Exp;
import frontend.unit.token.BasicToken;

public class FuncRParams extends Node {
    public FuncRParams(TokenStream tokenStream) {
        super(true, Syntype.FuncRParams);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        Exp exp = new Exp(tokenStream);
        exp.parse();
        addChild(exp);

        while (getCurToken().getType() == Token.Type.COMMA) {
            BasicToken comma = new BasicToken(tokenStream);
            comma.parse();
            addChild(comma);

            Exp exp2 = new Exp(tokenStream);
            exp2.parse();
            addChild(exp2);
        }
    }
}
