package midend.llvm;

import backend.mips.Register;
import backend.mips.assembly.text.JUMP;
import backend.mips.assembly.text.LABEL;
import backend.mips.assembly.text.LI;
import backend.mips.assembly.text.Syscall;
import midend.llvm.constant.IrConstString;
import midend.llvm.value.IrFunction;
import midend.llvm.value.IrGlobalValue;

import java.util.ArrayList;
import java.util.Formattable;

public class IrModule {
    //函数声明
    private final ArrayList<String> declares = new ArrayList<>();
    private final ArrayList<IrGlobalValue> globals = new ArrayList<>();
    private final ArrayList<IrConstString> constStrings = new ArrayList<>();
    private final ArrayList<IrFunction> functions = new ArrayList<>();

    public IrModule() {
        //TODO 将库函数的声明加进来
        declares.add("declare i32 @getint()\n");
        declares.add("declare void @putint(i32)\n" +
                     "declare void @putch(i32)\n" +
                     "declare void @putstr(i8*)\n");
    }

    public void addGlobal(IrGlobalValue global) {
        globals.add(global);
    }

    public void addFunction(IrFunction function) {
        functions.add(function);
    }

    public void addConstString(IrConstString constString) {
        constStrings.add(constString);
    }

    public ArrayList<IrFunction> getFunctions() {
        return functions;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (String declare : declares) {
            sb.append(declare);
        }
        sb.append("\n");
        for (IrGlobalValue global: globals) {
            sb.append(global.toString());
            sb.append("\n");
        }
        for (IrConstString constString: constStrings) {
            sb.append(constString.toString());
            sb.append("\n");
        }
        sb.append("\n");
        for (IrFunction function: functions) {
            function.check();
            sb.append(function.toString());
            sb.append("\n");
        }

        return sb.toString();
    }

    public void toMips() {
        for (IrGlobalValue global: globals) {
            global.toMips();
        }
        for (IrConstString constString: constStrings) {
            constString.toMips();
        }

        new JUMP("main", true);
        new JUMP("goodbye", false);
        for (IrFunction function: functions) {
            function.toMips();
        }

        new LABEL("goodbye");
        new LI(Register.V0, 10);
        new Syscall();
    }
}
