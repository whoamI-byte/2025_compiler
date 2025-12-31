package Optimize;

import backend.mips.Register;
import midend.llvm.instr.AllocInstr;
import midend.llvm.value.IrBasicBlock;
import midend.llvm.value.IrFunction;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class RegisterAllocator {
    private final IrFunction irFunction;
    private final ArrayList<Register> registersForAlloca;
    private final ArrayList<Register> usableRegisters;
    //函数中的所有值对应的寄存器（没有则代表需要溢出到栈）
    private HashMap<IrValue, Register> valueToRegister;
    //已分配的寄存器对应值
    private HashMap<Register, IrValue> registerToValue;
    //已访问标记
    private HashSet<IrBasicBlock> visitedBlocks;

    public RegisterAllocator(IrFunction irFunction) {
        this.irFunction = irFunction;
        usableRegisters = Register.getLocalRegisters();
        valueToRegister = irFunction.getValueToRegister();
        registerToValue = new HashMap<>();
        visitedBlocks = new HashSet<>();
        registersForAlloca = Register.getRegistersForAllocate();
    }

    //由于没有进行公共子表达式合并和无用代码删除，我们无法进行规范的寄存器分配，因此决定先采用一个丐版分配
    //即只考虑alloca指令的跨块活跃性，对于其他IrValue都是在基本块内最后一次使用的地方释放。
    //再简化一下，对于alloca我们暂时默认整个函数内活跃，后续的优化看情况。
    public void simplyAllocate(IrBasicBlock block) {
        HashMap<IrValue, IrInstruction> lastUseInstr = new HashMap<>();

        recordLastUse(block, lastUseInstr);

        allocateBlock(block, lastUseInstr);
        visitedBlocks.add(block);

        for (IrBasicBlock child : block.getAfters()) {
            if (visitedBlocks.contains(child)) {
                continue;
            }
            simplyAllocate(child);
        }

    }

    public void allocateBlock(IrBasicBlock block, HashMap<IrValue, IrInstruction> lastUseInstr) {
        for (IrInstruction instr :  block.getInstructions()) {
            //先不给alloca指令分寄存器
            if (instr instanceof AllocInstr) {
                allocateForAlloca(instr);
                continue;
            }
            //释放使用的值（如果可以），并为当前指令分配寄存器
            for (IrValue useValue : instr.getUsedValues()) {
                if (lastUseInstr.get(useValue) == instr) {
                    if (useValue instanceof  AllocInstr) {
                        continue;
                    }
                    simplyFree(useValue);
                }
            }
            allocateForInstr(instr);
            if (lastUseInstr.get(instr) == null) {
                simplyFree(instr);
            }
        }
    }

    public void allocateForAlloca(IrInstruction allocInstr) {
        Set<Register> allocated = registerToValue.keySet();
        for (Register register : registersForAlloca) {
            if (!allocated.contains(register)) {
                //说明该寄存器是空闲的
                valueToRegister.put(allocInstr, register);
                registerToValue.put(register, allocInstr);
                return;
            }
        }
    }

    public void simplyFree(IrValue value) {
        if (valueToRegister.containsKey(value)) {
            Register register = valueToRegister.get(value);
            registerToValue.remove(register);
        }
    }

    public void allocateForInstr(IrInstruction instruction) {
        //这里haveName，即是否有虚拟寄存器——也就是值。
        if (instruction.haveName()) {
            //接下来看哪个寄存器是空闲的，分配给指令。
            Set<Register> allocated = registerToValue.keySet();
            for (Register register : usableRegisters) {
                if (!allocated.contains(register)) {
                    //说明该寄存器是空闲的
                    valueToRegister.put(instruction, register);
                    registerToValue.put(register, instruction);
                    return;
                }
            }
        }
    }


    //目前的分配策略受制于没有实现公共子表达式合并，因此实际上大多数irvalue并不会被使用第二次，所以我们所实现的
    //下面的标准分配策略只是为之后的优化留下接口。

    public void allocate(IrBasicBlock block) {
        //整体的分配思路就是存储最后一次使用的位置，自己的define和之后不会再用的值。
        HashSet<IrValue> neverUseLater =  new HashSet<>();
        HashSet<IrValue> defineInBlock = new HashSet<>();
        HashMap<IrValue, IrInstruction> lastUseInstr = new HashMap<>();

        //首先统计指令在块内的最后一次使用位置。
        recordLastUse(block, lastUseInstr);

        //然后为当前块分配寄存器
        allocateForOne(block, neverUseLater, defineInBlock, lastUseInstr);
        visitedBlocks.add(block);

        //接着遍历后继结点，分别分配寄存器，注意子节点之间是平行的，因此需要记录进入时的
        //寄存器分配状态，递归返回时需要恢复寄存器状态。
        for (IrBasicBlock child : block.getAfters()) {
            if (visitedBlocks.contains(child)) {
                continue;
            }
            allocateForChlid(child);
        }

        //下面是递归用的释放和恢复寄存器。

        freeDefine(defineInBlock);

        //注意这里的neverUse实际上是在该块之后不会再用，但这里要返回上一层，其他分支可能还要用，所以要恢复。
        recoverRegisterMap(defineInBlock, neverUseLater);
    }

    public void recordLastUse(IrBasicBlock block, HashMap<IrValue, IrInstruction> lastUseInstr) {
        for (IrInstruction instruction : block.getInstructions()) {
            for (IrValue value : instruction.getUsedValues()) {
                //注意这里的value如果是基本块就不加进去，因为我们不会给基本块分配寄存器。
                if (!(value instanceof IrBasicBlock)) {
                    lastUseInstr.put(value, instruction);
                }
            }
        }
    }

    public void allocateForOne(IrBasicBlock block, HashSet<IrValue> neverUseLater, HashSet<IrValue> defineInBlock,
                               HashMap<IrValue, IrInstruction> lastUseInstr) {
    }

    public void allocateForChlid(IrBasicBlock block) {

    }

    public void freeDefine(HashSet<IrValue> defineInBlock) {

    }

    public void recoverRegisterMap(HashSet<IrValue> defineInBlock, HashSet<IrValue> neverUseLater) {

    }
}
