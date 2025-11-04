package midend.visit.exp;

import frontend.unit.exp.Exp;
import midend.symbol.SymbolType;

public class VisitorExp {

    public static SymbolType visit(Exp exp) {
        VisitorAddExp.visit(exp.getAddExp());
    }
}
