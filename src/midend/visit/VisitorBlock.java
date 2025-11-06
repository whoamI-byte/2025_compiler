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
                VisitorStmt.visit((Stmt) content, needReturn);
            }
        }
    }
}
