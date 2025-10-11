package frontend.unit.decl;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.exp.ConstExp;
import frontend.unit.token.BasicToken;
import frontend.unit.value.ConstInitVal;

public class ConstDef extends Node {

    public ConstDef(TokenStream tokenStream) {
        super(true, Syntype.ConstDef);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        //ident
        BasicToken ident = new BasicToken(tokenStream);
        ident.parse();
        this.children.add(ident);

        if (getCurToken().getType().equals(Token.Type.LBRACK)) {
            BasicToken lbrack = new BasicToken(tokenStream);
            lbrack.parse();
            this.children.add(lbrack);

            ConstExp constExp = new ConstExp(tokenStream);
            constExp.parse();
            this.children.add(constExp);

            if (getCurToken().getType().equals(Token.Type.RBRACK)) {
                BasicToken rbrack = new BasicToken(tokenStream);
                rbrack.parse();
                this.children.add(rbrack);
            } else {
                //TODO error-k
                Error error = new Error("k", beforeToken().getLine());
                AllErrors.errors.add(error);
            }
        }

        BasicToken assign = new BasicToken(tokenStream);
        assign.parse();
        this.children.add(assign);

        ConstInitVal  constInitVal = new ConstInitVal(tokenStream);
        constInitVal.parse();
        this.children.add(constInitVal);
    }
}
