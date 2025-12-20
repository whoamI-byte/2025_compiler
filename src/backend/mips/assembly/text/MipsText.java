package backend.mips.assembly.text;

import backend.mips.MipsBuilder;
import backend.mips.assembly.Assembly;

public abstract class MipsText extends Assembly {
    public MipsText() {
        MipsBuilder.addText(this);
    }
}
