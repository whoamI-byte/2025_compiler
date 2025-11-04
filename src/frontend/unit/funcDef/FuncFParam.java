package frontend.unit.funcDef;

import frontend.AllErrors;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;
import midend.symbol.Symbol;
import midend.symbol.SymbolControl;
import midend.symbol.SymbolType;

public class FuncFParam extends Node {
    private boolean isArray = false;
    public Symbol symbol;
    public FuncFParam(TokenStream tokenStream) {
        super(true, Syntype.FuncFParam);
        setTokenStream(tokenStream);
    }

    //函数形参 FuncFParam → BType Ident ['[' ']'] // 1.普通变量 2.一维数组变量
    @Override
    public void parse() {
        int line;
        BasicToken BType = new BasicToken(tokenStream);
        BType.parse();
        addChild(BType);

        BasicToken ident = new BasicToken(tokenStream);
        ident.parse();
        addChild(ident);
        line = ident.getLine();

        if (getCurToken().getType() == Token.Type.LBRACK) {
            isArray = true;
            int leftLine = getCurToken().getLine();
            BasicToken lbrack = new BasicToken(tokenStream);
            lbrack.parse();
            addChild(lbrack);

            if (getCurToken().getType() == Token.Type.RBRACK) {
                BasicToken rbrack = new BasicToken(tokenStream);
                rbrack.parse();
                addChild(rbrack);
            } else {
                //TODO error-k
               AllErrors.addError("k", leftLine);
            }
        }

        if (isArray) {
            symbol = new Symbol(ident.getName(), SymbolType.IntArray);
        } else {
            symbol = new Symbol(ident.getName(), SymbolType.Int);
        }
        symbol.setLine(line);
    }

    public Symbol getSymbol(){
        return symbol;
    }
}
