package frontend.unit.funcDef;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.exp.Exp;
import frontend.unit.token.BasicToken;

import java.util.ArrayList;

public class FuncRParams extends Node {
    private ArrayList<Exp> exps = new ArrayList<>();
    public FuncRParams(TokenStream tokenStream) {
        super(true, Syntype.FuncRParams);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        Exp exp = new Exp(tokenStream);
        exp.parse();
        addChild(exp);
        exps.add(exp);

        while (getCurToken().getType() == Token.Type.COMMA) {
            BasicToken comma = new BasicToken(tokenStream);
            comma.parse();
            addChild(comma);

            Exp exp2 = new Exp(tokenStream);
            exp2.parse();
            addChild(exp2);
            exps.add(exp2);
        }
    }

    public ArrayList<Exp> getRParams() {
        return exps;
    }
}
