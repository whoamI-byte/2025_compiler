package midend.visit;

import frontend.AllErrors;
import frontend.unit.decl.ConstDecl;
import frontend.unit.decl.Decl;
import frontend.unit.decl.Def;
import frontend.unit.decl.VarDecl;
import midend.symbol.Symbol;
import midend.symbol.SymbolControl;
import midend.symbol.SymbolTable;
import midend.symbol.SymbolType;

import java.util.ArrayList;

public class VisitorDecl {
    public static void visitDecl(Decl decl) {
        if (decl.isConstDecl()) {
            visitConstDecl((ConstDecl) decl.getChild());
        } else {
            visitVarDecl((VarDecl) decl.getChild());
        }
    }

    private static void visitConstDecl(ConstDecl constDecl) {
        SymbolTable curTable = SymbolControl.getCurTable();
        ArrayList<Def> defs = constDecl.getDefs();
        for (Def def : defs) {
            Symbol symbol;
            if (def.getNums() > 1) {
                symbol = new Symbol(def.getName(), SymbolType.ConstIntArray);
            } else{
                symbol = new Symbol(def.getName(), SymbolType.ConstInt);
            }
            if (!curTable.addSymbol(symbol)) {
                AllErrors.addError("b", def.getLine());
            }
        }
    }

    private static void visitVarDecl(VarDecl varDecl) {
        SymbolTable curTable = SymbolControl.getCurTable();
        if (varDecl.isStatic()) {
            for (Def def : varDecl.getDefs()) {
                Symbol symbol;
                if (def.getNums() > 1) {
                    symbol = new Symbol(def.getName(), SymbolType.StaticIntArray);
                } else {
                    symbol = new Symbol(def.getName(), SymbolType.StaticInt);
                }
                if (!curTable.addSymbol(symbol)) {
                    AllErrors.addError("b", def.getLine());
                }
            }
        } else {
            for (Def def : varDecl.getDefs()) {
                Symbol symbol;
                if (def.getNums() > 1) {
                    symbol = new Symbol(def.getName(), SymbolType.IntArray);
                } else {
                    symbol = new Symbol(def.getName(), SymbolType.Int);
                }
                if (!curTable.addSymbol(symbol)) {
                    AllErrors.addError("b", def.getLine());
                }
            }
        }
    }
}
