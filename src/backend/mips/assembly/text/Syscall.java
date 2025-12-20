package backend.mips.assembly.text;

import backend.mips.assembly.Assembly;

public class Syscall extends MipsText {
    public Syscall() {};

    @Override
    public String toString() {
        return "syscall";
    }
}
