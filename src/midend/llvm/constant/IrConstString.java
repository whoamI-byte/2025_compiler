package midend.llvm.constant;

import midend.llvm.IrBuilder;
import midend.llvm.type.IrArrayType;
import midend.llvm.type.IrBaseType;

public class IrConstString extends IrConst {
    private final String string;
    public IrConstString(String string, int size) {
        super(IrBuilder.getStringName(), new IrArrayType(new IrBaseType(8), size + 1));
        this.string = string;
        IrBuilder.addConstString(this);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(name + " = private unnamed_addr constant " + type.toString() + " c\"");
        for (char c : string.toCharArray()) {
            if (c == '\n') {
                sb.append("\\0A");
            } else {
                sb.append(c);
            }
        }
        sb.append("\\00\"");
        return sb.toString();
    }
}
