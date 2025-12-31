package midend.llvm.value;

import backend.mips.assembly.text.LABEL;
import midend.llvm.IrBuilder;
import midend.llvm.instr.BrInstr;
import midend.llvm.instr.ReturnInstr;
import midend.llvm.type.IrBasicBlockType;

import java.util.ArrayList;
import java.util.HashSet;

public class IrBasicBlock extends IrValue{
    private final IrFunction function;
    private final ArrayList<IrInstruction> instructions;
    private ArrayList<IrBasicBlock> preds = new ArrayList<>();
    private ArrayList<IrBasicBlock> afters = new ArrayList<>();
    public boolean isEmpty = false;

    //下面是活跃变量分析的数据结构
    private HashSet<IrValue> inValues = new HashSet<>();
    private HashSet<IrValue> outValues = new HashSet<>();
    private final HashSet<IrValue> def = new HashSet<>();
    private final HashSet<IrValue> use = new HashSet<>();

    public HashSet<IrValue> getInValues() {
        return inValues;
    }
    public HashSet<IrValue> getOutValues() {
        return outValues;
    }
    public HashSet<IrValue> getDef() {
        return def;
    }
    public HashSet<IrValue> getUse() {
        return use;
    }

    public void setInValues(HashSet<IrValue> inValues) {
        this.inValues = inValues;
    }

    public void setOutValues(HashSet<IrValue> outValues) {
        this.outValues = outValues;
    }

    public void clearActivity() {
        inValues.clear();
        outValues.clear();
        def.clear();
        use.clear();
    }

    public IrBasicBlock(String name, IrFunction function) {
        super(IrBasicBlockType.BasicBlock, name);
        this.function = function;
        this.instructions = new ArrayList<>();
    }

    public void addInstruction(IrInstruction instruction) {
        instructions.add(instruction);
    }

    public ArrayList<IrInstruction> getInstructions() {
        return instructions;
    }

    public ArrayList<IrBasicBlock> getPreds() {
        return preds;
    }

    public ArrayList<IrBasicBlock> getAfters() {
        return afters;
    }

    public void addPred(IrBasicBlock pred) {
        preds.add(pred);
        pred.addAfter(this);
    }

    public void addAfter(IrBasicBlock after) {
        afters.add(after);
    }

    public void removePred(IrBasicBlock pred) {
        preds.remove(pred);
    }

    public IrInstruction lastInstructionI() {
        if (instructions.size() > 0) {
            return instructions.get(instructions.size() - 1);
        }
        return null;
    }

    public String getLabel() {
        return name;
    }

    public void check() {
        int first_jump = -1;
        for (int i = 0; i < this.instructions.size(); i++) {
            IrInstruction instruction = this.instructions.get(i);
            if (instruction instanceof BrInstr || instruction instanceof ReturnInstr) {
                first_jump = i;
                break;
            }
        }
        if (this.instructions.size() == 0) {
            isEmpty = true;
        }
        if (first_jump < this.instructions.size() - 1 && (first_jump != -1)) {
            instructions.subList(first_jump + 1, instructions.size()).clear();
        }
    }

    public String getMipsLabel() {
        return function.getName().substring(1) +"_" + name;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(name).append(":");
        if (!preds.isEmpty()) {
            sb.append("                                                ; preds = ");
        }
        for (int i = 0; i < preds.size(); i++) {
            IrBasicBlock pred = preds.get(i);
            sb.append("%" + pred.getName());
            if (i != preds.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("\n");

        for (IrInstruction instruction : instructions) {
            if (instruction.haveName()) {
                instruction.setName(IrBuilder.getLocalValueName());
            }
            sb.append(instruction.toString() + "\n");
        }
        return sb.toString();
    }

    @Override
    public void toMips() {
        new LABEL(getMipsLabel());
        for (IrInstruction instruction : instructions) {
            instruction.toMips();
        }
    }

    public BrInstr getLastBranchInstruction() {
        if (instructions.size() > 0 && instructions.get(instructions.size() - 1) instanceof BrInstr) {
            return (BrInstr) instructions.get(instructions.size() - 1);
        }
        return null;
    }

    public boolean mergeBlock() {
        if (!this.instructions.isEmpty() && instructions.get(0) instanceof BrInstr) {
            BrInstr brInstr = (BrInstr)instructions.get(0);
            if (brInstr.isMust()) {
                //这里合并基本块
                IrBasicBlock destination = brInstr.getDestBlock();
                if (destination == this) {
                    return false;
                }
                for (IrBasicBlock pred : preds) {
                    if (pred.getLastBranchInstruction() != null) {
                        pred.getLastBranchInstruction().changeMember(this, destination);
                        destination.addPred(pred);
                    }
                }
                destination.removePred(this);
                return true;
            }
            return false;
        }
        return false;
    }
}
