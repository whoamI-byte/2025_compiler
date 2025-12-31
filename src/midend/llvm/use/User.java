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

    public ArrayList<IrValue> getUsedValues() {
        return values;
    }

    //这里是用于用一个值替换现在所用的值
    public void changeMember(IrValue before, IrValue target) {
        for (int i = 0; i < values.size(); i++) {
            if (before == values.get(i)) {
                values.set(i, target);
                break;
            }
        }
        for (Use use : useList) {
            //注意这里应该是同一个对象
            if (use.getValue() == before) {
                use.setValue(target);
            }
        }
    }

}
