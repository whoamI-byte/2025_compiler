package midend.llvm.instr;

import midend.llvm.IrBuilder;
import midend.llvm.type.IrBaseType;
import midend.llvm.type.IrType;
import midend.llvm.use.Use;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

public class StoreInstr extends IrInstruction {
    public StoreInstr(IrValue storeValue, IrValue addressValue) {
        super(new IrBaseType(0), InstrType.STORE, "store");
        addUseValue(storeValue);
        addUseValue(addressValue);
    }

    @Override
    public boolean haveName() {
        return false;
    }

    public IrValue getStoreValue() {
        return values.get(0);
    }

    public IrValue getAddressValue() {
        return values.get(1);
    }

    @Override
    public String toString() {
        return "store " + getStoreValue().getType().toString() + " " + getStoreValue().getName() + ", "
                + getAddressValue().getType().toString() + " " + getAddressValue().getName();
    }
}
