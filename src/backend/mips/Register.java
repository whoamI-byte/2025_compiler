package backend.mips;

import java.util.ArrayList;

//在架构中，K0,K1专门用于计算时的两个操作寄存器，这样可以统一表示，简化过程。

public enum Register {
    ZERO("$zero"),

    V0("$v0"),
    V1("$v1"),

    A0("$a0"),
    A1("$a1"),
    A2("$a2"),
    A3("$a3"),

    T0("$t0"),
    T1("$t1"),
    T2("$t2"),
    T3("$t3"),
    T4("$t4"),
    T5("$t5"),
    T6("$t6"),
    T7("$t7"),
    T8("$t8"),
    T9("$t9"),

    S0("$s0"),
    S1("$s1"),
    S2("$s2"),
    S3("$s3"),
    S4("$s4"),
    S5("$s5"),
    S6("$s6"),
    S7("$s7"),

    //这两个专门用于计算或存储中间结果
    K0("$k0"),
    K1("$k1"),

    GP("$gp"),
    SP("$sp"),
    FP("$fp"),
    RA("$ra");


    private final String name;

    Register(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }

    public static Register getRegister(int index) {
        return values()[index];
    }

    public static ArrayList<Register> getLocalRegisters() {
        ArrayList<Register> locals = new ArrayList<>();
        locals.add(T0);
        locals.add(T1);
        locals.add(T2);
        locals.add(T3);
        locals.add(T4);
        return locals;
    }

    //这里将所有全局寄存器和T8、9作为alloca指令的载体
    public static  ArrayList<Register> getRegistersForAllocate() {
        ArrayList<Register> globals = new ArrayList<>();
        globals.add(S0);
        globals.add(S1);
        globals.add(S2);
        globals.add(S3);
        globals.add(S4);
        globals.add(S5);
        globals.add(S6);
        globals.add(S7);
        globals.add(T5);
        globals.add(T6);
        globals.add(T7);
        globals.add(T8);
        globals.add(T9);
        return  globals;
    }

    public static ArrayList<Register> getAllRegisters() {
        ArrayList<Register> allRegisters = new ArrayList<>();
        allRegisters.addAll(Register.getLocalRegisters());
        allRegisters.addAll(Register.getRegistersForAllocate());

        return allRegisters;
    }
}
