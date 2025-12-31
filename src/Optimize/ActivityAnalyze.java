package Optimize;

import midend.llvm.instr.AllocInstr;
import midend.llvm.value.*;

import java.util.ArrayList;
import java.util.HashSet;

public class ActivityAnalyze extends Optimize{
    //活跃变量分析，和课上讲的一样，先分析每个块的def,use，然后从后向前推in,out直到不变。
    @Override
    public void Optimize() {
        clearAnalysis();

        analyzeDefAndUse();

        analyzeInOut();
    }

    private void clearAnalysis(){
        for (IrFunction function : irModule.getFunctions()) {
            for (IrBasicBlock block : function.getBlocks()) {
                block.clearActivity();
            }
        }
    }

    private void analyzeDefAndUse() {
        for (IrFunction function : irModule.getFunctions()) {
            for (IrBasicBlock block : function.getBlocks()) {
                HashSet<IrValue> def = block.getDef();
                HashSet<IrValue> use = block.getUse();

                //TODO待补充
                // 对于所有的phi指令（尽管现在还没有插入phi），用到的所有值都是前面的基本块传来的，所以都是use


                //接下来是正常指令
                for (IrInstruction instr : block.getInstructions()) {
                    //先分析使用，这样就满足概念：使用在定义之前为use
                    for (IrValue value : instr.getUsedValues()) {
                            if (!def.contains(value) && isValue(value)) {
                                use.add(value);
                            }
                    }
                    //对指令自己

                    if (instr.haveName() && !use.contains(instr)) {
                        def.add(instr);
                    }
                }
            }
        }
    }

    private boolean isValue(IrValue irValue) {
        //其实就是不是常数并且不是基本块，而是实实在在的有虚拟寄存器值的变量
        return irValue instanceof IrInstruction || irValue instanceof IrParameter || irValue instanceof IrGlobalValue;
    }

    private void analyzeInOut(){
        // in[B] = use[B] 并 (out[B] - def[B])
        // out[B] = 并 in[P] P为B的后继基本块
        for (IrFunction irFunction : irModule.getFunctions()) {
            ArrayList<IrBasicBlock> blocks = irFunction.getBlocks();

            boolean haveChange = true;
            while (haveChange) {
                haveChange = false;
                // 对block进行逆序分析
                for (int i = blocks.size() - 1; i >= 0; i--) {
                    IrBasicBlock block = blocks.get(i);
                    HashSet<IrValue> def = block.getDef();
                    HashSet<IrValue> use = block.getUse();

                    HashSet<IrValue> out = new HashSet<>();
                    for (IrBasicBlock after : block.getAfters()) {
                        out.addAll(after.getInValues());
                    }

                    HashSet<IrValue> in = new HashSet<>();
                    //顺序不能改哦
                    in.addAll(out);
                    in.removeAll(def);
                    in.addAll(use);

                    if (!block.getInValues().equals(in) || !block.getOutValues().equals(out)) {
                        haveChange = true;
                        block.setInValues(in);
                        block.setOutValues(out);
                    }
                }
            }
        }
    }
}
