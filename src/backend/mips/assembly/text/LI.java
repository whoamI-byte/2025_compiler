package backend.mips.assembly.text;

import backend.mips.Register;

public class LI extends MipsText{
    private Register register;
    private int value;
    public LI(Register register, int value) {
        this.register = register;
        this.value = value;
    }

    @Override
    public String toString(){
        return "li " + register.toString() + ", " + value;
    }
}
