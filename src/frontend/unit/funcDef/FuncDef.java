package frontend.unit.funcDef;

import frontend.AllErrors;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.block.Block;
import frontend.unit.token.BasicToken;
import midend.symbol.FuncSymbol;
import midend.symbol.Symbol;
import midend.symbol.SymbolType;

import java.util.ArrayList;

public class FuncDef extends Node {
    private ArrayList<Symbol> symbols = new ArrayList<Symbol>();
    private FuncSymbol funcSymbol;
    private Block block;
    public FuncDef(TokenStream tokenStream) {
        super(true, Syntype.FuncDef);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        FuncType funcType = new FuncType(tokenStream);
        funcType.parse();
        addChild(funcType);

        BasicToken ident =  new BasicToken(tokenStream);
        ident.parse();
        addChild(ident);

        int leftLine = getCurToken().getLine();
        BasicToken lparent =  new BasicToken(tokenStream);
        lparent.parse();
        addChild(lparent);

        if (getCurToken().getType() == Token.Type.INTTK) {
            FuncFParams funcFParams = new FuncFParams(tokenStream);
            funcFParams.parse();
            addChild(funcFParams);
            symbols = funcFParams.getFormalParams();
        }

        if (getCurToken().getType() == Token.Type.RPARENT) {
            BasicToken rparent = new BasicToken(tokenStream);
            rparent.parse();
            addChild(rparent);
        } else {
            //TODO error-j
            AllErrors.addError("j", leftLine);
        }

        Block block = new Block(tokenStream);
        block.parse();
        addChild(block);
        this.block = block;
        //TODO还需要处理这里的定义

        if (funcType.isInt()) {
            funcSymbol = new FuncSymbol(ident.getName(), SymbolType.IntFunc);
        } else {
            funcSymbol = new FuncSymbol(ident.getName(), SymbolType.VoidFunc);
        }
        funcSymbol.setLine(ident.getLine());
    }

    public FuncSymbol getFuncSymbol(){
        return funcSymbol;
    }

    public ArrayList<Symbol> getSymbols(){
        return symbols;
    }

    public Block getBlock(){
        return  block;
    }
}
