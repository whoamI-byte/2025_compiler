package midend.visit;

import frontend.AllErrors;
import frontend.unit.funcDef.FuncDef;
import midend.symbol.FuncSymbol;
import midend.symbol.Symbol;
import midend.symbol.SymbolControl;
import midend.symbol.SymbolType;

import java.util.ArrayList;

public class VisitorFuncDef {

    public static void visit(FuncDef funcDef){
        ArrayList<Symbol> symbols = funcDef.getSymbols();
        FuncSymbol funcSymbol = funcDef.getFuncSymbol();
        boolean needReturn = (funcSymbol.getSymbolType() == SymbolType.IntFunc);
        for (Symbol symbol : symbols){
            funcSymbol.addFormalParam(symbol.getSymbolType());
        }
        if (!SymbolControl.getCurTable().addSymbol(funcSymbol)) {
            AllErrors.addError("b", funcSymbol.getLine());
        }

        //TODO 约束在访问块、函数之前，要先新建表再进入

        SymbolControl.createSymbolTable();
        for (Symbol symbol : symbols){
            if (!SymbolControl.getCurTable().addSymbol(symbol)) {
                AllErrors.addError("b", symbol.getLine());
            }
        }
        VisitorBlock.visit(funcDef.getBlock(), needReturn);
        SymbolControl.dropSymbolTable();
    }
}
