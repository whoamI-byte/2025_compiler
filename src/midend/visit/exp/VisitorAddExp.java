package midend.visit.exp;

import frontend.unit.exp.AddExp;
import frontend.unit.exp.MulExp;
import frontend.unit.token.BasicToken;
import midend.symbol.SymbolType;

import java.util.ArrayList;

public class VisitorAddExp {

    public static SymbolType visit(AddExp addExp) {
        ArrayList<MulExp> mulExps = addExp.getMulExps();
        ArrayList<BasicToken> ops = addExp.getOps();
        MulExp firstMul = mulExps.get(0);
        if (mulExps.size() == 1) {
            return  VisitorMulExp.visit(firstMul);
        } else {
            VisitorMulExp.visit(firstMul);
            for (int i = 1; i < mulExps.size(); i++) {
                MulExp mulExp = mulExps.get(i);
                VisitorMulExp.visit(mulExp);
                //TODO这里可以取符号生成四元式
            }
            return SymbolType.Int;
        }
    }
}
