package midend.llvm.instr;

import midend.llvm.type.IrBaseType;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

public class LoadInstr extends IrInstruction {

    public LoadInstr(IrValue addressValue) {
        super(new IrBaseType(32), InstrType.LOAD);
        addUseValue(addressValue);
    }

    public IrValue getAddressValue() {
        return values.get(0);
    }

    @Override
    public String toString() {
        return name + " = load i32, " + getAddressValue().getType().toString() + " " + getAddressValue().getName();
    }
}
