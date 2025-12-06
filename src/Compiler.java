import java.io.*;
import java.nio.Buffer;

import frontend.*;
import midend.MidEnd;
import midend.symbol.SymbolControl;
import midend.visit.Visitor;

public class Compiler {
    public static void main(String[] args) throws IOException{

        PushbackReader reader = new PushbackReader(new FileReader("testfile.txt"));
        BufferedWriter errorWriter = new BufferedWriter(new FileWriter("error.txt", true));
        BufferedWriter llvmWriter = new BufferedWriter(new FileWriter("llvm_ir.txt", false));
        SymbolControl.setWriter(null);
        SymbolControl.setErrorWriter(errorWriter);
        Parser parser = new Parser(reader, null, errorWriter);
        parser.parse();
        MidEnd midEnd = new MidEnd(parser.getRootUnit(), llvmWriter);
        midEnd.generate();
        reader.close();
        llvmWriter.close();
        errorWriter.close();
    }
}
