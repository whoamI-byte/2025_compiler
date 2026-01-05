package backend;

import backend.mips.MipsBuilder;
import backend.mips.MipsModule;
import frontend.AllErrors;
import midend.llvm.IrModule;

import java.io.BufferedWriter;
import java.io.IOException;

public class BackEnd {
    private final MipsModule mipsModule = new MipsModule();
    private final IrModule irModule;
    private BufferedWriter writer;

    public BackEnd(IrModule module, BufferedWriter writer) {
        this.irModule = module;
        this.writer = writer;
    }

    public void toMips() throws IOException {
        if (AllErrors.haveError()) {
            return;
        }
        //正确的源程序才生成mips
        MipsBuilder.setMipsModule(mipsModule);
        irModule.toMips();
        mipsModule.print(writer);

    }
}
