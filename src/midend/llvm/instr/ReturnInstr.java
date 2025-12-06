package midend.llvm.instr;

import midend.llvm.type.IrBaseType;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

public class ReturnInstr extends IrInstruction {
    public ReturnInstr(IrValue returnValue) {
        super(new IrBaseType(0), InstrType.RET, "return");
        if (returnValue != null) {
            addUseValue(returnValue);
        }
    }

    @Override
    public boolean haveName() {
        return false;
    }

    public IrValue getReturnValue() {
        if (values.isEmpty()) {
            return null;
        }
        return values.get(0);
    }

    @Override
    public String toString() {
        IrValue returnValue = getReturnValue();
        if (returnValue != null) {
            return "ret " + returnValue.getType().toString() + " " + returnValue.getName();
        }
        return "ret void";
    }
}
