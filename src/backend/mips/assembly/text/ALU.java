package backend.mips.assembly.text;

import backend.mips.Register;

public class ALU extends MipsText{
    private Register oprand1;
    private Register oprand2;
    private Register storeRegister;

    public enum Op{
        ADD,
        SUB,
        AND,
        OR,
        MULT,
        DIV,
        SREM;
        public String toString() {
            return this.name().toLowerCase();
        }
    }
    private Op op;
    private Integer immediate;

    public ALU(Op op, Register storeRegister, Register oprand1, Register oprand2){
        this.op = op;
        this.oprand1 = oprand1;
        this.oprand2 = oprand2;
        this.storeRegister = storeRegister;
        immediate = null;
    }

    public ALU(Op op, Register storeRegister, Register oprand1, int immediate){
        this.op = op;
        this.oprand1 = oprand1;
        this.oprand2 = null;
        this.immediate = immediate;
        this.storeRegister = storeRegister;
    }

    @Override
    public String toString() {
        if (immediate == null) {
            if (op == Op.MULT || op == Op.DIV){
                StringBuilder sb = new StringBuilder();
                sb.append(op + " " + oprand1.toString() + ", " + oprand2.toString());
                sb.append("\n");
                sb.append("\tmflo " + storeRegister.toString());
                return sb.toString();
            } else if (op == Op.SREM){
                StringBuilder sb = new StringBuilder();
                sb.append("div " + oprand1.toString() + ", " + oprand2.toString());
                sb.append("\n");
                sb.append("\tmfhi " + storeRegister.toString());
                return sb.toString();
            }
            if (op == Op.ADD){
                return "addu" + " " + storeRegister.toString() + ", " + oprand1.toString() + ", " + oprand2.toString();
            } else if (op == Op.SUB){
                return "subu" + " " + storeRegister.toString() + ", " + oprand1.toString() + ", " + oprand2.toString();
            }
            return op.toString() + " " + storeRegister.toString() + ", " + oprand1.toString() + ", " + oprand2.toString();
        } else {
            if (op == Op.MULT || op == Op.DIV){
                StringBuilder sb = new StringBuilder();
                sb.append(op + " " + oprand1.toString() + ", " + immediate);
                sb.append("\n");
                sb.append("\tmflo " + storeRegister.toString());
                return sb.toString();
            } else if (op == Op.SREM){
                StringBuilder sb = new StringBuilder();
                sb.append("div " + oprand1.toString() + ", " + immediate);
                sb.append("\n");
                sb.append("\tmfhi " + storeRegister.toString());
                return sb.toString();
            }
            if (op == Op.ADD){
                return "addi" + " " + storeRegister.toString() + ", " + oprand1.toString() + ", " + immediate;
            } else if (op == Op.SUB){
                return "subi" + " " + storeRegister.toString() + ", " + oprand1.toString() + ", " + immediate;
            }
            return op.toString() + " " + storeRegister.toString() + ", " + oprand1.toString() + ", " + immediate;
        }
    }
}
