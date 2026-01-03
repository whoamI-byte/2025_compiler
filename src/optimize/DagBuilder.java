package optimize;

import midend.llvm.instr.AluInstr;
import midend.llvm.value.IrValue;

import java.util.HashMap;
import java.util.Map;

public class DagBuilder {
    private final Map<IrValue, DagNode> valueToNode = new HashMap<>();
    private final Map<ExprKey, DagNode> exprToNode = new HashMap<>();

    public DagNode build(AluInstr aluInstr) {
        return processAluInstruction(aluInstr);
    }

    private DagNode processValue(IrValue value) {
        if (valueToNode.containsKey(value)) {
            return valueToNode.get(value);
        }

        // 创建叶节点
        DagNode node = new DagNode(null, null, null, value);
        valueToNode.put(value, node);
        return node;
    }

    private DagNode processAluInstruction(AluInstr instr) {
        DagNode left = processValue(instr.getOprand1());
        DagNode right = processValue(instr.getOprand2());

        ExprKey key = new ExprKey(instr.getOp(), left, right);

        if (exprToNode.containsKey(key)) {
            // 公共子表达式已存在
            DagNode existingNode = exprToNode.get(key);
            // 记录替换关系
            valueToNode.put(instr, existingNode);
            return existingNode;
        } else {
            // 创建新节点
            DagNode newNode = new DagNode(instr.getOp(), left, right, instr);
            exprToNode.put(key, newNode);
            valueToNode.put(instr, newNode);
            return newNode;
        }
    }
}
