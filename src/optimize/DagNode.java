package optimize;

import midend.llvm.instr.AluInstr;
import midend.llvm.value.IrValue;

public class DagNode {
    private final AluInstr.Op op;
    private final DagNode left;
    private final DagNode right;
    private final IrValue value;  // 原始值
    private final int id;
    private static int nextId = 0;

    public DagNode(AluInstr.Op op, DagNode left, DagNode right, IrValue value) {
        this.op = op;
        this.left = left;
        this.right = right;
        this.value = value;
        this.id = nextId++;
    }

    public IrValue getValue() {
        return value;
    }

    // 用于比较的哈希码和equals方法
    @Override
    public int hashCode() {
        if (op == null) {
            return value.getName().hashCode();
        }
        int result = op.hashCode();
        result = 31 * result + (left != null ? left.id : 0);
        result = 31 * result + (right != null ? right.id : 0);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof DagNode)) return false;
        DagNode other = (DagNode) obj;
        return this.op == other.op &&
                this.left == other.left &&  // 引用相等，因为节点是唯一的
                this.right == other.right;
    }
}
