package backend.mips.assembly.data;

import java.util.ArrayList;

public class Word extends MipsData{
    private ArrayList<Integer> initValues = new ArrayList<>();
    private String name;

    public Word(String name, ArrayList<Integer> initValues) {
        this.name = name;
        this.initValues = initValues;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(this.name + ": .word ");
        for (int i = 0; i < this.initValues.size(); i++) {
            sb.append(this.initValues.get(i));
            if (i < this.initValues.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}
