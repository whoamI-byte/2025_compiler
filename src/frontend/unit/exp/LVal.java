package frontend.unit.exp;

import frontend.AllErrors;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

public class LVal extends Node {
    private String name;
    private int line;
    private boolean withIndex = false;
    private Exp exp;
    public LVal(TokenStream tokenStream) {
        super(true, Syntype.LVal);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        BasicToken ident = new BasicToken(tokenStream);
        ident.parse();
        addChild(ident);
        name = ident.getName();
        line = ident.getLine();

        if (getCurToken().getType() == Token.Type.LBRACK) {
            withIndex = true;
            int leftLine = getCurToken().getLine();
            BasicToken lbrack = new BasicToken(tokenStream);
            lbrack.parse();
            addChild(lbrack);

            Exp exp = new Exp(tokenStream);
            exp.parse();
            addChild(exp);
            this.exp = exp;

            if (getCurToken().getType() == Token.Type.RBRACK) {
                BasicToken rbrack = new BasicToken(tokenStream);
                rbrack.parse();
                addChild(rbrack);
            } else {
                // error-k
                AllErrors.addError("k", leftLine);
            }
        }
    }

    public String getName() {
        return name;
    }

    public int getLine() {
        return line;
    }

    public boolean isWithIndex() {
        return withIndex;
    }

    public Exp getExp() {
        return exp;
    }
}
