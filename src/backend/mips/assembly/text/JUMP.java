package backend.mips.assembly.text;

public class JUMP extends MipsText{
    private String label;
    private boolean callFunction;

    public JUMP(String label, boolean callFunction){
        this.label = label;
        this.callFunction = callFunction;
    }

    @Override
    public String toString(){
        if (label == null){
            return "jr $ra";
        } else {
            if (callFunction){
                return "jal " + label;
            } else {
                return "j " + label;
            }
        }
    }
}
