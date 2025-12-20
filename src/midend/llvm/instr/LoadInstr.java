package midend.llvm.instr;

import backend.mips.Register;
import backend.mips.assembly.text.LDST;
import midend.llvm.type.IrPointerType;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

public class LoadInstr extends IrInstruction {

    public LoadInstr(IrValue addressValue) {
        super(((IrPointerType)addressValue.getType()).getTarget(), InstrType.LOAD);
        addUseValue(addressValue);
    }

    public IrValue getAddressValue() {
        return values.get(0);
    }

    @Override
    public String toString() {
        return name + " = load "+ type.toString() + ", " + getAddressValue().getType().toString() + " " + getAddressValue().getName();
    }

    @Override
    public void toMips() {
        Register address = getRegOrK0(getAddressValue());
        Register result = getRegOrK1(this);

        loadValueToReg(getAddressValue(), address);

        new LDST(result, address, 0, true);
        saveRegResultToValue(this, result);
    }
}
