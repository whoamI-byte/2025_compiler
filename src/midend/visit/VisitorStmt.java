package midend.visit;

import frontend.AllErrors;
import frontend.unit.exp.*;
import frontend.unit.stmt.ForStmt;
import frontend.unit.stmt.Stmt;
import frontend.unit.token.BasicToken;
import midend.symbol.Symbol;
import midend.symbol.SymbolControl;
import midend.symbol.SymbolType;
import midend.visit.exp.VisitorAddExp;
import midend.visit.exp.VisitorExp;
import midend.visit.exp.VisitorLVal;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VisitorStmt {
    private static boolean needReturn;
    private static int forCount = 0;

    public static void visit(Stmt stmt, boolean Return) {
        needReturn = Return;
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
            case SEMIC:
                break;
        }
    }

    private static void visitFor(Stmt stmt) {
        forCount++;
        ForStmt forStmt1 = stmt.getForStmt1();
        ForStmt forStmt2 = stmt.getForStmt2();
        Cond cond = stmt.getCond();

        if (forStmt1 != null) {
            visitForStmt(forStmt1);
        }
        if (cond != null) {
            visitCond(cond);
        }
        if (forStmt2 != null) {
            visitForStmt(forStmt2);
        }

        Stmt stmt1 = stmt.getStmt1();
        VisitorStmt.visit(stmt1, needReturn);
        forCount--;
    }

    private static void visitAssign(Stmt stmt) {
        LVal lVal = stmt.getLval();
        VisitorLVal.visit(lVal);
        Symbol symbol = VisitorLVal.getSymbol();
        if (symbol != null) {
            if (symbol.getSymbolType() == SymbolType.ConstInt || symbol.getSymbolType() == SymbolType.ConstIntArray) {
                AllErrors.addError("h", lVal.getLine());
            }
        }
        VisitorExp.visit(stmt.getExp());
    }

    private static void visitIf(Stmt stmt) {
        Cond cond = stmt.getCond();
        visitCond(cond);

        Stmt stmt1 = stmt.getStmt1();
        VisitorStmt.visit(stmt1, needReturn);

        Stmt stmt2 = stmt.getStmt2();
        if (stmt2 != null) {
            VisitorStmt.visit(stmt2, needReturn);
        }
    }

    private static void visitExp(Stmt stmt) {
        Exp exp = stmt.getExp();
        VisitorExp.visit(exp);
    }

    private static void visitBlock(Stmt stmt) {
        SymbolControl.createSymbolTable();
        VisitorBlock.visit(stmt.getBlock(), needReturn);
        SymbolControl.dropSymbolTable();
    }

    private static void visitBreak(Stmt stmt) {
        //TODO 生成跳转代码
        if (forCount == 0) {
            AllErrors.addError("m", stmt.getBcLine());
        }
    }

    private static void visitContinue(Stmt stmt) {
        //TODO 生成跳转代码
        if (forCount == 0) {
            AllErrors.addError("m", stmt.getBcLine());
        }
    }

    private static void visitReturn(Stmt stmt) {
        Exp exp = stmt.getExp();
        if (exp != null) {
            VisitorExp.visit(exp);
        }
        //TODO 将返回值压入寄存器中
        if (!needReturn) {
            if (exp != null) {
                AllErrors.addError("f", stmt.getReturnLine());
            }
        }
    }

    private static void visitPrintf(Stmt stmt) {
        BasicToken strConst = stmt.getStrConst();
        Pattern pattern = Pattern.compile("%d");
        Matcher matcher = pattern.matcher(strConst.getName());
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        ArrayList<Exp> exps = stmt.getPrintExps();
        for (Exp exp : exps) {
            VisitorExp.visit(exp);
        }
        if (exps.size() != count) {
            AllErrors.addError("l", stmt.getPrintLine());
        }
    }

    private static void visitForStmt(ForStmt stmt) {
        ArrayList<LVal> lVals = stmt.getLVals();
        ArrayList<Exp> exps = stmt.getExps();
        for (int j = 0; j < lVals.size(); j++) {
            LVal lVal = lVals.get(j);
            Exp exp = exps.get(j);
            VisitorLVal.visit(lVal);
            Symbol symbol = VisitorLVal.getSymbol();
            if (symbol != null) {
                if (symbol.getSymbolType() == SymbolType.ConstInt || symbol.getSymbolType() == SymbolType.ConstIntArray) {
                    AllErrors.addError("h", lVal.getLine());
                }
            }
            VisitorExp.visit(exp);
        }
    }

    private static void visitCond(Cond cond) {
        visitLOr(cond.getLOrExp());
    }

    private static void visitLOr(LOrExp lOrExp) {
        for (LAndExp lAndExp : lOrExp.getAndExps()) {
            visitLAnd(lAndExp);
        }
    }

    private static void visitLAnd(LAndExp lAndExp) {
        for (EqExp eqExp : lAndExp.getEqExps()) {
            visitEq(eqExp);
        }
    }

    public static void visitEq(EqExp eqExp) {
        for (RelExp relExp : eqExp.getRelExps()) {
            visitRel(relExp);
        }
    }

    public static void visitRel(RelExp relExp) {
        for (AddExp addExp : relExp.getAddExps()) {
            VisitorAddExp.visit(addExp);
        }
    }
}
