package midend.llvm.instr;

public enum InstrType {
    ALU,

    CMP,

    CALL,

    ALLOCATE,
    LOAD,
    STORE,

    GET_PTR,

    PHI,

    Z_EXTEND,
    TRUNC,

    BR,

    RET,

    IO
}
