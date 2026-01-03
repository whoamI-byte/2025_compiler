package optimize;

import midend.llvm.instr.*;
import midend.llvm.use.User;
import midend.llvm.value.*;

import java.util.HashMap;

public class Merge extends Optimize{
    //目前合并load的核心思路是在每一个基本块内合并，记录每个alloca指令或是全局变量在更新后的第一次load的值，
    // 从而将此次更新到下一次更新之间的load全替换为该值。
    @Override
    public void Optimize() {
        for (IrFunction function : irModule.getFunctions()) {
            for (IrBasicBlock block : function.getBlocks()) {
                mergeLoad(block);
                //合并计算式有BUG，暂时不合并
                //mergeAlu(block);
            }
        }
    }

    public void mergeLoad(IrBasicBlock block) {
        //这里的操作就是遍历所有指令，对于可以替换的load值进行替换。
        HashMap<IrValue, LoadInstr> lastLoadOfAddress = new HashMap<>();
        HashMap<IrValue, Boolean> isUpdatedOfAddress = new HashMap<>(); //在最近一次load后是否更新过
        HashMap<IrValue, Boolean> isUpdatedOfGlobal = new HashMap<>();
        for (IrInstruction instr :  block.getInstructions()) {

            if (instr instanceof AllocInstr) {
                isUpdatedOfAddress.put(instr, true);

            } else if (instr instanceof LoadInstr) {
                //如果是load，那么先判断对应的地址是否load过，如果是就替换，不是的话自己作为第一个load值。
                //注意这里的load对应的address可能不是本块内alloca出来的，因此可能不在哈希表中，这种情况等同于没load过。
                IrValue address = ((LoadInstr) instr).getAddressValue();
                //这里全局变量和局部变量要分开处理，因为全局变量会被函数调用修改。
                if (address instanceof IrGlobalValue) {
                    if (!isUpdatedOfGlobal.containsKey(address)) {
                        lastLoadOfAddress.put(address, (LoadInstr)  instr);
                        isUpdatedOfGlobal.put(address, false);
                    } else {
                        if (isUpdatedOfGlobal.get(address)) {
                            //如果更新过
                            lastLoadOfAddress.put(address, (LoadInstr) instr);
                            isUpdatedOfGlobal.put(address, false);
                        } else {
                            //这里进行替换
                            IrValue lastLoad = lastLoadOfAddress.get(address);
                            for (IrValue user : instr.getUsers()) {
                                ((User) user).changeMember(instr, lastLoad);
                            }
                        }
                    }

                } else {

                    if (!isUpdatedOfAddress.containsKey(address)) {
                        lastLoadOfAddress.put(address, (LoadInstr) instr);
                        isUpdatedOfAddress.put(address, false);
                    } else {
                        if (isUpdatedOfAddress.get(address)) {
                            //如果更新过
                            lastLoadOfAddress.put(address, (LoadInstr) instr);
                            isUpdatedOfAddress.put(address, false);
                        } else {
                            //这里进行替换
                            IrValue lastLoad = lastLoadOfAddress.get(address);
                            for (IrValue user : instr.getUsers()) {
                                ((User) user).changeMember(instr, lastLoad);
                            }
                        }
                    }
                }

            } else if (instr instanceof StoreInstr) {

                IrValue address = ((StoreInstr) instr).getAddressValue();
                if (address instanceof IrGlobalValue) {
                    isUpdatedOfGlobal.put(address, true);
                } else {
                    isUpdatedOfAddress.put(address, true);
                }

            } else if (instr instanceof CallInstr) {

                if (((CallInstr) instr).getFunction().isDeclared()) {
                    continue;
                }
                //如果不是putint,putstr,getint，那么就有可能更改全局变量。
                for (IrValue global : isUpdatedOfGlobal.keySet()) {
                    isUpdatedOfGlobal.put(global, true);
                }

            }
        }
    }

    public void mergeAlu(IrBasicBlock block) {
        DagBuilder dagBuilder = new DagBuilder();
        for (IrInstruction instr : block.getInstructions()) {
            if (instr instanceof AluInstr aluInstr) {
                DagNode node = dagBuilder.build(aluInstr);
                if (node.getValue() != aluInstr && node.getValue() instanceof AluInstr) {
                    //说明已存在对应计算,需要替换
                    for (IrValue user : aluInstr.getUsers()) {
                        ((User) user).changeMember(aluInstr, node.getValue());
                    }
                }
            }
        }
    }
}
