package midend.llvm.constant;

import midend.llvm.type.IrBaseType;

public class IrConstInt extends IrConst {
    private final int value;

    public IrConstInt(int value) {
        super(String.valueOf(value), new IrBaseType(32));
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    @Override
    public String toString()
    {
        return type.toString() + " " + value;
    }
}
