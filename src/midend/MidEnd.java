package midend;

import frontend.unit.CompUnit;
import midend.llvm.IrBuilder;
import midend.llvm.IrModule;
import midend.symbol.SymbolControl;
import midend.visit.Visitor;

import java.io.BufferedWriter;
import java.io.IOException;

public class MidEnd {
    private final CompUnit compUnit;
    private final IrModule module;
    private final BufferedWriter writer;

    public MidEnd(CompUnit compUnit, BufferedWriter writer) {
        this.compUnit = compUnit;
        this.writer = writer;
        module = new IrModule();
    }

    public void generate() {
        SymbolControl.init();
        IrBuilder.setIrModule(module);
        Visitor visitor = new Visitor(compUnit);
        visitor.analyze();
        print();
    }

    public void print() {
        try {
            writer.write(module.toString());
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public IrModule getIrModule() {
        return module;
    }
}
