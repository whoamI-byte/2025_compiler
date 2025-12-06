package midend.llvm.instr;

import midend.llvm.type.IrBaseType;
import midend.llvm.type.IrPointerType;
import midend.llvm.type.IrType;
import midend.llvm.value.IrInstruction;

public class AllocInstr extends IrInstruction {

    public AllocInstr(IrType targetType) {
        super(new IrPointerType(targetType), InstrType.ALLOCATE);
    }

    public IrType getType() {
        return type;
    }

    @Override
    public String toString() {
        return name + " = alloca " + ((IrPointerType) type).getTarget().toString();
    }
}
