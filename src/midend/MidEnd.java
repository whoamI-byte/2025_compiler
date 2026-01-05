package midend;

import frontend.AllErrors;
import midend.visit.VisitorStmt;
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
    private IrModule module;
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
        VisitorStmt.isGenerating = false;
        visitor.analyze();
        try {
            SymbolControl.print();
        } catch (IOException e) {
            throw new RuntimeException("语义分析输出错误时发生错误");
        }
        if (AllErrors.haveError()) {
            return;
        }
        //如果是正确的程序则输出LLVM并优化
        module = new IrModule();
        SymbolControl.init();
        IrBuilder.setIrModule(module);
        visitor = new Visitor(compUnit);
        VisitorStmt.isGenerating = true;
        visitor.analyze();
        printOrigin();
        if (Optimize.turn_on) {
            Optimize.setIrModule(module);
            //new ActivityAnalyze().Optimize();
            new Merge().Optimize();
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
