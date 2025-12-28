package midend.llvm;

import midend.llvm.constant.IrConstString;
import midend.llvm.type.IrType;
import midend.llvm.value.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Stack;

public class IrBuilder {
    public static int globalCounter = 0;
    private static int localVarCounter = -1;
    private static int blockCounter = -1;
    private static int stringCounter = -1;
    private static IrModule module = null;
    public static IrFunction currentFunction = null;
    public static IrBasicBlock currentBasicBlock = null;
    private static Stack<IrLoop> loopStack = new Stack<>();

    private static final String global_prefix = "@_";
    private static final String local_prefix = "%";
    private static final String function_prefix = "@";
    private static final String block_prefix = "Block_";

    private static ArrayList<IrGlobalValue> globalValues = new ArrayList<>();
    private static HashMap<String, IrGlobalValue> globalVaulesTable = new HashMap<>();

    public static void setIrModule(IrModule IrModule) {
        module = IrModule;
    }

    public static void setCurrentFunction(IrFunction IrFunction) {
        currentFunction = IrFunction;
    }

    //输出时用
    public static void clearLocalCounter() {
        localVarCounter = -1;
    }

    public static String getGlobalValueName(String name) {
        return global_prefix + name;
    }

    public static String getStringName() {
        stringCounter++;
        return "@.str." + stringCounter;
    }

    public static String getBlockName() {
        blockCounter++;
        return block_prefix +  blockCounter;
    }

    public static String getLocalValueName() {
        localVarCounter++;
        return local_prefix + localVarCounter;
    }

    public static void addGlobalValue(IrGlobalValue globalValue) {
        module.addGlobal(globalValue);
        globalValues.add(globalValue);
        globalVaulesTable.put(globalValue.getName(), globalValue);
    }

    public static void addConstString(IrConstString constString) {
        module.addConstString(constString);
    }

    public static IrFunction newFunction(String name, IrType returnType) {
        IrFunction function = new IrFunction(returnType, function_prefix + name);
        module.addFunction(function);
        currentFunction = function;
        //将计数器重置
        localVarCounter = -1;
        blockCounter = -1;
        //初始化一个基本块
        setCurrentBasicBlock(newBasicBlock());

        return function;
    }

    public static void setCurrentBasicBlock(IrBasicBlock block) {
        currentBasicBlock = block;
    }

    public static IrBasicBlock newBasicBlock() {
        IrBasicBlock block = new IrBasicBlock(getBlockName(), currentFunction);
        currentFunction.addBlock(block);
        return block;
    }

    public static void addInstruction(IrInstruction instruction) {
        currentBasicBlock.addInstruction(instruction);
    }

    public static void addLoop(IrLoop loop) {
        loopStack.push(loop);
    }

    public static IrLoop popLoop() {
        return loopStack.pop();
    }

    public static IrLoop peekLoop() {
        return loopStack.peek();
    }

}
