package midend.visit;

import frontend.AllErrors;
import frontend.unit.Node;
import frontend.unit.block.Block;
import frontend.unit.decl.Decl;
import frontend.unit.stmt.Stmt;

public class VisitorBlock {

    public static void visit(Block block, boolean needReturn){
        for (Node content : block.getContents()) {
            if (content instanceof Decl) {
                VisitorDecl.visitDecl((Decl) content);
            } else if (content instanceof Stmt) {
                if ((((Stmt) content).getType() == Stmt.Type.BREAK) || (((Stmt) content).getType() == Stmt.Type.CONTINUE)) {
                    AllErrors.addError("m", ((Stmt) content).getBcLine());
                }
                VisitorStmt.visit((Stmt) content, needReturn);
            }
        }
        if (needReturn) {
            if (block.getContents().isEmpty()) {
                AllErrors.addError("g", block.getEndLine());
            } else {
                Stmt stmt = (Stmt) block.getContents().get(block.getContents().size() - 1);
                if (!(stmt.getType() == Stmt.Type.RETURN)) {
                    AllErrors.addError("g", block.getEndLine());
                }
            }
        }
    }
}
