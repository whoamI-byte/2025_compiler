package frontend.unit.decl;

import frontend.AllErrors;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;
import java.util.ArrayList;

public class VarDecl extends Node {
    private boolean isStatic = false;
    private ArrayList<Def> defs = new  ArrayList<>();
    public VarDecl(TokenStream tokenStream) {
        super(true, Syntype.VarDecl);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        if (getCurToken().getType().equals(Token.Type.STATICTK)) {
            isStatic = true;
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
        defs.add(VarDef.getDef());

        while (getCurToken().getType().equals(Token.Type.COMMA)) {
            BasicToken Comma = new BasicToken(tokenStream);
            Comma.parse();
            addChild(Comma);

            VarDef = new VarDef(tokenStream);
            VarDef.parse();
            addChild(VarDef);
            defs.add(VarDef.getDef());
        }

        if (getCurToken().getType().equals(Token.Type.SEMICN)) {
            BasicToken Semicn = new BasicToken(tokenStream);
            Semicn.parse();
            addChild(Semicn);
        } else {
            //TODO error-i
            AllErrors.addError("i", beforeToken().getLine());
        }
    }

    public ArrayList<Def> getDefs() {
        return defs;
    }

    public boolean isStatic() {
        return isStatic;
    }
}
