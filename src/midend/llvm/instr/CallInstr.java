package midend.llvm.instr;

import backend.mips.MipsBuilder;
import backend.mips.Register;
import backend.mips.assembly.text.*;
import midend.llvm.IrBuilder;
import midend.llvm.type.IrBaseType;
import midend.llvm.value.IrFunction;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

import java.util.ArrayList;

public class CallInstr extends IrInstruction {

    public CallInstr(IrFunction function, ArrayList<IrValue> args) {
        super(function.getReturnType(), InstrType.CALL,
                function.getReturnType().isVoid()? "call" : IrBuilder.getLocalValueName());
        addUseValue(function);
        for (IrValue arg : args) {
            addUseValue(arg);
        }
    }

    @Override
    public boolean haveName() {
        return !name.equals("call");
    }

    public ArrayList<IrValue> getArgs() {
        ArrayList<IrValue> args = new ArrayList<>();
        args.addAll(values.subList(1, values.size()));
        return args;
    }

    public IrFunction getFunction() {
        return (IrFunction) values.get(0);
    }

    public boolean isVoid() {
        return ((IrFunction) values.get(0)).getReturnType().isVoid();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (!isVoid()) {
            sb.append(this.name + " = ");
        }
        sb.append("call " + type.toString() + " " + getFunction().getName() + "(");
        for (int i=0; i < getArgs().size(); i++) {
            IrValue arg = getArgs().get(i);
            sb.append(arg.getType().toString() + " " + arg.getName());
            if (i < getArgs().size() - 1) {
                sb.append(", ");
            }
        }
        sb.append(")");
        return sb.toString();
    }

    @Override
    public void toMips() {
        if (getFunction().getName().equals("@getint")) {
            getIntToMips();
        } else if (getFunction().getName().equals("@putint")) {
            putIntToMips();
        } else if (getFunction().getName().equals("@putstr")) {
            putStrToMips();
        } else {
            //TODO函数调用时要处理参数压栈，开辟栈帧。函数序言和函数尾声。
            //整个架构中的SP其实是FP，即栈底的指针
            //函数序言：保存现场，参数压栈
            int currentOffset = MipsBuilder.currentStackOffset;
            ArrayList<Register> allocatedRegisters = MipsBuilder.getAllocatedRegisters();
            saveCurrent(currentOffset, allocatedRegisters);
            currentOffset = currentOffset - allocatedRegisters.size() * 4 - 4;

            ArrayList<IrValue> args = getArgs();
            saveArgs(currentOffset, args);
            currentOffset -= args.size() * 4;

            //跳转函数

            new ALU(ALU.Op.ADD, Register.SP, Register.SP, currentOffset);//更新栈指针

            new JUMP(getFunction().getMipsLabel(), true);

            new ALU(ALU.Op.ADD, Register.SP, Register.SP, -currentOffset);


            //函数尾声：回退运行栈，恢复现场
            currentOffset = currentOffset + 4*allocatedRegisters.size() + 4 + args.size() * 4;
            recoverCurrent(currentOffset, allocatedRegisters);


            //保存返回值
            if (!isVoid()) {
                saveRegResultToValue(this, Register.V0);
            }
        }
    }

    private void saveCurrent(int currentOffset, ArrayList<Register> allocatedRegisters) {
        for (int i = 0; i < allocatedRegisters.size(); i++) {
            Register reg = allocatedRegisters.get(i);
            new LDST(reg, Register.SP, currentOffset - 4 * (i + 1), false);
        }
        new LDST(Register.RA, Register.SP, currentOffset - 4 * allocatedRegisters.size() - 4, false);
    }

    private void recoverCurrent(int currentOffset, ArrayList<Register> allocatedRegisters) {
        for (int i = 0; i < allocatedRegisters.size(); i++) {
            Register reg = allocatedRegisters.get(i);
            new LDST(reg, Register.SP, currentOffset - 4 * (i + 1), true);
        }
        new LDST(Register.RA, Register.SP, currentOffset - 4 * allocatedRegisters.size() - 4, true);
    }

    private void saveArgs(int currentOffset, ArrayList<IrValue> args) {
        for (int i = 0; i < args.size(); i++) {
            if (i < 4) {
                loadValueToReg(args.get(i), Register.getRegister(Register.A0.ordinal() + i));
            } else {
                Register temp = Register.K0;
                loadValueToReg(args.get(i), temp);
                new LDST(temp, Register.SP, currentOffset - (i + 1)*4, false);
            }
        }
    }

    private void getIntToMips() {
        new LI(Register.V0, 5);
        new Syscall();
        saveRegResultToValue(this,  Register.V0);
    }

    private void putIntToMips() {
        IrValue print = getArgs().get(0);

        loadValueToReg(print, Register.A0);
        new LI(Register.V0, 1);
        new Syscall();
    }

    private void putStrToMips() {
        //为了使GEP处理字符串时方便一些，这里不再处理putstr，而是交给GEP时处理。
    }
}
