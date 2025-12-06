package midend.llvm.instr;

import midend.llvm.constant.IrConstString;
import midend.llvm.type.IrArrayType;
import midend.llvm.type.IrBaseType;
import midend.llvm.type.IrPointerType;
import midend.llvm.value.IrInstruction;
import midend.llvm.value.IrValue;

public class GetPtrInstr extends IrInstruction {
    public GetPtrInstr(IrValue pointer, IrValue offset) {
        super(pointer instanceof IrConstString ? new IrPointerType(new IrBaseType(8)) :
                new IrPointerType(new IrBaseType(32)), InstrType.GET_PTR);
        addUseValue(pointer);
        addUseValue(offset);
    }

    public IrValue getPtr() {
        return values.get(0);
    }

    public IrValue getOffset() {
        return values.get(1);
    }

    @Override
    public String toString() {
        IrValue ptr = getPtr();
        IrValue offset = getOffset();
        if (ptr instanceof IrConstString) {
            return name + " = getelementptr " + ptr.getType() + ", " + ptr.getType() + "* " + ptr.getName()
                    +", i32 0, " + offset.getType().toString() + " " + offset.getName();
        } else {
            if (((IrPointerType)ptr.getType()).getTarget().isArray()) {
                return name + " = getelementptr " + ((IrPointerType) ptr.getType()).getTarget().toString() + ", " +
                        ptr.getType().toString() + " " + ptr.getName() + ", i32 0, "
                        + offset.getType().toString() + " " + offset.getName();
            } else {
                return name + " = getelementptr " + ((IrPointerType) ptr.getType()).getTarget().toString() + ", " +
                        ptr.getType().toString() + " " + ptr.getName() + ", "
                        + offset.getType().toString() + " " + offset.getName();
            }
        }

    }
}
