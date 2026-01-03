package optimize;

import midend.llvm.IrModule;

public class Optimize {
    public static boolean turn_on = true;
    public static IrModule irModule;

    public void Optimize() {};

    public static void setIrModule(IrModule Module) {
        irModule = Module;
    }
}
