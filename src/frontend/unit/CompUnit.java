package frontend.unit;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.decl.Decl;
import frontend.unit.funcDef.FuncDef;
import frontend.unit.funcDef.MainFuncDef;

import java.util.ArrayList;

public class CompUnit extends Node{

    private ArrayList<Decl> decls = new ArrayList<>();
    private ArrayList<FuncDef> funcs = new ArrayList<>();
    private MainFuncDef mainFunc;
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
                mainFunc = mainFuncDef;
            } else if (Token.Type.LPARENT.equals(readAfter(2).getType())) {
                FuncDef funcDef = new FuncDef(tokenStream);
                funcDef.parse();
                addChild(funcDef);
                funcs.add(funcDef);
            } else if (Token.Type.CONSTTK.equals(getCurToken().getType()) ||
                Token.Type.STATICTK.equals(getCurToken().getType()) ||
                Token.Type.INTTK.equals(getCurToken().getType())) {
                Decl decl = new Decl(tokenStream);
                decl.parse();
                addChild(decl);
                decls.add(decl);
            } else {
                break;
            }
        }
    }

    public ArrayList<Decl> getDecls() {
        return decls;
    }

    public ArrayList<FuncDef> getFuncs() {
        return funcs;
    }

    public MainFuncDef getMainFunc() {
        return mainFunc;
    }
}
