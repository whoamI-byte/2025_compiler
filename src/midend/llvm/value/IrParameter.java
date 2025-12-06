package midend.llvm.value;

import midend.llvm.type.IrType;

public class IrParameter extends IrValue{

    public IrParameter(IrType type, String name) {
        super(type, name);
    }

    @Override
    public String toString() {
        return type.toString() + " " + name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
