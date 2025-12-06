package midend.llvm.value;

public class IrLoop {
    private IrBasicBlock condition;
    private IrBasicBlock updateBlock;
    private IrBasicBlock cycle;
    private IrBasicBlock falseBlock;

    public IrLoop(IrBasicBlock condBlock, IrBasicBlock cycleBlock, IrBasicBlock falseBlock, IrBasicBlock updateBlock) {
        this.condition = condBlock;
        this.updateBlock = updateBlock;
        this.cycle = cycleBlock;
        this.falseBlock = falseBlock;
    }

    public IrBasicBlock getCondition() {
        return condition;
    }
    public IrBasicBlock getUpdateBlock() {
        return updateBlock;
    }
    public IrBasicBlock getCycle() {
        return cycle;
    }
    public IrBasicBlock getFalseBlock() {
        return falseBlock;
    }
}
