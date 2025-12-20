package midend.llvm.value;

import backend.mips.MipsBuilder;
import backend.mips.Register;
import backend.mips.assembly.text.LA;
import backend.mips.assembly.text.LDST;
import backend.mips.assembly.text.LI;
import backend.mips.assembly.text.MOVE;
import midend.llvm.IrBuilder;
import midend.llvm.constant.IrConstInt;
import midend.llvm.constant.IrConstString;
import midend.llvm.instr.InstrType;
import midend.llvm.instr.ReturnInstr;
import midend.llvm.type.IrType;
import midend.llvm.use.User;

public class IrInstruction extends User {
    protected final InstrType instrType;

    public IrInstruction(IrType irType, InstrType instrType) {
        super(irType, IrBuilder.getLocalValueName());
        this.instrType = instrType;
        IrBuilder.addInstruction(this);
    }

    public IrInstruction(IrType irType, InstrType instrType, String name) {
        super(irType, name);
        this.instrType = instrType;
        IrBuilder.addInstruction(this);
    }

    public boolean haveName() {
        return true;
    }

    //用来最后输出时统一分配名字
    public void setName(String name) {
        this.name = name;
    }

    public void loadValueToReg(IrValue irValue, Register targetRegister) {
        if (irValue instanceof IrConstInt) {
            new LI(targetRegister, ((IrConstInt) irValue).getValue());
            return;
        }

        // 如果是全局变量
        if (irValue instanceof IrGlobalValue irGlobalValue) {
            new LA(irValue.getMipsLabel(),targetRegister);
            return;
        }

        // 如果在寄存器中
        Register valueRegister = MipsBuilder.getValueToRegister(irValue);
        if (valueRegister != null) {
            if (valueRegister == targetRegister) {
                return;
            }
            new MOVE(targetRegister, valueRegister);
            return;
        }
        // 不在寄存器中，即在内存中，（没有则分配一块内存）
        Integer stackValueOffset = MipsBuilder.getStackOffset(irValue);
        if (stackValueOffset == null) {
            stackValueOffset = MipsBuilder.allocateStackForValue(irValue);
        }
        new LDST(targetRegister, Register.SP, stackValueOffset, true);
    }

    public void saveRegResultToValue(IrValue irValue, Register resultRegister) {
        Register saveRegister = MipsBuilder.getValueToRegister(irValue);
        if (saveRegister != null) {
            if (saveRegister == resultRegister) {
                return;
            }
            new MOVE(saveRegister,  resultRegister);
        } else {
            int stackoffset = MipsBuilder.allocateStackForValue(irValue);
            new LDST(resultRegister, Register.SP, stackoffset, false);
        }
    }

    public Register getRegOrK0(IrValue irValue) {
        Register reg = MipsBuilder.getValueToRegister(irValue);
        return reg == null ? Register.T8 : reg;
    }

    public Register getRegOrK1(IrValue irValue) {
        Register reg = MipsBuilder.getValueToRegister(irValue);
        return reg == null ? Register.T9 : reg;
    }

}
