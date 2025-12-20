package backend.mips.assembly.text;

import backend.mips.Register;

public class BRANCH extends MipsText{
    private String label;
    private Register register;
    public BRANCH(String label, Register register){
        this.label = label;
        this.register = register;
    }

    @Override
    public String toString(){
        return "bne $zero, " +  register.toString() + ", " + label;
    }
}
