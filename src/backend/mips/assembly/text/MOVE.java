package backend.mips.assembly.text;

import backend.mips.Register;

public class MOVE extends MipsText{
    private Register from;
    private Register to;
    public MOVE(Register to, Register from) {
        this.from = from;
        this.to = to;
    }

    @Override
    public String toString() {
        return "move " + to.toString() + ", " + from.toString();
    }
}
