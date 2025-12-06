package midend.llvm.use;

import midend.llvm.type.IrType;
import midend.llvm.value.IrValue;

import java.util.ArrayList;

public class User extends IrValue {
    protected final ArrayList<IrValue> values = new ArrayList<>();

    public User(IrType type, String name) {
        super(type, name);
    }

    public void addUseValue(IrValue value) {
        if (value == null) {
            return;
        }
        values.add(value);
        Use use = new Use(this, value);
        addUse(use);
    }

}
