package midend.symbol;

public class Symbol {
    private final String name;
    private final SymbolType type;
    private int line;

    public Symbol(String name, SymbolType type) {
        this.name = name;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type.name();
    }

    public SymbolType getSymbolType() {
        return type;
    }

    public int getLine() {
        return line;
    }

    public void setLine(int line) {
        this.line = line;
    }
}
