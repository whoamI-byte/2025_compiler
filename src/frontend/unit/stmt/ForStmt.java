package frontend.unit.stmt;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.exp.Exp;
import frontend.unit.exp.LVal;
import frontend.unit.token.BasicToken;

public class ForStmt extends Node {
    public ForStmt(TokenStream tokenStream) {
        super(true, Syntype.ForStmt);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        LVal lVal = new LVal(tokenStream);
        lVal.parse();
        addChild(lVal);

        BasicToken assignToken = new BasicToken(tokenStream);
        assignToken.parse();
        addChild(assignToken);

        Exp exp = new Exp(tokenStream);
        exp.parse();
        addChild(exp);

        while (getCurToken().getType() == Token.Type.COMMA) {
            BasicToken commaToken = new BasicToken(tokenStream);
            commaToken.parse();
            addChild(commaToken);

            lVal = new LVal(tokenStream);
            lVal.parse();
            addChild(lVal);

            assignToken = new BasicToken(tokenStream);
            assignToken.parse();
            addChild(assignToken);

            exp = new Exp(tokenStream);
            exp.parse();
            addChild(exp);
        }
    }
}
