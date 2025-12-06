package midend.llvm.constant;

import midend.llvm.type.IrType;
import midend.llvm.value.IrValue;

public class IrConst extends IrValue {
    public IrConst(String name, IrType type) {
        super(type,name);
    }

    @Override
    public String toString()
    {
        return "";
    }
}
