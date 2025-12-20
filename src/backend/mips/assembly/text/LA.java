package backend.mips.assembly.text;

import backend.mips.Register;

public class LA extends MipsText{
    private String label;
    private Register register;
    public LA(String label, Register register){
        this.label = label;
        this.register = register;
    }

    @Override
    public String toString(){
        return "la " + register.toString() + ", " + label;
    }
}
