package midend.llvm.instr;

import backend.mips.Register;
import backend.mips.assembly.text.*;
import midend.llvm.constant.IrConstInt;
import midend.llvm.constant.IrConstString;
import midend.llvm.type.IrArrayType;
import midend.llvm.type.IrBaseType;
import midend.llvm.type.IrPointerType;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

public class GetPtrInstr extends IrInstruction {
    public GetPtrInstr(IrValue pointer, IrValue offset) {
        super(pointer instanceof IrConstString ? new IrPointerType(new IrBaseType(8)) :
                new IrPointerType(new IrBaseType(32)), InstrType.GET_PTR);
        addUseValue(pointer);
        addUseValue(offset);
    }

    public IrValue getPtr() {
        return values.get(0);
    }

    public IrValue getOffset() {
        return values.get(1);
    }

    @Override
    public String toString() {
        IrValue ptr = getPtr();
        IrValue offset = getOffset();
        if (ptr instanceof IrConstString) {
            return name + " = getelementptr " + ptr.getType() + ", " + ptr.getType() + "* " + ptr.getName()
                    +", i32 0, " + offset.getType().toString() + " " + offset.getName();
        } else {
            if (((IrPointerType)ptr.getType()).getTarget().isArray()) {
                return name + " = getelementptr " + ((IrPointerType) ptr.getType()).getTarget().toString() + ", " +
                        ptr.getType().toString() + " " + ptr.getName() + ", i32 0, "
                        + offset.getType().toString() + " " + offset.getName();
            } else {
                return name + " = getelementptr " + ((IrPointerType) ptr.getType()).getTarget().toString() + ", " +
                        ptr.getType().toString() + " " + ptr.getName() + ", "
                        + offset.getType().toString() + " " + offset.getName();
            }
        }
    }

    @Override
    public void toMips() {
        //由于字符串常量的缘故，这里分开处理，对于字符串常量不再取地址而是直接输出。
        if (getPtr() instanceof IrConstString) {
            new LA(getPtr().getMipsLabel(), Register.A0);
            new LI(Register.V0, 4);
            new Syscall();
        } else {
            Register pointerReg = getRegOrK0(getPtr());
            Register offsetReg = getRegOrK1(getOffset());
            Register resultReg = getRegOrK1(this);

            loadValueToReg(getPtr(), pointerReg);
            if (getOffset() instanceof IrConstInt) {
                new ALU(ALU.Op.ADD, resultReg, pointerReg, ((IrConstInt) getOffset()).getValue() * 4);
            } else {
                loadValueToReg(getOffset(), offsetReg);
                //这里将offset左移两位后保存到result中，防止修改原来的值。
                new SLL(2, offsetReg, Register.K1);//这里改为用K1是因为现有的寄存器分配策略会覆盖用到的值，但这里无法使pointer先用，所以用K1过渡。
                new ALU(ALU.Op.ADD, resultReg, pointerReg, Register.K1);
            }
            saveRegResultToValue(this, resultReg);
        }
    }
}
