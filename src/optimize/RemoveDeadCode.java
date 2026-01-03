package optimize;

import midend.llvm.instr.AllocInstr;
import midend.llvm.instr.CallInstr;
import midend.llvm.value.IrBasicBlock;
import midend.llvm.value.IrFunction;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

import java.util.HashMap;
import java.util.HashSet;

public class RemoveDeadCode extends Optimize {

    @Override
    public void Optimize() {
        for (IrFunction function : irModule.getFunctions()) {
            for (IrBasicBlock block : function.getBlocks()) {
                HashMap<IrValue, IrInstruction>  lastUseInstr = new HashMap<>();
                recordLastUse(block, lastUseInstr);
                HashSet<IrInstruction> needDelete = markDelete(block, lastUseInstr);
                block.getInstructions().removeAll(needDelete);
            }
        }
    }

    public void recordLastUse(IrBasicBlock block,  HashMap<IrValue, IrInstruction> lastUseInstr) {
        for (IrInstruction instruction : block.getInstructions()) {
            for (IrValue value : instruction.getUsedValues()) {
                //注意这里的value如果是基本块就不加进去，因为我们不会给基本块分配寄存器。
                if (!(value instanceof IrBasicBlock)) {
                    lastUseInstr.put(value, instruction);
                }
            }
        }
    }

    public HashSet<IrInstruction> markDelete(IrBasicBlock block, HashMap<IrValue, IrInstruction> lastUseInstr) {
        HashSet<IrInstruction> delete = new HashSet<>();
        for (IrInstruction instruction : block.getInstructions()) {
            if (!instruction.haveName()) {
                continue;
            }
            //注意这里alloca指令不删，因为后面可能要用；call指令也不删，因为即使不用返回值也要调用一遍函数。
            if (instruction instanceof AllocInstr || instruction instanceof CallInstr) {
                continue;
            }
            //如果在基本块内没有使用
            if (!lastUseInstr.containsKey(instruction)) {
                delete.add(instruction);
            }
        }
        return delete;
    }
}
