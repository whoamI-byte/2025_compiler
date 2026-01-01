package midend.llvm.use;

import midend.llvm.type.IrType;
import midend.llvm.value.IrValue;

import java.util.ArrayList;

public class User extends IrValue {
    protected final ArrayList<IrValue> values = new ArrayList<>();
    protected final ArrayList<IrValue> users = new ArrayList<>();

    public User(IrType type, String name) {
        super(type, name);
    }

    public void addUseValue(IrValue value) {
        if (value == null) {
            return;
        }
        values.add(value);
        //这里增加了被使用者索引到使用者的操作，方便之后的替换。
        if (value instanceof User) {
            ((User) value).addUser(this);
        }
        Use use = new Use(this, value);
        addUse(use);
    }

    public void addUser(IrValue value) {
        if (value == null) {
            return;
        }
        users.add(value);
    }

    public ArrayList<IrValue> getUsedValues() {
        return values;
    }

    public ArrayList<IrValue> getUsers() {
        return users;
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
