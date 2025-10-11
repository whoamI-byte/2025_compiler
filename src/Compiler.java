import java.io.*;
import frontend.*;

public class Compiler {
    public static void main(String[] args) throws IOException{

        PushbackReader reader = new PushbackReader(new FileReader("testfile.txt"));
        BufferedWriter writer = new BufferedWriter(new FileWriter("parser.txt", true));
        BufferedWriter errorWriter = new BufferedWriter(new FileWriter("error.txt", true));
        Parser parser = new Parser(reader, writer, errorWriter);
        parser.parse();
        reader.close();
        writer.close();
        errorWriter.close();
    }
}
