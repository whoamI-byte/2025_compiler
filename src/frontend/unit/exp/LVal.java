package frontend.unit.exp;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

public class LVal extends Node {
    public LVal(TokenStream tokenStream) {
        super(true, Syntype.LVal);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        BasicToken ident = new BasicToken(tokenStream);
        ident.parse();
        addChild(ident);

        if (getCurToken().getType() == Token.Type.LBRACK) {
            BasicToken lbrack = new BasicToken(tokenStream);
            lbrack.parse();
            addChild(lbrack);

            Exp exp = new Exp(tokenStream);
            exp.parse();
            addChild(exp);

            if (getCurToken().getType() == Token.Type.RBRACK) {
                BasicToken rbrack = new BasicToken(tokenStream);
                rbrack.parse();
                addChild(rbrack);
            } else {
                // error-k
                Error error = new Error("k", beforeToken().getLine());
                AllErrors.errors.add(error);
            }
        }
    }
}
