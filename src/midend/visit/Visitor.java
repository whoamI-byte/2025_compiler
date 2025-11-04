package midend.visit;

import frontend.unit.CompUnit;
import frontend.unit.decl.Decl;
import frontend.unit.funcDef.FuncDef;
import frontend.unit.funcDef.MainFuncDef;
import midend.symbol.SymbolControl;

public class Visitor {
    private final CompUnit rootUnit;
    public Visitor(CompUnit rootUnit) {
        this.rootUnit = rootUnit;
    }

    public void analyze() {
        for (Decl decl : rootUnit.getDecls()) {
            VisitorDecl.visitDecl(decl);
        }

        for (FuncDef funcDef : rootUnit.getFuncs()) {
            VisitorFuncDef.visit(funcDef);
        }

        //TODO 这里定义核心处理流程，即进入块或函数前先创建新表，访问完成后由上层将表删除。
        VisitorMainFunc.visit(rootUnit.getMainFunc());

        SymbolControl.dropSymbolTable();
    }
}
