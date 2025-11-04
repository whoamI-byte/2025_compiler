package frontend.unit.stmt;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.exp.Exp;
import frontend.unit.exp.LVal;
import frontend.unit.token.BasicToken;

import java.util.ArrayList;

public class ForStmt extends Node {
    private ArrayList<LVal> lVals = new ArrayList<>();
    private ArrayList<Exp> exps = new ArrayList<>();
    public ForStmt(TokenStream tokenStream) {
        super(true, Syntype.ForStmt);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        LVal lVal = new LVal(tokenStream);
        lVal.parse();
        addChild(lVal);
        lVals.add(lVal);

        BasicToken assignToken = new BasicToken(tokenStream);
        assignToken.parse();
        addChild(assignToken);

        Exp exp = new Exp(tokenStream);
        exp.parse();
        addChild(exp);
        exps.add(exp);

        while (getCurToken().getType() == Token.Type.COMMA) {
            BasicToken commaToken = new BasicToken(tokenStream);
            commaToken.parse();
            addChild(commaToken);

            lVal = new LVal(tokenStream);
            lVal.parse();
            addChild(lVal);
            lVals.add(lVal);

            assignToken = new BasicToken(tokenStream);
            assignToken.parse();
            addChild(assignToken);

            exp = new Exp(tokenStream);
            exp.parse();
            addChild(exp);
            exps.add(exp);
        }
    }

    public ArrayList<LVal> getLVals() {
        return lVals;
    }

    public ArrayList<Exp> getExps() {
        return exps;
    }
}
