package midend.llvm.instr;

import backend.mips.Register;
import backend.mips.assembly.text.COMPARE;
import Optimize.Optimize;
import midend.llvm.type.IrBaseType;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

public class CmpInstr extends IrInstruction {
    public enum Op {
        eq, // ==
        ne, // !=
        sgt, //signed >
        sge, //signed >=
        slt, //signed <
        sle //signed <=
    }

    private Op op;

    public CmpInstr(Op op, IrValue oprand1, IrValue oprand2) {
        super(new IrBaseType(1), InstrType.CMP);
        this.op = op;
        addUseValue(oprand1);
        addUseValue(oprand2);
    }

    public IrValue getOprand1() {
        return values.get(0);
    }

    public IrValue getOprand2() {
        return values.get(1);
    }

    @Override
    public String toString() {
        return name + " = icmp " + op.toString() + " i32 " + getOprand1().getName()
                + ", " + getOprand2().getName();
    }

    @Override
    public void toMips() {
        Register reg1 = getRegOrK0(getOprand1());
        Register reg2 = getRegOrK1(getOprand2());
        Register result = getRegOrK0(this);

        loadValueToReg(getOprand1(), reg1);
        loadValueToReg(getOprand2(), reg2);

        if (Optimize.turn_on) {
            //TODO可以实现常数的简化判断。
            new COMPARE(COMPARE.Op.getOp(op.name()), result, reg1, reg2);
        } else {
            new COMPARE(COMPARE.Op.getOp(op.name()), result, reg1, reg2);
        }
        saveRegResultToValue(this, result);
    }
}
