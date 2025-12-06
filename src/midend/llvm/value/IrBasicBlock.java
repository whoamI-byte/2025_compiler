package midend.llvm.value;

import midend.llvm.type.IrBasicBlockType;

import java.util.ArrayList;

public class IrBasicBlock extends IrValue{
    private final IrFunction function;
    private final ArrayList<IrInstruction> instructions;
    private ArrayList<IrBasicBlock> preds = new ArrayList<>();

    public IrBasicBlock(String name, IrFunction function) {
        super(IrBasicBlockType.BasicBlock, name);
        this.function = function;
        this.instructions = new ArrayList<>();
    }

    public void addInstruction(IrInstruction instruction) {
        instructions.add(instruction);
    }

    public ArrayList<IrBasicBlock> getPreds() {
        return preds;
    }

    public void addPred(IrBasicBlock pred) {
        preds.add(pred);
    }

    public String getLabel() {
        return name;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(name).append(":\n");
        for (IrInstruction instruction : instructions) {
            sb.append(instruction.toString() + "\n");
        }
        return sb.toString();
    }
}
