package frontend.unit.decl;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

public class VarDecl extends Node {

    public VarDecl(TokenStream tokenStream) {
        super(true, Syntype.VarDecl);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        if (getCurToken().getType().equals(Token.Type.STATICTK)) {
            BasicToken StaticToken = new BasicToken(tokenStream);
            StaticToken.parse();
            addChild(StaticToken);
        }

        BasicToken BType = new BasicToken(tokenStream);
        BType.parse();
        addChild(BType);

        VarDef VarDef = new VarDef(tokenStream);
        VarDef.parse();
        addChild(VarDef);

        while (getCurToken().getType().equals(Token.Type.COMMA)) {
            BasicToken Comma = new BasicToken(tokenStream);
            Comma.parse();
            addChild(Comma);

            VarDef = new VarDef(tokenStream);
            VarDef.parse();
            addChild(VarDef);
        }

        if (getCurToken().getType().equals(Token.Type.SEMICN)) {
            BasicToken Semicn = new BasicToken(tokenStream);
            Semicn.parse();
            addChild(Semicn);
        } else {
            //TODO error-i
            Error error = new Error("i", beforeToken().getLine());
            AllErrors.errors.add(error);
        }
    }
}
