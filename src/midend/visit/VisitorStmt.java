package midend.visit;

import frontend.AllErrors;
import frontend.unit.exp.*;
import frontend.unit.stmt.ForStmt;
import frontend.unit.stmt.Stmt;
import frontend.unit.token.BasicToken;
import midend.Calculate;
import midend.llvm.IrBuilder;
import midend.llvm.constant.IrConstInt;
import midend.llvm.constant.IrConstString;
import midend.llvm.instr.*;
import midend.llvm.type.IrPointerType;
import midend.llvm.value.IrBasicBlock;
import midend.llvm.value.IrFunction;
import midend.llvm.value.IrLoop;
import midend.llvm.value.IrValue;
import midend.symbol.Symbol;
import midend.symbol.SymbolControl;
import midend.symbol.SymbolType;
import midend.visit.exp.VisitorAddExp;
import midend.visit.exp.VisitorExp;
import midend.visit.exp.VisitorLVal;

import java.util.ArrayList;
import java.util.Arrays;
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
        IrBasicBlock condBlock = IrBuilder.newBasicBlock();
        IrBasicBlock cycle = IrBuilder.newBasicBlock();
        IrBasicBlock updateBlock = IrBuilder.newBasicBlock();
        IrBasicBlock falseBlock = IrBuilder.newBasicBlock();

        //将当前循环入栈
        IrBuilder.addLoop(new IrLoop(condBlock, cycle, falseBlock, updateBlock));
        //在当前基本块初始化
        if (forStmt1 != null) {
            visitForStmt(forStmt1);
        }
        new BrInstr(condBlock);
        condBlock.addPred(IrBuilder.currentBasicBlock);

        IrBuilder.setCurrentBasicBlock(condBlock);
        if (cond != null) {
            visitCond(cond);
            Calculate.calculateCond(cond, cycle, falseBlock);
        }

        IrBuilder.setCurrentBasicBlock(cycle);
        Stmt stmt1 = stmt.getStmt1();
        VisitorStmt.visit(stmt1, needReturn);
        forCount--;
        new BrInstr(updateBlock);
        updateBlock.addPred(IrBuilder.currentBasicBlock);

        IrBuilder.setCurrentBasicBlock(updateBlock);
        if (forStmt2 != null) {
            visitForStmt(forStmt2);
        }
        new BrInstr(condBlock);
        condBlock.addPred(IrBuilder.currentBasicBlock);

        //解析完成后将循环出栈
        IrBuilder.popLoop();

        IrBuilder.setCurrentBasicBlock(falseBlock);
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

        //生成赋值语句
        new StoreInstr(Calculate.calculateAdd(stmt.getExp().getAddExp()), getLValAdress(lVal, symbol));
    }

    private static void visitIf(Stmt stmt) {
        Cond cond = stmt.getCond();
        visitCond(cond);

        IrBasicBlock ifBlock = IrBuilder.newBasicBlock();
        if (stmt.haveElse()) {
            //有else 的情况。
            IrBasicBlock elseBlock = IrBuilder.newBasicBlock();
            //先处理cond
            Calculate.calculateCond(cond, ifBlock, elseBlock);
            //然后回到ifBlock
            IrBuilder.setCurrentBasicBlock(ifBlock);
            Stmt stmt1 = stmt.getStmt1();
            VisitorStmt.visit(stmt1, needReturn);

            IrBasicBlock nextBlock = IrBuilder.newBasicBlock();
            new BrInstr(nextBlock);
            nextBlock.addPred(IrBuilder.currentBasicBlock);
            //接着解析else
            IrBuilder.setCurrentBasicBlock(elseBlock);
            Stmt stmt2 = stmt.getStmt2();
            if (stmt2 != null) {
                VisitorStmt.visit(stmt2, needReturn);
            }
            new BrInstr(nextBlock);
            nextBlock.addPred(IrBuilder.currentBasicBlock);

            IrBuilder.setCurrentBasicBlock(nextBlock);
        } else {
            IrBasicBlock nextBlock = IrBuilder.newBasicBlock();

            Calculate.calculateCond(cond, ifBlock, nextBlock);

            IrBuilder.setCurrentBasicBlock(ifBlock);
            Stmt stmt1 = stmt.getStmt1();
            VisitorStmt.visit(stmt1, needReturn);
            new BrInstr(nextBlock);
            nextBlock.addPred(IrBuilder.currentBasicBlock);

            IrBuilder.setCurrentBasicBlock(nextBlock);
        }
    }

    private static void visitExp(Stmt stmt) {
        Exp exp = stmt.getExp();
        VisitorExp.visit(exp);
        //只有EXP也需要执行，因为可能是函数调用
        Calculate.calculateAdd(exp.getAddExp());
    }

    private static void visitBlock(Stmt stmt) {
        SymbolControl.createSymbolTable();
        VisitorBlock.visit(stmt.getBlock(), needReturn);
        SymbolControl.dropSymbolTable();
    }

    private static void visitBreak(Stmt stmt) {
        //TODO 生成跳转代码
        new BrInstr(IrBuilder.peekLoop().getFalseBlock());
        IrBuilder.peekLoop().getFalseBlock().addPred(IrBuilder.currentBasicBlock);
        if (forCount == 0) {
            AllErrors.addError("m", stmt.getBcLine());
        }
    }

    private static void visitContinue(Stmt stmt) {
        //TODO 生成跳转代码
        new BrInstr(IrBuilder.peekLoop().getUpdateBlock());
        IrBuilder.peekLoop().getUpdateBlock().addPred(IrBuilder.currentBasicBlock);
        if (forCount == 0) {
            AllErrors.addError("m", stmt.getBcLine());
        }
    }

    private static void visitReturn(Stmt stmt) {
        Exp exp = stmt.getExp();
        if (exp == null) {
            new ReturnInstr(null);
        } else {
            VisitorExp.visit(exp);
            new ReturnInstr(Calculate.calculateAdd(exp.getAddExp()));
        }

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
        generatePrint(strConst.getName().substring(1, strConst.getName().length() - 1), exps);
    }

    private static void generatePrint(String string, ArrayList<Exp> exps) {
        IrFunction putStrFunc = (IrFunction) SymbolControl.getCurTable().getFuncSymbol("putstr").getIrValueAdress();
        IrFunction putIntFunc = (IrFunction) SymbolControl.getCurTable().getFuncSymbol("putint").getIrValueAdress();

        ArrayList<IrValue> values = new ArrayList<>();
        for (Exp exp : exps) {
            values.add(Calculate.calculateAdd(exp.getAddExp()));
        }

        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (int i = 0; i < string.length(); i++) {
            if (string.charAt(i) == '%') {
                // 遇到占位符时，先将之前的字符串
                if (!sb.isEmpty()) {
                    IrConstString irConstString = new IrConstString(sb.toString(), sb.length());
                    IrValue pointer = new GetPtrInstr(irConstString, new IrConstInt(0));
                    new CallInstr(putStrFunc, new ArrayList<>(Arrays.asList(pointer)));
                    sb.setLength(0);
                }

                if (string.charAt(i + 1) == 'd') {
                    IrValue irValue = values.get(count);
                    count++;
                    new CallInstr(putIntFunc, new ArrayList<>(Arrays.asList(irValue)));
                    i++;
                }
            }
            // 转义只会是换行
            else if (string.charAt(i) == '\\') {
                sb.append("\n");
                i++;
            }
            else {
                sb.append(string.charAt(i));
            }
        }
        // 还有剩余字符
        if (!sb.isEmpty()) {
            IrConstString irConstString = new IrConstString(sb.toString(), sb.length());
            IrValue pointer = new GetPtrInstr(irConstString, new IrConstInt(0));
            new CallInstr(putStrFunc, new ArrayList<>(Arrays.asList(pointer)));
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

            IrValue address = getLValAdress(lVal, symbol);

            if (symbol != null) {
                if (symbol.getSymbolType() == SymbolType.ConstInt || symbol.getSymbolType() == SymbolType.ConstIntArray) {
                    AllErrors.addError("h", lVal.getLine());
                }
            }
            VisitorExp.visit(exp);
            IrValue value = Calculate.calculateAdd(exp.getAddExp());

            new StoreInstr(value, address);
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

    public static IrValue getLValAdress(LVal lVal, Symbol symbol) {
        if (lVal.isWithIndex()) {
            //需要计算数组元素的地址
            IrValue basePtr = symbol.getIrValueAdress();
            if (((IrPointerType)basePtr.getType()).getTarget().isArray()) {
                IrValue address = new GetPtrInstr(basePtr, Calculate.calculateAdd(lVal.getExp().getAddExp()));
                return address;
            } else {
                IrValue address = new LoadInstr(basePtr);
                address = new GetPtrInstr(address, Calculate.calculateAdd(lVal.getExp().getAddExp()));
                return address;
            }
        } else {
            return symbol.getIrValueAdress();
        }
    }
}
