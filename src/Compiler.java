import java.io.*;
import frontend.*;
import midend.symbol.SymbolControl;
import midend.visit.Visitor;

public class Compiler {
    public static void main(String[] args) throws IOException{

        PushbackReader reader = new PushbackReader(new FileReader("testfile.txt"));
        BufferedWriter writer = new BufferedWriter(new FileWriter("symbol.txt", true));
        BufferedWriter errorWriter = new BufferedWriter(new FileWriter("error.txt", true));
        SymbolControl.setWriter(writer);
        SymbolControl.setErrorWriter(errorWriter);
        Parser parser = new Parser(reader, null, errorWriter);
        parser.parse();
        SymbolControl.addGetInt();
        Visitor visitor = new Visitor(parser.getRootUnit());
        visitor.analyze();
        SymbolControl.print();
        reader.close();
        writer.close();
        errorWriter.close();
    }
}
