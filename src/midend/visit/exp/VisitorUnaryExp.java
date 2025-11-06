package midend.visit.exp;

import frontend.AllErrors;
import frontend.unit.exp.Exp;
import frontend.unit.exp.PrimaryExp;
import frontend.unit.exp.UnaryExp;
import frontend.unit.funcDef.FuncRParams;
import frontend.unit.token.UnaryOp;
import midend.symbol.FuncSymbol;
import midend.symbol.SymbolControl;
import midend.symbol.SymbolTable;
import midend.symbol.SymbolType;

import java.util.ArrayList;

public class VisitorUnaryExp {

    public static SymbolType visit(UnaryExp exp){
        switch (exp.getTypeNum()) {
            case 1:
                return visitPrimary(exp.getPrimaryExp());
            case 2:
                return visitFunc(exp);
            case 3:
                UnaryOp op = exp.getUnaryOp();
                return visit(exp.getUnaryExp());
            default:
                return null;
        }
    }

    private static SymbolType visitPrimary(PrimaryExp primaryExp){
        if (primaryExp.getTypeNum() == 1) {
            return VisitorExp.visit(primaryExp.getExp());
        } else if (primaryExp.getTypeNum() == 2) {
            return VisitorLVal.visit(primaryExp.getLVal());
        } else {
            return SymbolType.Int;
        }
    }

    private static SymbolType visitFunc(UnaryExp exp){
        String funcName = exp.getFuncName();
        FuncSymbol funcSymbol = SymbolControl.getCurTable().getFuncSymbol(funcName);
        if (funcSymbol == null) {
            AllErrors.addError("c", exp.getLine());
            return null;
        } else {
            FuncRParams funcRParams = exp.getFuncRParams();
            ArrayList<SymbolType> FParams = funcSymbol.getFParams();
            if (funcRParams == null && (!FParams.isEmpty())) {
                AllErrors.addError("d", exp.getLine());
            } else if (funcRParams != null) {
                ArrayList<Exp> RParams = funcRParams.getRParams();
                if (RParams.size() != FParams.size()) {
                    AllErrors.addError("d", exp.getLine());
                } else {
                    for (int i = 0; i < RParams.size(); i++) {
                        SymbolType RType = VisitorExp.visit(RParams.get(i));
                        if (RType != null) {
                            if (FParams.get(i) == SymbolType.IntArray) {
                                if (!((RType == SymbolType.IntArray) || (RType == SymbolType.ConstIntArray) || (RType == SymbolType.StaticIntArray))) {
                                    AllErrors.addError("e", exp.getLine());
                                }
                            } else {
                                if (!((RType == SymbolType.Int) || (RType == SymbolType.ConstInt) || (RType == SymbolType.StaticInt))) {
                                    AllErrors.addError("e", exp.getLine());
                                }
                            }
                        }
                    }
                }
            }
        }
        if (funcSymbol.getSymbolType() == SymbolType.IntFunc) {
            return SymbolType.Int;
        } else {
            return SymbolType.VoidFunc;
        }
    }
}
