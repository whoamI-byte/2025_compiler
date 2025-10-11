package frontend.lexer;

public class Token {
    public enum Type{
        IDENFR,      // 标识符
        INTCON,      // 整型常量
        STRCON,      // 字符串常量
        CONSTTK,     // const
        INTTK,       // int
        STATICTK,    // static
        BREAKTK,     // break
        CONTINUETK,  // continue
        IFTK,        // if
        ELSETK,      // else
        FORTK,       // for
        RETURNTK,    // return
        VOIDTK,      // void
        MAINTK,      // main
        PRINTFTK,    // printf
        PLUS,        // +
        MINU,        // -
        MULT,        // *
        DIV,         // /
        MOD,         // %
        LSS,         // <
        LEQ,         // <=
        GRE,         // >
        GEQ,         // >=
        EQL,         // ==
        NEQ,         // !=
        ASSIGN,      // =
        SEMICN,      // ;
        COMMA,       // ,
        LPARENT,     // (
        RPARENT,     // )
        LBRACK,      // [
        RBRACK,      // ]
        LBRACE,      // {
        RBRACE,      // }
        NOT,         // !
        AND,         // &&
        OR        // ||
    }

    private Type type;
    private String value;
    private int line;

    public Token (Token.Type type, String value) {
        this.type = type;
        this.value = value;
    }

    public void setLine(int line) {
        this.line = line;
    }

    public int getLine() {
        return line;
    }

    public String getName() {
        return this.type.name();
    }

    public Type getType() {
        return this.type;
    }

    public String getValue() {
        return this.value;
    }
}
