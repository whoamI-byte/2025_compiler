package midend.visit;

import frontend.AllErrors;
import frontend.unit.decl.*;
import frontend.unit.exp.ConstExp;
import frontend.unit.exp.Exp;
import midend.Calculate;
import midend.llvm.IrBuilder;
import midend.llvm.constant.IrConst;
import midend.llvm.constant.IrConstArray;
import midend.llvm.constant.IrConstInt;
import midend.llvm.instr.AllocInstr;
import midend.llvm.instr.GetPtrInstr;
import midend.llvm.instr.StoreInstr;
import midend.llvm.type.IrArrayType;
import midend.llvm.type.IrBaseType;
import midend.llvm.type.IrPointerType;
import midend.llvm.value.IrGlobalValue;
import midend.llvm.value.IrValue;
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
            visitConstDef(def);
        }
    }

    private static void visitConstDef(Def def) {
        //对于常量不只存储地址，还要直接存值。
        Symbol symbol;
        SymbolTable curTable = SymbolControl.getCurTable();
        if (SymbolControl.isRoot()) {
            //需要添加为全局变量
            if (def.getSize() == null) {
                //非数组类型
                symbol = new Symbol(def.getName(), SymbolType.ConstInt);
                IrValue initialValue = Calculate.calculateAdd(def.getValues().get(0).getAddExp());
                IrGlobalValue valueAdress = new IrGlobalValue((IrConstInt) initialValue,
                        new IrPointerType(initialValue.getType()), IrBuilder.getGlobalValueName(def.getName()));
                IrBuilder.addGlobalValue(valueAdress);
                symbol.setIrConst((IrConstInt) initialValue);
                symbol.setIrValueAdress(valueAdress);
            } else {
                int size = ((IrConstInt)Calculate.calculateAdd(def.getSize().getAddExp())).getValue();
                symbol = new Symbol(def.getName(), SymbolType.ConstIntArray);
                ArrayList<IrConst> values = new ArrayList<>();

                for (ConstExp constExp : def.getValues()) {
                    values.add((IrConstInt) Calculate.calculateAdd(constExp.getAddExp()));
                }

                IrConstArray irConstArray = new IrConstArray(symbol.getName(), size, values);
                IrGlobalValue valueAdress = new IrGlobalValue(irConstArray, new IrPointerType(irConstArray.getType()),
                       IrBuilder.getGlobalValueName(def.getName()));

                IrBuilder.addGlobalValue(valueAdress);
                symbol.setIrConst(irConstArray);
                symbol.setIrValueAdress(valueAdress);
            }
            symbol.setGlobal(true);
        } else {
            //局部变量
            if (def.getSize() == null) {
                //非数组类型
                IrValue initialValue = Calculate.calculateAdd(def.getValues().get(0).getAddExp());
                symbol = new Symbol(def.getName(), SymbolType.ConstInt);

                symbol.setIrConst((IrConstInt) initialValue);
            } else {
                //数组类型直接将值设为该数组。
                int size = ((IrConstInt)Calculate.calculateAdd(def.getSize().getAddExp())).getValue();
                symbol = new Symbol(def.getName(), SymbolType.ConstIntArray);
                ArrayList<IrConst> values = new ArrayList<>();

                for (ConstExp constExp : def.getValues()) {
                    values.add((IrConstInt) Calculate.calculateAdd(constExp.getAddExp()));
                }

                IrConstArray irConstArray = new IrConstArray(symbol.getName(), size, values);
                symbol.setIrConst(irConstArray);
                //还要分配地址将值存进去，存常量值只是为了简化计算而已。
                IrValue address = new AllocInstr(irConstArray.getType());
                symbol.setIrValueAdress(address);
                for (int i = 0; i < size; i++) {
                    if (i >= values.size()) {
                        //剩下的全部初始化为0
                        if (i == 0) {
                            IrValue pointer = new GetPtrInstr(address, new IrConstInt(0));
                            new StoreInstr(new IrConstInt(0), pointer);
                            address = pointer;
                        } else {
                            IrValue pointer = new GetPtrInstr(address, new IrConstInt(1));
                            new StoreInstr(new IrConstInt(0), pointer);
                            address = pointer;
                        }
                    } else {
                        if (i == 0) {
                            IrValue pointer = new GetPtrInstr(address, new IrConstInt(0));
                            new StoreInstr(values.get(i), pointer);
                            address = pointer;
                        } else {
                            IrValue pointer = new GetPtrInstr(address, new IrConstInt(1));
                            new StoreInstr(values.get(i), pointer);
                            address = pointer;
                        }
                    }
                }
            }
        }
        if (!curTable.addSymbol(symbol)) {
            AllErrors.addError("b", def.getLine());
        }
    }

    private static void visitVarDecl(VarDecl varDecl) {
        SymbolTable curTable = SymbolControl.getCurTable();
        if (varDecl.isStatic()) {
            for (Def def : varDecl.getDefs()) {
                visitStaticVarDef(def);
            }
        } else {
            for (Def def : varDecl.getDefs()) {
                visitVarDef(def);
            }
        }
    }

    private static void visitStaticVarDef(Def def) {
        SymbolTable curTable = SymbolControl.getCurTable();
        Symbol symbol;
            //需要添加为全局变量
        if (def.getSize() == null) {
            //非数组类型
            symbol = new Symbol(def.getName(), SymbolType.StaticInt);
            if (def.getVarVals().isEmpty()) {
                IrGlobalValue valueAdress = new IrGlobalValue(new IrConstInt(0),
                        new IrPointerType(new IrBaseType(32)),
                        IrBuilder.getGlobalValueName(def.getName()) + "." + IrBuilder.globalCounter++);
                IrBuilder.addGlobalValue(valueAdress);
                symbol.setIrValueAdress(valueAdress);
            } else {
                IrValue initialValue = Calculate.calculateAdd(def.getVarVals().get(0).getAddExp());
                IrGlobalValue valueAdress = new IrGlobalValue((IrConstInt) initialValue,
                        new IrPointerType(initialValue.getType()),
                        IrBuilder.getGlobalValueName(def.getName()) + "." + IrBuilder.globalCounter++);

                IrBuilder.addGlobalValue(valueAdress);
                symbol.setIrValueAdress(valueAdress);
            }
        } else {
            int size = ((IrConstInt)Calculate.calculateAdd(def.getSize().getAddExp())).getValue();
            symbol = new Symbol(def.getName(), SymbolType.StaticIntArray);
            ArrayList<IrConst> values = new ArrayList<>();

            for (Exp exp : def.getVarVals()) {
                values.add((IrConstInt) Calculate.calculateAdd(exp.getAddExp()));
            }

            IrConstArray irConstArray = new IrConstArray(symbol.getName(), size, values);
            IrGlobalValue valueAdress = new IrGlobalValue(irConstArray, new IrPointerType(irConstArray.getType()),
                    IrBuilder.getGlobalValueName(def.getName()) + "." + IrBuilder.globalCounter++);

            IrBuilder.addGlobalValue(valueAdress);
            symbol.setIrValueAdress(valueAdress);
        }
        symbol.setGlobal(true);
        if (!curTable.addSymbol(symbol)) {
            AllErrors.addError("b", def.getLine());
        }
    }

    private static void visitVarDef(Def def) {
        SymbolTable curTable = SymbolControl.getCurTable();
        Symbol symbol;
        if (SymbolControl.isRoot()) {
            //需要添加为全局变量
            if (def.getSize() == null) {
                //非数组类型
                symbol = new Symbol(def.getName(), SymbolType.Int);
                if (!def.haveValue()) {
                    //默认赋0
                    IrGlobalValue valueAdress = new IrGlobalValue(new IrConstInt(0),
                            new IrPointerType(new IrBaseType(32)), IrBuilder.getGlobalValueName(def.getName()));
                    IrBuilder.addGlobalValue(valueAdress);
                    symbol.setIrValueAdress(valueAdress);
                } else {
                    IrValue initialValue = Calculate.calculateAdd(def.getVarVals().get(0).getAddExp());
                    IrGlobalValue valueAdress = new IrGlobalValue((IrConstInt) initialValue,
                            new IrPointerType(initialValue.getType()), IrBuilder.getGlobalValueName(def.getName()));
                    IrBuilder.addGlobalValue(valueAdress);
                    symbol.setIrValueAdress(valueAdress);
                }
            } else {
                int size = ((IrConstInt)Calculate.calculateAdd(def.getSize().getAddExp())).getValue();
                symbol = new Symbol(def.getName(), SymbolType.IntArray);
                ArrayList<IrConst> values = new ArrayList<>();

                for (Exp exp : def.getVarVals()) {
                    values.add((IrConstInt) Calculate.calculateAdd(exp.getAddExp()));
                }

                IrConstArray irConstArray = new IrConstArray(symbol.getName(), size, values);
                IrGlobalValue valueAdress = new IrGlobalValue(irConstArray, new IrPointerType(irConstArray.getType()),
                        IrBuilder.getGlobalValueName(def.getName()));

                IrBuilder.addGlobalValue(valueAdress);
                symbol.setIrValueAdress(valueAdress);
            }
            symbol.setGlobal(true);
        } else {
            //局部变量
            if (def.getSize() == null) {
                //非数组类型
                if (!def.haveValue()) {
                    symbol = new Symbol(def.getName(), SymbolType.Int);
                    IrValue valueAdress = new AllocInstr(new IrBaseType(32));
                    symbol.setIrValueAdress(valueAdress);
                } else {
                    IrValue initialValue = Calculate.calculateAdd(def.getVarVals().get(0).getAddExp());
                    symbol = new Symbol(def.getName(), SymbolType.Int);

                    IrValue valueAdress = new AllocInstr(new IrBaseType(32));
                    symbol.setIrValueAdress(valueAdress);
                    new StoreInstr(initialValue, valueAdress);
                }
            } else {
                //数组类型需要给每一个地址赋值。
                int size = ((IrConstInt)Calculate.calculateAdd(def.getSize().getAddExp())).getValue();
                symbol = new Symbol(def.getName(), SymbolType.IntArray);
                if (!def.haveValue()) {
                    IrArrayType irArrayType =  new IrArrayType(new IrBaseType(32), size);
                    IrValue valueAdress = new AllocInstr(irArrayType);
                    symbol.setIrValueAdress(valueAdress);
                }
                else {
                    //有初值的情况
                    ArrayList<IrValue> values = new ArrayList<>();

                    for (Exp exp : def.getVarVals()) {
                        values.add(Calculate.calculateAdd(exp.getAddExp()));
                    }

                    IrArrayType irArrayType =  new IrArrayType(new IrBaseType(32), size);
                    IrValue valueAdress = new AllocInstr(irArrayType);
                    symbol.setIrValueAdress(valueAdress);

                    IrValue address = valueAdress;

                    for (int i = 0; i < size; i++) {
                        if (i >= values.size()) {
                            //剩下的全部初始化为0
                            if (i == 0) {
                                IrValue pointer = new GetPtrInstr(address, new IrConstInt(0));
                                new StoreInstr(new IrConstInt(0), pointer);
                                address = pointer;
                            } else {
                                IrValue pointer = new GetPtrInstr(address, new IrConstInt(1));
                                new StoreInstr(new IrConstInt(0), pointer);
                                address = pointer;
                            }
                        } else {
                            if (i == 0) {
                                IrValue pointer = new GetPtrInstr(address, new IrConstInt(0));
                                new StoreInstr(values.get(i), pointer);
                                address = pointer;
                            } else {
                                IrValue pointer = new GetPtrInstr(address, new IrConstInt(1));
                                new StoreInstr(values.get(i), pointer);
                                address = pointer;
                            }
                        }
                }

                }
            }
        }
        if (!curTable.addSymbol(symbol)) {
            AllErrors.addError("b", def.getLine());
        }
    }
}
