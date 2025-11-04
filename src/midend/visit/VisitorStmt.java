package midend.visit;

import frontend.AllErrors;
import frontend.unit.exp.Exp;
import frontend.unit.exp.LVal;
import frontend.unit.stmt.Stmt;
import midend.symbol.Symbol;
import midend.symbol.SymbolControl;
import midend.symbol.SymbolType;
import midend.visit.exp.VisitorExp;
import midend.visit.exp.VisitorLVal;

public class VisitorStmt {

    public static void visit(Stmt stmt) {
        switch (stmt.getType()) {
            case ASSIGN:
                visitAssign(stmt);
                break;
            case EXP:
                visitExp(stmt);
                break;
            case BLOCK:
                visitBlock(stmt);
                break;
            case IF:
                visitIf(stmt);
                break;
            case FOR:
                visitFor(stmt);
                break;
            case BREAK:
                visitBreak(stmt);
                break;
            case CONTINUE:
                visitContinue(stmt);
                break;
            case RETURN:
                visitReturn(stmt);
                break;
            case PRINTF:
                visitPrintf(stmt);
                break;
        }
    }

    private static void visitFor(Stmt stmt) {

    }

    private static void visitAssign(Stmt stmt) {
        LVal lVal = stmt.getLval();
        SymbolType type = VisitorLVal.visit(lVal);
        Symbol symbol = VisitorLVal.getSymbol();
        if (symbol.getSymbolType() == SymbolType.ConstInt || symbol.getSymbolType() == SymbolType.ConstIntArray) {
            AllErrors.addError("h", lVal.getLine());
        }
        VisitorExp.visit(stmt.getExp());
    }

    private static void visitIf(Stmt stmt) {

    }

    private static void visitExp(Stmt stmt) {
        Exp exp = stmt.getExp();
        VisitorExp.visit(exp);
    }

    private static void visitBlock(Stmt stmt) {
        SymbolControl.createSymbolTable();
        VisitorBlock.visit(stmt.getBlock(), false);
        SymbolControl.dropSymbolTable();
    }

    private static void visitBreak(Stmt stmt) {
        //TODO 生成跳转代码
    }

    private static void visitContinue(Stmt stmt) {
        //TODO 生成跳转代码
    }

    private static void visitReturn(Stmt stmt) {
        Exp exp = stmt.getExp();
        //TODO 将返回值压入寄存器中
    }

    private static void visitPrintf(Stmt stmt) {

    }

}
