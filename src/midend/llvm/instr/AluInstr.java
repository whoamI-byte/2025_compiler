package midend.llvm.instr;

import midend.llvm.type.IrBaseType;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

public class AluInstr extends IrInstruction {
    public enum Op {
        add,
        sub,
        mul,
        sdiv,
        srem,
        and,
        or
    }

    private Op op;

    public AluInstr(Op op, IrValue oprand1, IrValue oprand2) {
        super(new IrBaseType(32), InstrType.ALU);
        addUseValue(oprand1);
        addUseValue(oprand2);
        this.op = op;
    }

    public IrValue getOprand1() {
        return values.get(0);
    }

    public IrValue getOprand2() {
        return values.get(1);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(name + " = ");
        sb.append(op.toString());
        sb.append(" i32 " + getOprand1().getName() + ", " + getOprand2().getName());
        return sb.toString();
    }
}
