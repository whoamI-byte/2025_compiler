package midend.llvm.type;

public class IrPointerType extends IrType {
    private final IrType target;

    public IrPointerType(IrType target) {
        this.target = target;
    }

    public IrType getTarget() {
        return target;
    }

    @Override
    public String toString() {
        return target.toString() + "*";
    }
}
