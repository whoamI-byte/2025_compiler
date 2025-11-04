package midend.visit.exp;

import frontend.AllErrors;
import frontend.unit.exp.LVal;
import midend.symbol.Symbol;
import midend.symbol.SymbolControl;
import midend.symbol.SymbolType;

public class VisitorLVal {
    private static Symbol symbol;
    public static SymbolType visit(LVal lVal) {
        String name = lVal.getName();
        symbol = SymbolControl.getCurTable().getSymbol(name);
        if (symbol == null) {
            AllErrors.addError("c", lVal.getLine());
            return null;
        } else {
            return lVal.isWithIndex() ? SymbolType.Int : symbol.getSymbolType();
        }
    }

    public static Symbol getSymbol() {
        return symbol;
    }
}
