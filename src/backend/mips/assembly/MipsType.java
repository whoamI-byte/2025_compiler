package backend.mips.assembly;

//这个类只是放着看需要构建哪些指令，实际上并没有什么用。
public enum MipsType {
    ALU, // add, sub, and, or
        //特殊的是mult, div要结合mflo使用

    COMPARE,//比较赋值

    SLL,//移位指令

    LDST,// lw, sw

    BRANCH,//只用bne,  bne $0, $t1, trueLabel 不等零时跳转到真标签

    JUMP,// j, jal, jr

    SYSCALL, //syscall

    FAKE,//la, li, move

    DATA //.word, .asciiz,
}
