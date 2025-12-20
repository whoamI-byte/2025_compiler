package midend.llvm.value;

import backend.mips.assembly.data.Word;
import midend.llvm.constant.IrConst;
import midend.llvm.constant.IrConstArray;
import midend.llvm.constant.IrConstInt;
import midend.llvm.type.IrType;

import java.util.ArrayList;

public class IrGlobalValue extends IrValue{
    private final IrConst value;
    public IrGlobalValue(IrConst value, IrType type, String name){
        super(type,name);
        this.value = value;
    }

    @Override
    public String toString() {
        return this.name + " = dso_local global " + value.toString();
    }

    @Override
    public void toMips() {
        ArrayList<Integer> initValues = new ArrayList<>();
        if (value instanceof IrConstInt) {
            initValues.add(((IrConstInt)value).getValue());
            new Word(getMipsLabel(), initValues);
        } else {
            IrConstArray array = (IrConstArray)value;
            for (int i = 0; i < array.getSize(); i++) {
                initValues.add(array.getArrayInt(i).getValue());
            }
            new Word(getMipsLabel(), initValues);
        }
    }
}
