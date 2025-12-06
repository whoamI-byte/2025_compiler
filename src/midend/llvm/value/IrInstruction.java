package midend.llvm.value;

import midend.llvm.IrBuilder;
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
}
