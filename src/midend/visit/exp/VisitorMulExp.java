package midend.visit.exp;

import frontend.unit.exp.MulExp;
import frontend.unit.exp.UnaryExp;
import frontend.unit.token.BasicToken;
import midend.symbol.SymbolType;

import java.util.ArrayList;

public class VisitorMulExp {

    public static SymbolType visit(MulExp mulExp) {
        ArrayList<BasicToken> ops = mulExp.getOps();
        ArrayList<UnaryExp> unaryExps = mulExp.getUnaryExps();
        UnaryExp firstUnaryExp = unaryExps.get(0);
        if (unaryExps.size() == 1) {
            return VisitorUnaryExp.visit(firstUnaryExp);
        } else {
            VisitorUnaryExp.visit(firstUnaryExp);
            for (int i = 1; i < unaryExps.size(); i++) {
                UnaryExp unaryExp = unaryExps.get(i);
                VisitorUnaryExp.visit(unaryExp);
                //
            }
            return SymbolType.Int;
        }
    }
}
