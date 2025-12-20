package backend.mips;

import backend.mips.assembly.Assembly;
import backend.mips.assembly.text.LABEL;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.ArrayList;

public class MipsModule {
    private ArrayList<Assembly> dataArrayList = new ArrayList<>();
    private ArrayList<Assembly> textArrayList = new ArrayList<>();

    public MipsModule(){};

    public void addData(Assembly assembly){
        dataArrayList.add(assembly);
    }

    public void addText(Assembly assembly){
        textArrayList.add(assembly);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(".data:\n");
        for (Assembly assembly : dataArrayList) {
            sb.append("\t" + assembly.toString() + "\n");
        }
        sb.append(".text:\n");
        for (Assembly assembly : textArrayList) {
            if (!(assembly instanceof LABEL)) {
                sb.append("\t" + assembly.toString() + "\n");
            } else {
                sb.append(assembly.toString() + "\n");
            }
        }
        return sb.toString();
    }

    public void print(BufferedWriter writer) throws IOException {
        writer.write(this.toString());
    }
}
