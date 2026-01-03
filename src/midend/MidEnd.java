package midend;

import optimize.*;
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
    private final BufferedWriter optimizeWriter;

    public MidEnd(CompUnit compUnit, BufferedWriter writer, BufferedWriter optimizeWriter) {
        this.compUnit = compUnit;
        this.writer = writer;
        this.optimizeWriter = optimizeWriter;
        module = new IrModule();
    }

    public void generate() {
        SymbolControl.init();
        IrBuilder.setIrModule(module);
        Visitor visitor = new Visitor(compUnit);
        visitor.analyze();
        printOrigin();
        if (Optimize.turn_on) {
            Optimize.setIrModule(module);
            //new ActivityAnalyze().Optimize();
            new MergeLoad().Optimize();
            new RemoveDeadCode().Optimize();
            new AllocateRegister().Optimize();
        }
        printOptimized();
    }

    public void printOrigin() {
        try {
            writer.write(module.toString());
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void printOptimized() {
        try {
            optimizeWriter.write(module.toString());
            optimizeWriter.newLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public IrModule getIrModule() {
        return module;
    }
}
