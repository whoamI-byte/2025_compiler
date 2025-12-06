package frontend.unit.decl;

import frontend.unit.exp.ConstExp;
import frontend.unit.exp.Exp;

import java.util.ArrayList;

public class Def {
    private int line;
    private String name;
    private ConstExp size;
    private ArrayList<ConstExp> values = new ArrayList<>();
    private ArrayList<Exp> initVals = new ArrayList<>();

    private boolean haveValue = false;
    public Def(String name, ConstExp size) {
        this.name = name;
        this.size = size;
    }

    public void setLine(int line) {
        this.line = line;
    }

    public String getName() {
        return name;
    }

    public ConstExp getSize() {
        return size;
    }

    public void addValue(ConstExp constExp) {
        values.add(constExp);
    }

    public ArrayList<ConstExp>  getValues() {
        return values;
    }

    public void addVarVal(Exp exp) {
        initVals.add(exp);
    }

    public ArrayList<Exp> getVarVals() {
        return initVals;
    }

    public int getLine() {
        return line;
    }

    public void setHaveValue() {
        haveValue = true;
    }

    public boolean haveValue() {
        return haveValue;
    }
}
