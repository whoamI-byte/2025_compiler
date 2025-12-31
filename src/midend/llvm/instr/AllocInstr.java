package midend.llvm.instr;

import backend.mips.MipsBuilder;
import backend.mips.Register;
import backend.mips.assembly.text.ALU;
import backend.mips.assembly.text.LDST;
import midend.llvm.type.IrArrayType;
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

    //转化为MIPS时，首先要在栈上申请一片空间，然后得到指向对应地址的指针。
    @Override
    public void toMips() {
        int offset = 0;
        if (((IrPointerType)getType()).getTarget() instanceof IrArrayType) {
            offset = ((IrArrayType) ((IrPointerType)getType()).getTarget()).getElementSize() * 4;
        } else {
            offset = 4;
        }
        MipsBuilder.allocateSpace(offset);
        Register register = MipsBuilder.getValueToRegister(this);
        int pointerOffset = MipsBuilder.currentStackOffset;

        if (register != null) {
            //TODO为什么不等于null? 因为这个指令可能是分配了寄存器的。这里的寄存器存储的并不是实际的对象的地址，
            // 而是指向这个地址的指针，也就是alloca这个指令本身的值。
            new ALU(ALU.Op.ADD, register, Register.SP, pointerOffset);
        } else {
            //没有分配，则溢出到栈中。
            new ALU(ALU.Op.ADD, Register.K0, Register.SP, pointerOffset);
            //用K0当作中间存储。
            pointerOffset = MipsBuilder.allocateStackForValue(this);
            new LDST(Register.K0, Register.SP, pointerOffset, false);
            //将对象地址存到指针对应的地址。
        }
    }
}
