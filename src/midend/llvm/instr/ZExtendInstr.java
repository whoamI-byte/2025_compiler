package midend.llvm.instr;

import midend.llvm.type.IrType;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

public class ZExtendInstr extends IrInstruction {
    private IrType targetType;

    public ZExtendInstr(IrValue originValue, IrType targetType) {
        super(targetType, InstrType.Z_EXTEND);
        this.targetType = targetType;
        addUseValue(originValue);
    }

    public IrValue getOriginValue() {
        return values.get(0);
    }

    @Override
    public String toString() {
        return name + " = zext " + getOriginValue().getType().toString() + " " + getOriginValue().getName()
                + " to " + targetType.toString();
    }
}
