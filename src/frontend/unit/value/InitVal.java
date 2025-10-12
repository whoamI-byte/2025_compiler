package frontend.unit.value;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.exp.Exp;
import frontend.unit.token.BasicToken;

public class InitVal extends Node {
    public InitVal(TokenStream tokenStream) {
        super(true, Syntype.InitVal);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        if (getCurToken().getType() == Token.Type.LBRACE) {
            BasicToken lbrace = new BasicToken(tokenStream);
            lbrace.parse();
            addChild(lbrace);

            if (getCurToken().getType() == Token.Type.RBRACE) {
                BasicToken rbrace = new BasicToken(tokenStream);
                rbrace.parse();
                addChild(rbrace);
                return;
            }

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

            BasicToken rbrace = new BasicToken(tokenStream);
            rbrace.parse();
            addChild(rbrace);
        } else {
            Exp exp = new Exp(tokenStream);
            exp.parse();
            addChild(exp);
        }
    }
}
