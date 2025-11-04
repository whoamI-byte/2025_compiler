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
    private int typeNum = 0;
    public PrimaryExp(TokenStream tokenStream) {
        super(true, Syntype.PrimaryExp);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        if (getCurToken().getType() == Token.Type.LPARENT) {
            typeNum = 1;
            int leftLine = getCurToken().getLine();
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
                // error-j
                AllErrors.addError("j", leftLine);
            }
        } else if (getCurToken().getType() == Token.Type.INTCON) {
            typeNum = 3;
            Number number = new Number(tokenStream);
            number.parse();
            addChild(number);
        } else {
            typeNum = 2;
            LVal lVal = new LVal(tokenStream);
            lVal.parse();
            addChild(lVal);
        }
    }

    public Exp getExp() {
        return (Exp) children.get(1);
    }

    public LVal getLVal() {
        return (LVal) children.get(0);
    }

    public int getTypeNum() {
        return typeNum;
    }

    public Number getNumber() {
        return (Number) children.get(0);
    }
}
