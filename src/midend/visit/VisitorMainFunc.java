package midend.visit;

import frontend.unit.funcDef.MainFuncDef;
import midend.symbol.SymbolControl;

public class VisitorMainFunc {

    public static void visit(MainFuncDef mainFuncDef){
        SymbolControl.createSymbolTable();
        VisitorBlock.visit(mainFuncDef.getBlock(), true);
        SymbolControl.dropSymbolTable();
    }
}
