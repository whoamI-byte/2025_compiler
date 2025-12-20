package backend.mips.assembly.text;

import backend.mips.Register;

public class LDST extends MipsText{
    private Register register;
    private Register base;
    private int offset;
    private boolean isLoad;
    private String label;

    public LDST(Register register, Register base, int offset, boolean load) {
        this.register = register;
        this.base = base;
        this.offset = offset;
        this.isLoad = load;
        this.label = null;
    }

    public LDST(Register register, String label, int offset, boolean load) {
        this.register = register;
        this.base = null;
        this.offset = offset;
        this.isLoad = load;
        this.label = label;
    }

    @Override
    public String toString(){
        if (isLoad) {
            if (label != null) {
                return "lw " + register.toString() + ", " + offset + "(" + label + ")";
            }
            return "lw " + register.toString() + ", " + offset + "(" + base.toString() + ")";
        } else {
            if (label != null) {
                return "sw " + register.toString() + ", " + offset + "(" + label + ")";
            }
            return "sw " + register.toString() + ", " + offset + "(" + base.toString() + ")";
        }
    }
}
