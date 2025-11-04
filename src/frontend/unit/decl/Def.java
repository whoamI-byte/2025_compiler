package frontend.unit.decl;

import frontend.unit.exp.ConstExp;

import java.util.ArrayList;

public class Def {
    private int line;
    private String name;
    private int nums;
    private ArrayList<ConstExp> values = new ArrayList<>();
    public Def(String name, int nums) {
        this.name = name;
        this.nums = nums;
    }

    public void setLine(int line) {
        this.line = line;
    }

    public String getName() {
        return name;
    }

    public int getNums() {
        return nums;
    }

    public void addValue(ConstExp constExp) {
        values.add(constExp);
    }

    public int getLine() {
        return line;
    }
}
