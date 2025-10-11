package frontend.lexer;

import java.io.*;
import java.util.ArrayList;
import java.util.PriorityQueue;
import frontend.Error;

public class Lexer {
    private final ArrayList<Token> tokens = new ArrayList<>();
    private int nowLine = 1;
    private int curChar;
    private final StringBuilder nowString = new StringBuilder();
    private final PushbackReader reader;
    private final PriorityQueue<frontend.Error> errors;

    public Lexer(PushbackReader reader, PriorityQueue<frontend.Error> errors) {
        this.reader = reader;
        this.errors = errors;
    }

    public void lexer() throws IOException {
        while((curChar = reader.read()) != -1) {
            Token token;
            if (curChar == ' ') {
                continue;
            }
            if (curChar == '\r') {
                if ((curChar = reader.read()) == '\n') {
                    nowLine++;
                } else {
                    reader.unread(curChar);
                }
                continue;
            }
            if (curChar == '\n') {
                nowLine++;
                continue;
            } else if (curChar == '"') {
                token = getStrConst(curChar);
                nowString.delete(0, nowString.length());
            } else if (isDigit(curChar)) {
                token = getNum(curChar);
                nowString.delete(0, nowString.length());
            } else if (isChar(curChar)) {
                token = getString(curChar);
                nowString.delete(0, nowString.length());
            } else {
                token = specialToken(curChar);
               if (token == null) {
                   continue;
               }
            }
            token.setLine(nowLine);
            tokens.add(token);
        }
    }

    /*public void print() throws IOException {
        if (error) {
            return;
        }
            for (Token token : tokens) {
                String str;
                str = token.getName() + " " + token.getValue();
                writer.write(str);
                writer.newLine();
            }
    }*/

    private boolean isDigit(int ch) {
        return ch >= '0' && ch <= '9';
    }

    private boolean isChar(int ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z');
    }

    private Token specialToken(int ch) throws IOException {
        switch (ch) {
            case '+': return new Token(Token.Type.PLUS, "+");
            case '-': return new Token(Token.Type.MINU, "-");
            case '*': return new Token(Token.Type.MULT, "*");
            case '/': {
                curChar = reader.read();
                if (curChar == '/') {
                    comment(curChar);
                    return null;
                } else if (curChar == '*') {
                    multiComment(curChar);
                    return null;
                } else {
                    reader.unread(curChar);
                }
                return new Token(Token.Type.DIV, "/");
            }
            case '%': return new Token(Token.Type.MOD, "%");
            case '<': {
                curChar = reader.read();
                if (curChar == '=') {
                    return new Token(Token.Type.LEQ, "<=");
                }
                reader.unread(curChar);
                return new Token(Token.Type.LSS, "<");
            }
            case '>': {
                curChar = reader.read();
                if (curChar == '=') {
                    return new Token(Token.Type.GEQ, ">=");
                }
                reader.unread(curChar);
                return new Token(Token.Type.GRE, ">");
            }
            case '=': {
                curChar = reader.read();
                if (curChar == '=') {
                    return new Token(Token.Type.EQL, "==");
                }
                reader.unread(curChar);
                return new Token(Token.Type.ASSIGN, "=");
            }
            case ';': return new Token(Token.Type.SEMICN, ";");
            case ',': return new Token(Token.Type.COMMA, ",");
            case '(': return new Token(Token.Type.LPARENT, "(");
            case ')': return new Token(Token.Type.RPARENT, ")");
            case '[': return new Token(Token.Type.LBRACK, "[");
            case ']': return new Token(Token.Type.RBRACK, "]");
            case '{': return new Token(Token.Type.LBRACE, "{");
            case '}': return new Token(Token.Type.RBRACE, "}");
            case '!': {
                curChar = reader.read();
                if (curChar == '=') {
                    return new Token(Token.Type.NEQ, "!=");
                }
                reader.unread(curChar);
                return new Token(Token.Type.NOT, "!");
            }
            case '&': {
                curChar = reader.read();
                if (curChar == '&') {
                    return new Token(Token.Type.AND, "&&");
                }
                reader.unread(curChar);
                Error error = new Error("a", nowLine);
                errors.add(error);
                return new Token(Token.Type.AND, "&&");
            }
            case '|': {
                curChar = reader.read();
                if (curChar == '|') {
                    return new Token(Token.Type.OR, "||");
                }
                reader.unread(curChar);
                Error error = new Error("a", nowLine);
                errors.add(error);
                return new Token(Token.Type.OR, "||");
            }
            default: return null;
        }
    }

    private Token getNum(int curChar) throws IOException {
        nowString.append((char) curChar);
        while(isDigit(curChar = reader.read())) {
            nowString.append((char) curChar);
        }
        reader.unread(curChar);
        return new Token(Token.Type.INTCON, nowString.toString());
    }

    private Token getString(int curChar) throws IOException {
            while(isChar(curChar) || isDigit(curChar) || curChar == 95) {
                nowString.append((char) curChar);
                curChar = reader.read();
            }
            reader.unread(curChar);
        if ("const".equals(nowString.toString())) {
            return new Token(Token.Type.CONSTTK, "const");
        } else if ("int".equals(nowString.toString())) {
            return new Token(Token.Type.INTTK, "int");
        } else if ("static".equals(nowString.toString())) {
            return new Token(Token.Type.STATICTK, "static");
        } else if ("break".equals(nowString.toString())) {
            return new Token(Token.Type.BREAKTK, "break");
        } else if ("continue".equals(nowString.toString())) {
            return new Token(Token.Type.CONTINUETK, "continue");
        } else if ("if".equals(nowString.toString())) {
            return new Token(Token.Type.IFTK, "if");
        } else if ("else".equals(nowString.toString())) {
            return new Token(Token.Type.ELSETK, "else");
        } else if ("for".equals(nowString.toString())) {
            return new Token(Token.Type.FORTK, "for");
        } else if ("return".equals(nowString.toString())) {
            return new Token(Token.Type.RETURNTK, "return");
        } else if ("void".equals(nowString.toString())) {
            return new Token(Token.Type.VOIDTK, "void");
        } else if ("main".equals(nowString.toString())) {
            return new Token(Token.Type.MAINTK, "main");
        } else if ("printf".equals(nowString.toString())) {
            return new Token(Token.Type.PRINTFTK, "printf");
        }
        return new Token(Token.Type.IDENFR, nowString.toString());
    }

    private Token getStrConst(int curChar) throws IOException {
        nowString.append((char) curChar);
        curChar = reader.read();
        while (curChar != '"') {
            /*if (isNormalChar(curChar) || isFormatChar(curChar)) {
                nowString.append((char) curChar);
            } else {
                break; //可以增加错误处理
            }*/
            nowString.append((char) curChar);
            curChar = reader.read();
        }
        nowString.append((char) curChar);
        return new Token(Token.Type.STRCON, nowString.toString());
    }

    private void comment(int curChar) throws IOException{
        while (curChar != '\n'){
            curChar = reader.read();
        }
        nowLine++;
    }

    private void multiComment(int curChar) throws IOException{
        while (true) {
            curChar = reader.read();
            if (curChar == '\n') {
                nowLine++;
                continue;
            }
            if (curChar == '*') {
                if ((curChar = reader.read()) == '/') {
                    break;
                } else {
                    reader.unread(curChar);
                }
            }
        }
    }

    public ArrayList<Token> getTokens() {
        return tokens;
    }
}
