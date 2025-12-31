package backend.mips;

import backend.mips.assembly.Assembly;
import midend.llvm.value.IrFunction;
import midend.llvm.value.IrParameter;
import midend.llvm.value.IrValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class MipsBuilder {
    private static MipsModule currentModule;

    public static int currentStackOffset = 0;
    private static HashMap<IrValue, Integer> stackOffsetValueMap;

    //为了将LLVM中用到的值转化为对应的寄存器，我们需要构建两个哈希表，分别用于查找对应的寄存器和释放寄存器更新对应的IRVALUE。
    //我们的表在每次进入函数时会重置。
    private static HashMap<IrValue, Register> irValueToRegister = new HashMap<>();

    public static void setMipsModule(MipsModule mipsModule) {
        currentModule = mipsModule;
    }

    public static void addData(Assembly assembly) {
        currentModule.addData(assembly);
    }

    public static void addText(Assembly assembly) {
        currentModule.addText(assembly);
    }

    public static void setNewFunction(IrFunction irFunction) {
        //设置寄存器表，这样不会清掉之前的
        irValueToRegister = irFunction.getValueToRegister();
        //重置栈帧。
        stackOffsetValueMap = new HashMap<>();
        currentStackOffset = 0;
    }

    public static Register getValueToRegister(IrValue irValue) {
        return irValueToRegister.get(irValue);
    }

    public static void allocateRegForParam(IrParameter irParameter, Register register) {
        irValueToRegister.put(irParameter, register);
    }

    public static Integer getStackOffset(IrValue irValue) {
        return stackOffsetValueMap.get(irValue);
    }

    public static Integer allocateStackForValue(IrValue irValue) {
        Integer address = stackOffsetValueMap.get(irValue);
        if (address == null) {
            currentStackOffset -= 4;
            address = currentStackOffset;
            stackOffsetValueMap.put(irValue, address);
        }
        return address;
    }

    public static void allocateSpace(int offset) {
        currentStackOffset -= offset;
    }

    public static ArrayList<Register> getAllocatedRegisters() {
        //注意这里会将整个函数的寄存器分配情况都保存
        HashSet<Register> allocated =  new HashSet<>(irValueToRegister.values());
        return new ArrayList<>(allocated);
    }
}
