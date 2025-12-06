package midend.llvm.type;

import midend.llvm.value.IrBasicBlock;

public abstract class IrType {
    public abstract String toString();

    public boolean isInt32() {
        if (this instanceof IrBaseType) {
            return ((IrBaseType) this).getWidth() == 32;
        }
        return false;
    }

    public boolean isInt1() {
        if (this instanceof IrBaseType) {
            return ((IrBaseType) this).getWidth() == 1;
        }
        return false;
    }

    public boolean isVoid() {
        if (this instanceof IrBaseType) {
            return ((IrBaseType) this).getWidth() == 0;
        }
        return false;
    }

    public boolean isArray() {
        return this instanceof IrArrayType;
    }

}
