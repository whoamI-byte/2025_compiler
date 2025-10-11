package frontend.unit.exp;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;
import frontend.unit.value.Number;

public class PrimaryExp extends Node {
    public PrimaryExp(TokenStream tokenStream) {
        super(true, Syntype.PrimaryExp);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        if (getCurToken().getType() == Token.Type.LPARENT) {
            BasicToken lparent = new BasicToken(tokenStream);
            lparent.parse();
            addChild(lparent);

            Exp exp = new Exp(tokenStream);
            exp.parse();
            addChild(exp);

            if (getCurToken().getType() == Token.Type.RPARENT) {
                BasicToken rparent = new BasicToken(tokenStream);
                rparent.parse();
                addChild(rparent);
            } else {
                // error-k
                Error error = new Error("k", beforeToken().getLine());
                AllErrors.errors.add(error);
            }
        } else if (getCurToken().getType() == Token.Type.INTCON) {
            Number number = new Number(tokenStream);
            number.parse();
            addChild(number);
        } else {
            LVal lVal = new LVal(tokenStream);
            lVal.parse();
            addChild(lVal);
        }
    }
}
