package midend.llvm.instr;

import optimize.Optimize;
import backend.mips.Register;
import backend.mips.assembly.text.ALU;
import backend.mips.assembly.text.LI;
import backend.mips.assembly.text.SLL;
import midend.llvm.constant.IrConstInt;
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

    public Op getOp() {
        return op;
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

    @Override
    public void toMips() {
        Register oprand1 = getRegOrK0(getOprand1());
        Register oprand2 = getRegOrK1(getOprand2());
        Register result = getRegOrK0(this); //这里只是暂时存储结果的地方，后面需要根据情况移到栈中或自己的寄存器中。
        //这里可以选择是否开启优化
        if (Optimize.turn_on) {
            if (op == Op.mul) {
                multOptimize(getOprand1(), getOprand2(), oprand1, oprand2, result);
            } else {
                loadValueToReg(getOprand1(), oprand1);
                loadValueToReg(getOprand2(), oprand2);
                generateALU(op, result, oprand1, oprand2);
            }
        } else {
              loadValueToReg(getOprand1(), oprand1);
              loadValueToReg(getOprand2(), oprand2);
              generateALU(op, result, oprand1, oprand2);
        }
        saveRegResultToValue(this, result);//将结果保存在该指令的寄存器或内存中。
    }

    private void generateALU(Op op, Register result, Register reg1, Register reg2) {
        switch (op) {
            case add:
                new ALU(ALU.Op.ADD, result, reg1, reg2);
                break;
            case sub:
                new ALU(ALU.Op.SUB, result, reg1, reg2);
                break;
            case mul:
                new ALU(ALU.Op.MULT, result, reg1, reg2);
                break;
            case sdiv:
                new ALU(ALU.Op.DIV, result, reg1, reg2);
                break;
            case srem:
                new ALU(ALU.Op.SREM, result, reg1, reg2);
                break;
            case and:
                new ALU(ALU.Op.AND, result, reg1, reg2);
                break;
            case or:
                new ALU(ALU.Op.OR, result, reg1, reg2);
                break;
        }
    }

    //之后优化用
    private void generateALU(Op op, Register result, Register reg1, int num) {
        switch (op) {
            case add:
                new ALU(ALU.Op.ADD, result, reg1, num);
                break;
            case sub:
                new ALU(ALU.Op.SUB, result, reg1, num);
                break;
            case mul:
                new ALU(ALU.Op.MULT, result, reg1, num);
                break;
            case sdiv:
                new ALU(ALU.Op.DIV, result, reg1, num);
                break;
            case srem:
                new ALU(ALU.Op.SREM, result, reg1, num);
                break;
            case and:
                new ALU(ALU.Op.AND, result, reg1, num);
                break;
            case or:
                new ALU(ALU.Op.OR, result, reg1, num);
                break;
        }
    }

    private void multOptimize(IrValue Lvalue, IrValue Rvalue, Register reg1, Register reg2, Register result) {
        boolean optimize = false;
        if (Lvalue instanceof IrConstInt) {
            optimize = multConstInt(Rvalue, (IrConstInt) Lvalue, reg2, result);
        }
        else if (Rvalue instanceof IrConstInt) {
            optimize = multConstInt(Lvalue, (IrConstInt) Rvalue, reg1, result);
        }
        if (!optimize) {
            loadValueToReg(Lvalue, reg1);
            loadValueToReg(Rvalue, reg2);
            generateALU(op, result, reg1, reg2);
        }
    }

    private boolean multConstInt(IrValue value, IrConstInt constInt, Register reg, Register result) {
        int num = constInt.getValue();
        if (num == 0) {
            new LI(result, 0);
            return true;
        } else if (num == 1) {
            loadValueToReg(value, result);
            return true;
        } else if (num == -1) {
            loadValueToReg(value, result);
            new ALU(ALU.Op.SUB, result, Register.ZERO, result);
            return true;
        } else {
            int shift = getTwoShiftNum(num);
            if (shift != -1) {
                loadValueToReg(value, reg);
                new SLL(shift, reg, result);
                return true;
            }
        }
        return false;
    }

    private int getTwoShiftNum(int num) {
        for (int i = 1; i < 32; i++) {
            if (num == 1 << i) {
                return i;
            }
        }
        return -1;
    }
}
