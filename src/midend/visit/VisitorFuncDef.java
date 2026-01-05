package midend.visit;

import frontend.AllErrors;
import frontend.unit.block.Block;
import frontend.unit.funcDef.FuncDef;
import frontend.unit.stmt.Stmt;
import midend.llvm.IrBuilder;
import midend.llvm.instr.AllocInstr;
import midend.llvm.instr.ReturnInstr;
import midend.llvm.instr.StoreInstr;
import midend.llvm.type.IrBaseType;
import midend.llvm.type.IrPointerType;
import midend.llvm.value.IrFunction;
import midend.llvm.value.IrParameter;
import midend.llvm.value.IrValue;
import midend.symbol.FuncSymbol;
import midend.symbol.Symbol;
import midend.symbol.SymbolControl;
import midend.symbol.SymbolType;

import java.util.ArrayList;

public class VisitorFuncDef {

    public static void visit(FuncDef funcDef){
        ArrayList<Symbol> symbols = funcDef.getSymbols();
        FuncSymbol funcSymbol = funcDef.getFuncSymbol();

        //创建函数并关联到符号
        IrFunction thisFunction = IrBuilder.newFunction(funcSymbol.getName(),
                funcSymbol.getSymbolType() == SymbolType.VoidFunc ?
                new IrBaseType(0) : new IrBaseType(32));
        funcSymbol.setIrValueAdress(thisFunction);

        boolean needReturn = (funcSymbol.getSymbolType() == SymbolType.IntFunc);
        for (Symbol symbol : symbols){
            funcSymbol.addFormalParam(symbol.getSymbolType());
        }
        if (!SymbolControl.getCurTable().addSymbol(funcSymbol)) {
            AllErrors.addError("b", funcSymbol.getLine());
        }

        // 约束在访问块、函数之前，要先新建表再进入

        SymbolControl.createSymbolTable();
        ArrayList<IrParameter> irParameters = new ArrayList<>();
        for (Symbol symbol : symbols){
            boolean isArray = symbol.isArray();
            IrParameter parameter = new IrParameter(isArray? new IrPointerType(new IrBaseType(32)) : new IrBaseType(32),
                    IrBuilder.getLocalValueName());
            irParameters.add(parameter);
            thisFunction.addParameter(parameter);

            if (!SymbolControl.getCurTable().addSymbol(symbol)) {
                AllErrors.addError("b", symbol.getLine());
            }
        }

        for (int i = 0; i <= symbols.size() - 1; i++){
            Symbol symbol = symbols.get(i);
            boolean isArray = symbol.isArray();
            IrParameter parameter = irParameters.get(i);
            IrValue adress;
            if (isArray) {
                adress = new AllocInstr(new IrPointerType(new IrBaseType(32)));
            } else {
                adress = new AllocInstr(new IrBaseType(32));
            }
            new StoreInstr(parameter, adress);
            symbol.setIrValueAdress(adress);
        }

        VisitorBlock.visit(funcDef.getBlock(), needReturn);
        //在退出函数之前检查当前块的最后一条语句是否是Return,这里是LLVM IR的设计，确保每一个函数最终都有返回语句。
        if (!(IrBuilder.currentBasicBlock.lastInstructionI() instanceof ReturnInstr)) {
            new ReturnInstr(null);
        }
        //下面才是语义分析错误处理
        if (needReturn) {
            Block block =  funcDef.getBlock();
            if (block.getContents().isEmpty()) {
                AllErrors.addError("g", block.getEndLine());
            } else {
                Stmt stmt = (Stmt) block.getContents().get(block.getContents().size() - 1);
                if (!(stmt.getType() == Stmt.Type.RETURN)) {
                    AllErrors.addError("g", block.getEndLine());
                }
            }
        }
        SymbolControl.dropSymbolTable();
    }
}
