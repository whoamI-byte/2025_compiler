package midend.llvm.type;

public class IrArrayType extends IrType {
    private final IrType elementType;
    private final int elementSize;

    public IrArrayType(IrType elementType, int elementSize)
    {
        this.elementType = elementType;
        this.elementSize = elementSize;
    }

    public IrType getElementType() {
        return elementType;
    }
    public int getElementSize() {
        return elementSize;
    }

    @Override
    public String toString() {
        return "[" + elementSize + " x " +  elementType.toString() + "]";
    }
}
