package midend.llvm.value;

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
        StringBuilder sb = new StringBuilder();
        sb.append("define dso_local " + type.toString() + " " + name + "(");
        for (int i = 0; i < parameters.size(); i++) {
            sb.append(parameters.get(i).toString());
            if (i < parameters.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append(") {\n");
        for (IrBasicBlock block : blocks) {
            sb.append(block.toString());
        }
        sb.append("}\n");
        return sb.toString();
    }
}
