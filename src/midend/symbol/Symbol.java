package midend.symbol;

import midend.llvm.constant.IrConst;
import midend.llvm.value.IrValue;

public class Symbol {
    private final String name;
    private final SymbolType type;
    private int line;
    private IrValue irValueAdress;
    private boolean isGlobal = false;
    private IrConst irConst;

    //TODO我目前的架构中，当符号为常量是，存储的不是地址而是值，其余情况存的全是地址。

    public Symbol(String name, SymbolType type) {
        this.name = name;
        this.type = type;
    }

    public boolean isArray() {
        return type == SymbolType.ConstIntArray || type == SymbolType.IntArray || type == SymbolType.StaticIntArray;
    }

    public boolean isConst() {
        return type == SymbolType.ConstInt || type == SymbolType.ConstIntArray;
    }

    public void setIrConst(IrConst irConst) {
        this.irConst = irConst;
    }

    public IrConst getIrConst() {
        return irConst;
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

    public void setIrValueAdress(IrValue irValue) {
        this.irValueAdress = irValue;
    }

    public IrValue getIrValueAdress() {
        return irValueAdress;
    }

    public boolean isGlobal() {
        return isGlobal;
    }

    public void setGlobal(boolean isGlobal) {
        this.isGlobal = isGlobal;
    }
}
