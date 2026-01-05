import java.io.*;
import java.nio.Buffer;

import backend.BackEnd;
import frontend.*;
import midend.MidEnd;
import midend.symbol.SymbolControl;
import midend.visit.Visitor;

public class Compiler {
    public static void main(String[] args) throws IOException{

        PushbackReader reader = new PushbackReader(new FileReader("testfile.txt"));
        BufferedWriter optimizeWriter = new BufferedWriter(new FileWriter("llvm_optimize.txt", false));
        BufferedWriter llvmWriter = new BufferedWriter(new FileWriter("llvm_ir.txt", false));
        BufferedWriter mipsWriter = new BufferedWriter(new FileWriter("mips.txt", false));
        BufferedWriter errorWriter = new BufferedWriter(new FileWriter("error.txt", false));
        BufferedWriter symbolWriter = new BufferedWriter(new FileWriter("symbol.txt", false));
        SymbolControl.setWriter(symbolWriter);
        SymbolControl.setErrorWriter(errorWriter);
        Parser parser = new Parser(reader, null, null);
        parser.parse();
        MidEnd midEnd = new MidEnd(parser.getRootUnit(), llvmWriter, optimizeWriter);
        midEnd.generate();
        BackEnd backEnd = new BackEnd(midEnd.getIrModule(), mipsWriter);
        backEnd.toMips();
        errorWriter.close();
        reader.close();
        mipsWriter.close();
        llvmWriter.close();
        optimizeWriter.close();
        symbolWriter.close();
    }
}
