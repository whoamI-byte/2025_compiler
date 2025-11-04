package midend.symbol;

import java.util.ArrayList;

public class FuncSymbol extends Symbol{
    private ArrayList<SymbolType> FormalParams;

    public FuncSymbol(String name, SymbolType type) {
        super(name, type);
    }

    public ArrayList<SymbolType> getFormalParams() {
        return FormalParams;
    }

    public void addFormalParam(SymbolType formalParam){
        FormalParams.add(formalParam);
    }

    public ArrayList<SymbolType> getFParams() {
        return FormalParams;
    }
}
