package backend.mips.assembly.data;

import backend.mips.MipsBuilder;
import backend.mips.assembly.Assembly;

public abstract class MipsData extends Assembly {
    public MipsData() {
        MipsBuilder.addData(this);
    }
}
