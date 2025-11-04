package frontend.unit.decl;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

import java.util.ArrayList;

public class ConstDecl extends Node {
    private ArrayList<Def> defs = new ArrayList<>();
    public ConstDecl(TokenStream tokenStream) {
        super(true, Syntype.ConstDecl);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        //"const"
        BasicToken constToken = new BasicToken(tokenStream);
        constToken.parse();
        addChild(constToken);

        //"BType"
        BasicToken BTypeToken = new BasicToken(tokenStream);
        BTypeToken.parse();
        addChild(BTypeToken);

        ConstDef ConstDef = new ConstDef(tokenStream);
        ConstDef.parse();
        addChild(ConstDef);
        defs.add(ConstDef.getDef());

        while(getCurToken().getType().equals(Token.Type.COMMA)) {
            BasicToken basicToken = new BasicToken(tokenStream);
            basicToken.parse();
            addChild(basicToken);

            ConstDef = new ConstDef(tokenStream);
            ConstDef.parse();
            addChild(ConstDef);
            defs.add(ConstDef.getDef());
        }

        //处理分号缺失错误
        if (getCurToken().getType().equals(Token.Type.SEMICN)) {
            BasicToken semicToken = new BasicToken(tokenStream);
            semicToken.parse();
            addChild(semicToken);
        } else {
            //TODO error-i
            AllErrors.addError("i", beforeToken().getLine());
        }
    }

    public ArrayList<Def> getDefs() {
        return defs;
    }
}
