package midend.llvm.instr;

import backend.mips.MipsBuilder;
import backend.mips.Register;
import backend.mips.assembly.text.BRANCH;
import backend.mips.assembly.text.JUMP;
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

    public boolean isMust() {
        return must;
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

    @Override
    public void toMips() {
        if (must) {
            new JUMP(getDestBlock().getMipsLabel(), false);
        } else {
            Register cond = getRegOrK0(getCond());
            loadValueToReg(getCond(), cond);

            new BRANCH(getTrueBlock().getMipsLabel(), cond);
            new JUMP(getFalseBlock().getMipsLabel(), false);
        }
    }
}
