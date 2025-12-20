package midend.llvm.constant;

import midend.llvm.type.IrArrayType;
import midend.llvm.type.IrBaseType;
import midend.llvm.type.IrType;

import java.util.ArrayList;

public class IrConstArray extends IrConst {
    private final ArrayList<IrConst> arrayList; //实际存储的值，可能不够size
    private final int size;//数组长度

    public IrConstArray(String name, int size, ArrayList<IrConst> arrayList) {
        super(name, new IrArrayType(new IrBaseType(32), size));
        this.arrayList = arrayList;
        this.size = size;
    }

    public IrConstInt getArrayInt(int position) {
        if (position >= arrayList.size()) {
            return new IrConstInt(0);
        }
        return (IrConstInt) arrayList.get(position);
    }

    public int getSize() {
        return size;
    }

    @Override
    public String toString()
    {
        if (arrayList.isEmpty())
        {
            return type.toString() + " zeroinitializer";
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append(type.toString() + " [");

            for (int i = 0; i < size; i++){
                if (i >= arrayList.size()) {
                    sb.append("i32 0");
                } else {
                    sb.append(arrayList.get(i).toString());
                }
                if (i == size - 1) {
                    break;
                }
                sb.append(", ");
            }
            sb.append("]");

            return sb.toString();
        }
    }
}
