package midend.visit;

import frontend.AllErrors;
import frontend.unit.block.Block;
import frontend.unit.funcDef.MainFuncDef;
import frontend.unit.stmt.Stmt;
import midend.symbol.SymbolControl;

public class VisitorMainFunc {

    public static void visit(MainFuncDef mainFuncDef){
        SymbolControl.createSymbolTable();
        VisitorBlock.visit(mainFuncDef.getBlock(), true);
        Block block = mainFuncDef.getBlock();
        if (block.getContents().isEmpty()) {
            AllErrors.addError("g", block.getEndLine());
        } else {
            Stmt stmt = (Stmt) block.getContents().get(block.getContents().size() - 1);
            if (!(stmt.getType() == Stmt.Type.RETURN)) {
                AllErrors.addError("g", block.getEndLine());
            }
        }
        SymbolControl.dropSymbolTable();
    }
}
