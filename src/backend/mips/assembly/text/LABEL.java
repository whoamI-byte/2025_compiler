package backend.mips.assembly.text;

public class LABEL extends MipsText{
    private String label;
    public LABEL(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label + ":";
    }
}
