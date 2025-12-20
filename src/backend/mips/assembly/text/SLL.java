package backend.mips.assembly.text;

import backend.mips.Register;

public class SLL extends MipsText{
    private int step;
    private Register oprand;
    private Register store;

    public SLL(int step, Register oprand, Register store){
        this.step = step;
        this.oprand = oprand;
        this.store = store;
    }

    @Override
    public String toString(){
        return "sll " + store.toString() + ", " + oprand.toString() + ", " + step;
    }
}
