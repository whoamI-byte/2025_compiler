package midend.llvm.value;

import backend.mips.MipsBuilder;
import backend.mips.Register;
import backend.mips.assembly.text.LABEL;
import backend.mips.assembly.text.LDST;
import midend.llvm.IrBuilder;
import midend.llvm.instr.BrInstr;
import midend.llvm.type.IrFunctionType;
import midend.llvm.type.IrType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

public class IrFunction extends IrValue {

    //value-寄存器表
    private HashMap<IrValue, Register> valueToRegister = new HashMap<>();

    private ArrayList<IrBasicBlock> blocks;//内部的基本块

    //函数参数：
    private ArrayList<IrParameter> parameters;

    public IrFunction(IrType type, String name) {
        super(type, name);
        blocks = new ArrayList<>();
        parameters = new ArrayList<>();
    }

    public boolean isDeclared() {
        return name.equals("@getint") || name.equals("@putint") || name.equals("@putstr");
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

    public ArrayList<IrBasicBlock> getBlocks() {
        return blocks;
    }

    public HashMap<IrValue, Register> getValueToRegister() {
        return valueToRegister;
    }

    public void check() {
        checkBlock();
        mergeBlock();
    }

    public void checkBlock() {
        for (int i = 0; i < blocks.size(); i++) {
            IrBasicBlock block = blocks.get(i);
            block.check();
            if (block.isEmpty && i < blocks.size() - 1) {
                IrBuilder.setCurrentBasicBlock(block);
                new BrInstr(blocks.get(i + 1));
                blocks.get(i+1).addPred(block);
            }
        }
    }

    public void mergeBlock() {
        IrBuilder.setCurrentFunction(this);
        Iterator<IrBasicBlock> iterator = blocks.iterator();
        while (iterator.hasNext()) {
            IrBasicBlock block = iterator.next();
            if (block.mergeBlock()) {
                iterator.remove();
            }
        }
    }

    public void deleteBlock(IrBasicBlock block) {
        blocks.remove(block);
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
//        for (int i = 0; i < blocks.size(); i++) {
//            IrBasicBlock block = blocks.get(i);
//            block.check();
//            if (block.isEmpty && i < blocks.size() - 1) {
//                IrBuilder.setCurrentBasicBlock(block);
//                new BrInstr(blocks.get(i + 1));
//                blocks.get(i+1).addPred(block);
//            }
//            sb.append(block.toString());
//        }
        for (int i = 0; i < blocks.size(); i++) {
            sb.append(blocks.get(i).toString());
        }

        sb.append("}\n");
        return sb.toString();
    }

    @Override
    public void toMips() {

        new LABEL(name.substring(1));
        MipsBuilder.setNewFunction(this);
        //为参数分配寄存器或栈空间
        for (int i = 0; i < parameters.size(); i++) {
            if (i < 4) {
                MipsBuilder.allocateRegForParam(parameters.get(i),
                        Register.getRegister(i + Register.A0.ordinal()));
            } else {
                int address = MipsBuilder.allocateStackForValue(parameters.get(i));
                new LDST(Register.K0, Register.SP, (parameters.size() - i - 1) * 4, true);
                new LDST(Register.K0, Register.SP, address, false);
            }

        }

        for (IrBasicBlock block : blocks) {
            block.toMips();
        }
    }
}
