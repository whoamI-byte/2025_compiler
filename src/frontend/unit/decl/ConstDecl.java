package frontend.unit.decl;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

public class ConstDecl extends Node {

    public ConstDecl(TokenStream tokenStream) {
        super(true, Syntype.ConstDecl);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        int errorLine;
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

        while(getCurToken().getType().equals(Token.Type.COMMA)) {
            BasicToken basicToken = new BasicToken(tokenStream);
            basicToken.parse();
            addChild(basicToken);

            ConstDef = new ConstDef(tokenStream);
            ConstDef.parse();
            addChild(ConstDef);
        }

        //处理分号缺失错误
        if (getCurToken().getType().equals(Token.Type.SEMICN)) {
            BasicToken semicToken = new BasicToken(tokenStream);
            semicToken.parse();
            addChild(semicToken);
        } else {
            //TODO error-i
            errorLine = beforeToken().getLine();
            Error error = new Error("i", errorLine);
            AllErrors.errors.add(error);
        }
    }
}
