package midend.llvm.value;

import midend.llvm.type.IrType;
import midend.llvm.use.Use;

import java.util.ArrayList;

public class IrValue {
        protected final IrType type;
        protected final String name;
        protected ArrayList<Use> useList = new ArrayList<>();

        public IrValue(IrType type, String name) {
            this.type = type;
            this.name = name;
        }

        public void addUse(Use use) {
            useList.add(use);
        }

        public String getName() {
            return name;
        }

        public IrType getType() {
            return type;
        }

        public String toString() {
            return "";
        }

}
