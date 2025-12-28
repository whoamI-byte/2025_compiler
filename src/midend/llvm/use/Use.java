package midend.llvm.use;

import midend.llvm.value.IrValue;

public class Use {
    private final User user;
    private IrValue value;

    public Use(User user, IrValue value) {
        this.user = user;
        this.value = value;
    }

    public User getUser() {
        return user;
    }
    public IrValue getValue() {
        return value;
    }

    public void setValue(IrValue value) {
        this.value = value;
    }
}
