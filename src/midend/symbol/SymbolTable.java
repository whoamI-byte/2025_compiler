package midend.symbol;

import java.util.ArrayList;
import java.util.HashMap;

public class SymbolTable {
    private static int count = 0;
    private final int depth;
    private final int order;
    private final ArrayList<Symbol> symbols = new ArrayList<>();
    private final HashMap<String, Symbol> symbolTable = new HashMap<>();
    private final HashMap<String, FuncSymbol> funcSymbolTable = new HashMap<>();
    private final SymbolTable father;

    public SymbolTable(int depth, SymbolTable father) {
        this.depth = depth;
        this.father = father;
        this.order = ++count;
    }

    public void addDefaultFunc(FuncSymbol funcSymbol) {
        funcSymbolTable.put(funcSymbol.getName(), funcSymbol);
    }

    public boolean addSymbol(Symbol symbol) {
        if (symbol instanceof FuncSymbol) {
            FuncSymbol funcSymbol = (FuncSymbol) symbol;
            if (funcSymbolTable.containsKey(funcSymbol.getName())) {
                return false;
            } else {
                symbols.add(funcSymbol);
                funcSymbolTable.put(funcSymbol.getName(), funcSymbol);
                return true;
            }
        } else {
            if (symbolTable.containsKey(symbol.getName())) {
                return false;
            } else {
                symbols.add(symbol);
                symbolTable.put(symbol.getName(), symbol);
                return true;
            }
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

    public FuncSymbol getFuncSymbol(String name) {
        if (funcSymbolTable.containsKey(name)) {
            return funcSymbolTable.get(name);
        } else {
            if (depth > 1) {
                return father.getFuncSymbol(name);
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
