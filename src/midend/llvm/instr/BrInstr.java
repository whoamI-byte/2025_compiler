package midend.llvm.instr;

import midend.llvm.type.IrBaseType;
import midend.llvm.value.IrBasicBlock;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

public class BrInstr extends IrInstruction {
    private boolean must;

    public BrInstr(IrBasicBlock blockTrue, IrBasicBlock blockFalse, IrValue cond) {
        super(new IrBaseType(0), InstrType.BR, "BR");
        addUseValue(blockTrue);
        addUseValue(blockFalse);
        addUseValue(cond);
        must = false;
    }

    public BrInstr(IrBasicBlock destBlock) {
        super(new IrBaseType(0), InstrType.BR, "BR");
        addUseValue(destBlock);
        must = true;
    }

    @Override
    public boolean haveName() {
        return false;
    }

    public IrBasicBlock getTrueBlock() {
        return (IrBasicBlock) values.get(0);
    }

    public IrBasicBlock getFalseBlock() {
        return (IrBasicBlock) values.get(1);
    }

    public IrValue getCond() {
        return values.get(2);
    }

    public IrBasicBlock getDestBlock() {
        return (IrBasicBlock) values.get(0);
    }

    @Override
    public String toString() {
        if (must) {
            return "br label %" + getDestBlock().getLabel();
        } else {
            return "br i1 " + getCond().getName() + ", label %" + getTrueBlock().getLabel() +
                    ", label %" + getFalseBlock().getLabel();
        }
    }

}
