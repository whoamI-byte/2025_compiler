package midend.visit;

import frontend.AllErrors;
import frontend.unit.Node;
import frontend.unit.block.Block;
import frontend.unit.decl.Decl;
import frontend.unit.stmt.Stmt;

public class VisitorBlock {

    public static void visit(Block block, boolean needReturn){
        int line;
        int forCount = 0;
        for (Node content : block.getContents()) {
            if (content instanceof Decl) {
                VisitorDecl.visitDecl((Decl) content);
            } else if (content instanceof Stmt) {
                if (((Stmt) content).getType() == Stmt.Type.RETURN) {
                    if (!needReturn) {
                        line = ((Stmt) content).getReturnLine();
                        AllErrors.addError("f", line);
                    }
                }
                if (((Stmt) content).getType() == Stmt.Type.FOR) {
                    forCount++;
                }
                if ((((Stmt) content).getType() == Stmt.Type.BREAK) || (((Stmt) content).getType() == Stmt.Type.CONTINUE)) {
                    if (forCount == 0) {
                        AllErrors.addError("m", ((Stmt) content).getBcLine());
                    } else {
                        forCount--;
                    }
                }
                VisitorStmt.visit((Stmt) content);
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
