package midend.llvm.type;

public class IrBaseType extends IrType {
    private final int width;

    public IrBaseType(int width) {
        this.width = width;
    }

    public int getWidth() {
        return width;
    }

    @Override
    public String toString() {
        switch (width) {
            case 0:
                return "void";
            case 1:
                return "i1";
            case 8:
                return "i8";
            case 32:
                return "i32";
            default:
                throw new IllegalArgumentException("Illegal width: " + width);
        }
    }

}
