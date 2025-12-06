package midend.llvm.instr;

import midend.llvm.IrBuilder;
import midend.llvm.type.IrBaseType;
import midend.llvm.value.IrFunction;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

import java.util.ArrayList;

public class CallInstr extends IrInstruction {

    public CallInstr(IrFunction function, ArrayList<IrValue> args) {
        super(function.getReturnType(), InstrType.CALL,
                function.getReturnType().isVoid()? "call" : IrBuilder.getLocalValueName());
        addUseValue(function);
        for (IrValue arg : args) {
            addUseValue(arg);
        }
    }

    @Override
    public boolean haveName() {
        return !name.equals("call");
    }

    public ArrayList<IrValue> getArgs() {
        ArrayList<IrValue> args = new ArrayList<>();
        args.addAll(values.subList(1, values.size()));
        return args;
    }

    public IrFunction getFunction() {
        return (IrFunction) values.get(0);
    }

    public boolean isVoid() {
        return ((IrFunction) values.get(0)).getReturnType().isVoid();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (!isVoid()) {
            sb.append(this.name + " = ");
        }
        sb.append("call " + type.toString() + " " + getFunction().getName() + "(");
        for (int i=0; i < getArgs().size(); i++) {
            IrValue arg = getArgs().get(i);
            sb.append(arg.getType().toString() + " " + arg.getName());
            if (i < getArgs().size() - 1) {
                sb.append(", ");
            }
        }
        sb.append(")");
        return sb.toString();
    }
}
