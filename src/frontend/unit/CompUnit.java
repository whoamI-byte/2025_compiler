package frontend.unit;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.decl.Decl;
import frontend.unit.funcDef.FuncDef;
import frontend.unit.funcDef.MainFuncDef;

public class CompUnit extends Node{

    public CompUnit(TokenStream tokenStream) {
        super(true, Syntype.CompUnit);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        while (getCurToken() != null) {
            //main函数
            if (Token.Type.MAINTK.equals(readAfter(1).getType())) {
                MainFuncDef mainFuncDef = new MainFuncDef(tokenStream);
                mainFuncDef.parse();
                addChild(mainFuncDef);
            } else if (Token.Type.LPARENT.equals(readAfter(2).getType())) {
                FuncDef funcDef = new FuncDef(tokenStream);
                funcDef.parse();
                addChild(funcDef);
            } else if (Token.Type.CONSTTK.equals(getCurToken().getType()) ||
                Token.Type.STATICTK.equals(getCurToken().getType()) ||
                Token.Type.INTTK.equals(getCurToken().getType())) {
                Decl decl = new Decl(tokenStream);
                decl.parse();
                addChild(decl);
            } else {
                break;
            }
        }
    }
}
