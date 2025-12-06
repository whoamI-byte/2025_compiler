package midend.llvm.instr;

import midend.llvm.type.IrType;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

public class TruncInstr extends IrInstruction {
    private IrType targetType;

    public TruncInstr(IrValue originValue, IrType targetType) {
        super(targetType, InstrType.TRUNC);
        addUseValue(originValue);
        this.targetType = targetType;
    }

    public IrValue getOriginValue() {
        return values.get(0);
    }

    @Override
    public String toString() {
        return name + " = trunc " + getOriginValue().getType().toString() + " " + getOriginValue().getName()
                + " to " + targetType.toString();
    }
}
