package optimize;

import midend.llvm.instr.AluInstr;

public class ExprKey {
    private final AluInstr.Op op;
    private final DagNode left;
    private final DagNode right;

    public ExprKey(AluInstr.Op op, DagNode left, DagNode right) {
        this.op = op;
        this.left = left;
        this.right = right;
    }

    @Override
    public int hashCode() {
        int result = op.hashCode();
        result = 31 * result + (left != null ? left.hashCode() : 0);
        result = 31 * result + (right != null ? right.hashCode() : 0);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ExprKey)) return false;
        ExprKey other = (ExprKey) obj;

        // 对于可交换操作，考虑交换律
        if (isCommutative(op)) {
            return (op == other.op) &&
                    ((left.equals(other.left) && right.equals(other.right)) ||
                            (left.equals(other.right) && right.equals(other.left)));
        } else {
            return op == other.op &&
                    left.equals(other.left) &&
                    right.equals(other.right);
        }
    }

    private boolean isCommutative(AluInstr.Op op) {
        return op == AluInstr.Op.add ||
                op == AluInstr.Op.mul ||
                op == AluInstr.Op.and ||
                op == AluInstr.Op.or;
    }
}
