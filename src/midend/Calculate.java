package midend;

import frontend.lexer.Token;
import frontend.unit.exp.*;
import frontend.unit.token.BasicToken;
import midend.llvm.IrBuilder;
import midend.llvm.constant.IrConst;
import midend.llvm.constant.IrConstArray;
import midend.llvm.constant.IrConstInt;
import midend.llvm.instr.*;
import midend.llvm.type.IrBaseType;
import midend.llvm.type.IrPointerType;
import midend.llvm.value.IrBasicBlock;
import midend.llvm.value.IrFunction;
import midend.llvm.value.IrValue;
import midend.symbol.FuncSymbol;
import midend.symbol.Symbol;
import midend.symbol.SymbolControl;

import java.util.ArrayList;

public class Calculate {

    public static IrValue calculateAdd(AddExp addExp) {
        ArrayList<MulExp> mulExps = addExp.getMulExps();
        ArrayList<BasicToken> ops = addExp.getOps();
        if (ops.isEmpty()) {
            return calculateMulExp(mulExps.get(0));
        } else {
            IrValue result = calculateMulExp(mulExps.get(0));
            for (int i = 0; i < ops.size(); i++) {
                IrValue another = calculateMulExp(mulExps.get(i + 1));
                if (ops.get(i).getType() == Token.Type.PLUS) {
                    if (result instanceof IrConstInt && another instanceof IrConstInt) {
                        IrConstInt value = new IrConstInt(((IrConstInt) result).getValue()
                                + ((IrConstInt) another).getValue());
                        result = value;
                        continue;
                    }
                    result = new AluInstr(AluInstr.Op.add, result, another);
                } else {
                    if (result instanceof IrConstInt && another instanceof IrConstInt) {
                        IrConstInt value = new IrConstInt(((IrConstInt) result).getValue()
                                - ((IrConstInt) another).getValue());
                        result = value;
                        continue;
                    }
                    result = new AluInstr(AluInstr.Op.sub, result, another);
                }
            }
            return result;
        }
    }

    private static IrValue calculateMulExp(MulExp mulExp) {
        ArrayList<UnaryExp>  unaryExps = mulExp.getUnaryExps();
        ArrayList<BasicToken> ops = mulExp.getOps();
        if (ops.isEmpty()) {
            return calculateUnaryExp(unaryExps.get(0));
        } else {
            IrValue result = calculateUnaryExp(unaryExps.get(0));
            for (int i = 0; i < ops.size(); i++) {
                IrValue another = calculateUnaryExp(unaryExps.get(i + 1));
                if (ops.get(i).getType() == Token.Type.MULT) {
                    if (result instanceof IrConstInt && another instanceof IrConstInt) {
                        IrConstInt value = new IrConstInt(((IrConstInt) result).getValue()
                                * ((IrConstInt) another).getValue());
                        result = value;
                        continue;
                    }
                    result = new AluInstr(AluInstr.Op.mul, result, another);
                } else if (ops.get(i).getType() == Token.Type.DIV) {
                    if (result instanceof IrConstInt && another instanceof IrConstInt) {
                        IrConstInt value = new IrConstInt(((IrConstInt) result).getValue()
                                / ((IrConstInt) another).getValue());
                        result = value;
                        continue;
                    }
                    result = new AluInstr(AluInstr.Op.sdiv, result, another);
                } else {
                    if (result instanceof IrConstInt && another instanceof IrConstInt) {
                        IrConstInt value = new IrConstInt(((IrConstInt) result).getValue()
                                % ((IrConstInt) another).getValue());
                        result = value;
                        continue;
                    }
                    result = new AluInstr(AluInstr.Op.srem, result, another);
                }
            }
            return result;
        }
    }

    private static IrValue calculateUnaryExp(UnaryExp unaryExp) {
        if (unaryExp.getTypeNum() == 3) {
            IrConstInt zero = new IrConstInt(0);
            IrValue value = calculateUnaryExp(unaryExp.getUnaryExp());

            switch (unaryExp.getUnaryOp().getBasicToken().getType()) {
                case PLUS: {
                    return value;
                }
                case MINU: {
                    if (value instanceof IrConstInt) {
                        int result = -((IrConstInt) value).getValue();
                        return new IrConstInt(result);
                    }
                    return new AluInstr(AluInstr.Op.sub, zero, value);
                }
                case NOT: {
                    if (value instanceof IrConstInt) {
                        if (((IrConstInt) value).getValue() == 0) {
                            return new IrConstInt(1);
                        }
                        return zero;
                    }
                    CmpInstr cmpInstr = new CmpInstr(CmpInstr.Op.eq, zero, value);
                    ZExtendInstr extendInstr = new ZExtendInstr(cmpInstr, new IrBaseType(32));
                    return extendInstr;
                }
                default: return null;
            }

        } else if (unaryExp.getTypeNum() == 2) {
            //函数调用
            FuncSymbol funcSymbol = SymbolControl.getCurTable().getFuncSymbol(unaryExp.getFuncName());
            ArrayList<IrValue> args = new ArrayList<>();
            if (unaryExp.getFuncRParams() != null) {
                for (Exp exp : unaryExp.getFuncRParams().getRParams()) {
                    args.add(calculateAdd(exp.getAddExp()));
                }
            }
            IrFunction irFunction = (IrFunction) funcSymbol.getIrValueAdress();
            return new CallInstr(irFunction, args);
        } else {
            return calculatePriExp(unaryExp.getPrimaryExp());
        }
    }

    private static IrValue calculatePriExp(PrimaryExp primaryExp) {
        switch (primaryExp.getTypeNum()) {
            case 1: //(Exp)
                return calculateAdd(primaryExp.getExp().getAddExp());
            case 3: //Number
            {
                int value = Integer.parseInt(primaryExp.getNumber().getIntConst().getName());
                return new IrConstInt(value);
            }
            case 2: //LVal
            {
                LVal lVal = primaryExp.getLVal();
                Symbol symbol = SymbolControl.getCurTable().getSymbol(lVal.getName());
                //TODO处理全局变量初值中有变量的情况。
                if (symbol.isConst()) {
                    if (symbol.isArray()) {
                        if (lVal.isWithIndex()) {
                            IrValue offset = calculateAdd(lVal.getExp().getAddExp());
                            if (offset instanceof IrConstInt) {
                                int position =  ((IrConstInt) offset).getValue();
                                IrConstArray irConstArray = (IrConstArray) symbol.getIrConst();
                                IrConstInt irConstInt = irConstArray.getArrayInt(position);

                                return irConstInt;
                            }
                            else {
                                //下标不是常量时，我们需要生成指令取值
                                IrValue pointer = symbol.getIrValueAdress();
                                IrValue valueAddress;
                                if (((IrPointerType)pointer.getType()).getTarget().isArray()) {
                                    valueAddress = new GetPtrInstr(pointer, offset);
                                } else {
                                    valueAddress = new LoadInstr(pointer);
                                    valueAddress = new GetPtrInstr(valueAddress, offset);
                                }
                                return new LoadInstr(valueAddress);
                            }
                        } else {
                            return new GetPtrInstr(symbol.getIrValueAdress(), new IrConstInt(0));
                        }

                    } else {
                        IrConstInt irConstInt = (IrConstInt) symbol.getIrConst();
                        return irConstInt;
                    }
                } else {
                    if (lVal.isWithIndex()) {
                        //数组中的值，需要生成指令取值
                        IrValue pointer = symbol.getIrValueAdress();
                        IrValue offset = calculateAdd(lVal.getExp().getAddExp());
                        IrValue valueAddress;
                        if (((IrPointerType)pointer.getType()).getTarget().isArray()) {
                            valueAddress = new GetPtrInstr(pointer, offset);
                        } else {
                            valueAddress = new LoadInstr(pointer);
                            valueAddress = new GetPtrInstr(valueAddress, offset);
                        }
                        return new LoadInstr(valueAddress);
                    } else {
                        if (symbol.isArray()) {
                            if (((IrPointerType)symbol.getIrValueAdress().getType()).getTarget().isArray()) {
                                return new GetPtrInstr(symbol.getIrValueAdress(), new IrConstInt(0));
                            }
                            return new LoadInstr (symbol.getIrValueAdress());
                        }
                        return new LoadInstr(symbol.getIrValueAdress());
                    }
                }
            }
            default:
                return null;
        }
    }

    public static void calculateCond(Cond cond, IrBasicBlock ifBlock, IrBasicBlock elseBlock) {
            calculateLOr(cond.getLOrExp(), ifBlock, elseBlock);
    }

    private static void calculateLOr(LOrExp lOrExp, IrBasicBlock ifBlock, IrBasicBlock elseBlock) {
        ArrayList<LAndExp> lAndExps = lOrExp.getAndExps();
        for (int i = 0; i < lAndExps.size(); i++) {
            //短路求值
            if (i != lAndExps.size() - 1) {
                IrBasicBlock nextBlock = IrBuilder.newBasicBlock();
                calculateLAnd(lAndExps.get(i), ifBlock, nextBlock);
                IrBuilder.setCurrentBasicBlock(nextBlock);
                continue;
            }
            calculateLAnd(lAndExps.get(i), ifBlock, elseBlock);
        }
    }

    private static void calculateLAnd(LAndExp lAndExp, IrBasicBlock ifBlock, IrBasicBlock elseBlock) {
        ArrayList<EqExp>  eqExps = lAndExp.getEqExps();
        for (int i = 0; i < eqExps.size(); i++) {
            IrValue eq = calculateEq(eqExps.get(i));
            //短路求值
            if (i != eqExps.size() - 1) {
                IrBasicBlock nextBlock = IrBuilder.newBasicBlock();
                BrInstr brInstr = new BrInstr(nextBlock, elseBlock, eq);
                nextBlock.addPred(IrBuilder.currentBasicBlock);
                elseBlock.addPred(IrBuilder.currentBasicBlock);
                IrBuilder.setCurrentBasicBlock(nextBlock);
            } else {
                BrInstr brInstr = new BrInstr(ifBlock, elseBlock, eq);
                ifBlock.addPred(IrBuilder.currentBasicBlock);
                elseBlock.addPred(IrBuilder.currentBasicBlock);
            }
        }
    }

    private static IrValue calculateEq(EqExp eqExp) {
        ArrayList<RelExp> relExps = eqExp.getRelExps();
        ArrayList<BasicToken> ops =  eqExp.getOps();

        IrValue Lvalue = calculateRel(relExps.get(0));
        for (int i = 0; i < ops.size(); i++) {
            IrValue Rvalue = calculateRel(relExps.get(i + 1));
            switch (ops.get(i).getType()) {
                case EQL: {
                    Lvalue = (new CmpInstr(CmpInstr.Op.eq, convertToINT32(Lvalue), convertToINT32(Rvalue)));
                    break;
                }
                case NEQ: {
                    Lvalue = (new CmpInstr(CmpInstr.Op.ne, convertToINT32(Lvalue), convertToINT32(Rvalue)));
                    break;
                }
            }
        }
        return new CmpInstr(CmpInstr.Op.ne, convertToINT32(Lvalue), new IrConstInt(0));
        //INT1
    }

    private static IrValue calculateRel(RelExp relExp) {
        ArrayList<AddExp> addExps = relExp.getAddExps();
        ArrayList<Token.Type> ops = relExp.getOps();

        IrValue Lvalue = calculateAdd(addExps.get(0));
        for (int i = 0; i < ops.size(); i++) {
            IrValue Rvalue = calculateAdd(addExps.get(i + 1));
            switch (ops.get(i)) {
                case LSS: {
                    // <
                    Lvalue = (new CmpInstr(CmpInstr.Op.slt, convertToINT32(Lvalue), Rvalue));
                    break;
                }
                case LEQ:{
                    // <=
                    Lvalue = (new CmpInstr(CmpInstr.Op.sle, convertToINT32(Lvalue), Rvalue));
                    break;
                }
                case GRE:{
                    // >
                    Lvalue = (new CmpInstr(CmpInstr.Op.sgt, convertToINT32(Lvalue), Rvalue));
                    break;
                }
                case GEQ:{
                    // >=
                    Lvalue = (new CmpInstr(CmpInstr.Op.sge, convertToINT32(Lvalue), Rvalue));
                    break;
                }
            }
        }

        return Lvalue;//返回的是INT32或INT1
    }

    private static IrValue convertToINT32(IrValue value) {
        if (value.getType().isInt32()) {
            return value;
        } else {
            return new ZExtendInstr(value, new IrBaseType(32));
        }
    }
}
