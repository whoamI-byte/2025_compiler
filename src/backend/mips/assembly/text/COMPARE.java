package backend.mips.assembly.text;

import backend.mips.Register;

public class COMPARE extends MipsText{
    //这里利用MIPS伪指令简化比较指令。
    private Register storeRegister;
    private Register oprand1;
    private Register oprand2;
    private int integer;
    public enum Op {
        SEQ("eq"),
        SNE("ne"),
        SGE("sge"),
        SGT("sgt"),
        SLE("sle"),
        SLT("slt");

        Op(String str) {}

        public static Op getOp(String op) {
            switch (op) {
                case "eq":
                    return SEQ;
                    case "ne":
                        return SNE;
                        case "sge":
                            return SGE;
                            case "sgt":
                                return SGT;
                                case "sle":
                                    return SLE;
                                    case "slt":
                                        return SLT;
                default:
                        return null;
            }
        }
    }
    private Op op;

    public COMPARE(Op op, Register storeRegister, Register oprand1, Register oprand2) {
        this.op = op;
        this.storeRegister = storeRegister;
        this.oprand1 = oprand1;
        this.oprand2 = oprand2;
    }

    @Override
    public String toString() {
        return op.toString().toLowerCase() + " " + storeRegister.toString() +
                ", " + oprand1.toString() + ", " + oprand2.toString();
    }
}
