package midend.llvm.instr;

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
}
