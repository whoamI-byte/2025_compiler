package midend.symbol;

import java.util.ArrayList;
import java.util.HashMap;

public class SymbolTable {
    private static int count = 0;
    private final int depth;
    private final int order;
    private final ArrayList<Symbol> symbols = new ArrayList<>();
    private final HashMap<String, Symbol> symbolTable = new HashMap<>();
    private final SymbolTable father;

    public SymbolTable(int depth, SymbolTable father) {
        this.depth = depth;
        this.father = father;
        this.order = ++count;
    }

    public boolean addSymbol(Symbol symbol) {
        if (symbolTable.containsKey(symbol.getName())) {
            return false;
        } else {
            symbols.add(symbol);
            symbolTable.put(symbol.getName(), symbol);
            return true;
        }
    }

    public Symbol getSymbol(String name) {
        if (symbolTable.containsKey(name)) {
            return symbolTable.get(name);
        } else {
            if (depth > 1) {
                return father.getSymbol(name);
            }
            return null;
        }
    }

    public int getOrder() {
        return order;
    }

    public int getDepth() {
        return depth;
    }

    public SymbolTable getFather() {
        return father;
    }

    public ArrayList<Symbol> getSymbols() {
        return symbols;
    }
}
