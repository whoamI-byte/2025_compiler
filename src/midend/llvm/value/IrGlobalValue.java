package midend.llvm.value;

import midend.llvm.constant.IrConst;
import midend.llvm.type.IrType;

public class IrGlobalValue extends IrValue{
    private final IrConst value;
    public IrGlobalValue(IrConst value, IrType type, String name){
        super(type,name);
        this.value = value;
    }

    @Override
    public String toString() {
        return this.name + " = dso_local global " + value.toString();
    }
}
