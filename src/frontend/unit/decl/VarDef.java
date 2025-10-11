package frontend.unit.decl;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.exp.ConstExp;
import frontend.unit.token.BasicToken;
import frontend.unit.value.InitVal;

public class VarDef extends Node {

    public VarDef(TokenStream tokenStream) {
        super(true, Syntype.VarDef);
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

            ConstExp constExp = new ConstExp(tokenStream);
            constExp.parse();
            addChild(constExp);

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

        if (getCurToken().getType() == Token.Type.ASSIGN) {
            BasicToken assign = new BasicToken(tokenStream);
            assign.parse();
            addChild(assign);

            InitVal initVal = new InitVal(tokenStream);
            initVal.parse();
            addChild(initVal);
        }
    }
}
