package midend.llvm.value;

import midend.llvm.IrBuilder;
import midend.llvm.instr.BrInstr;
import midend.llvm.type.IrFunctionType;
import midend.llvm.type.IrType;

import java.util.ArrayList;

public class IrFunction extends IrValue {

    private ArrayList<IrBasicBlock> blocks;//内部的基本块

    //函数参数：
    private ArrayList<IrParameter> parameters;

    public IrFunction(IrType type, String name) {
        super(type, name);
        blocks = new ArrayList<>();
        parameters = new ArrayList<>();
    }

    public void addBlock(IrBasicBlock block) {
        blocks.add(block);
    }

    public IrType getReturnType() {
        return type;
    }

    public void addParameter(IrParameter parameter) {
        parameters.add(parameter);
    }

    @Override
    public String toString() {
        IrBuilder.clearLocalCounter();
        StringBuilder sb = new StringBuilder();
        sb.append("define dso_local " + type.toString() + " " + name + "(");
        for (int i = 0; i < parameters.size(); i++) {
            parameters.get(i).setName(IrBuilder.getLocalValueName());
            sb.append(parameters.get(i).toString());
            if (i < parameters.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append(") {\n");
        for (int i = 0; i < blocks.size(); i++) {
            IrBasicBlock block = blocks.get(i);
            block.check();
            if (block.isEmpty && i < blocks.size() - 1) {
                IrBuilder.setCurrentBasicBlock(block);
                new BrInstr(blocks.get(i + 1));
                blocks.get(i+1).addPred(block);
            }
            sb.append(block.toString());
        }
        sb.append("}\n");
        return sb.toString();
    }
}
