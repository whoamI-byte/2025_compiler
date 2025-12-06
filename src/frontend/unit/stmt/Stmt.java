package frontend.unit.stmt;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.block.Block;
import frontend.unit.exp.Cond;
import frontend.unit.exp.Exp;
import frontend.unit.exp.LVal;
import frontend.unit.token.BasicToken;

import java.util.ArrayList;

public class Stmt extends Node {
    public enum Type {
        ASSIGN,
        EXP,
        BLOCK,
        IF,
        FOR,
        BREAK,
        CONTINUE,
        RETURN,
        PRINTF,
        SEMIC
    }
    private boolean haveElse = false;
    private Type type;
    private Block block;
    private LVal lval;
    private Exp exp = null;
    private Cond cond = null;
    private ForStmt forStmt1 = null;
    private ForStmt forStmt2 = null;
    private Stmt stmt1 = null;
    private Stmt stmt2 = null;
    private BasicToken strConst;
    private ArrayList<Exp> printExps = new ArrayList<>();
    private int bcLine;
    private int returnLine;
    private int printLine;

    public Stmt(TokenStream tokenStream) {
        super(true, Syntype.Stmt);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        if (getCurToken().getType() == Token.Type.LBRACE) {
            Block block = new Block(tokenStream);
            block.parse();
            addChild(block);
            type = Type.BLOCK;
            this.block = block;
        } else if (getCurToken().getType() == Token.Type.IFTK) {
            parseIf();
            type = Type.IF;
        } else if (getCurToken().getType() == Token.Type.FORTK) {
            parseFor();
            type = Type.FOR;
        } else if (getCurToken().getType() == Token.Type.BREAKTK) {
            parseBreak();
            type = Type.BREAK;
        } else if (getCurToken().getType() == Token.Type.CONTINUETK) {
            parseContinue();
            type = Type.CONTINUE;
        } else if (getCurToken().getType() == Token.Type.RETURNTK) {
            parseReturn();
            type = Type.RETURN;
        } else if (getCurToken().getType() == Token.Type.PRINTFTK) {
            parsePrintf();
            type = Type.PRINTF;
        } else {
            if (getCurToken().getType() == Token.Type.SEMICN) {
                parseExp();
                type = Type.SEMIC;
            } else {
                //尝试解析一个Exp，然后判断后面是不是"="
                setBackPosition();
                AllErrors.setBackPosition();
                Exp exp = new Exp(tokenStream);
                exp.parse();

                if (getCurToken().getType() == Token.Type.ASSIGN) {
                    goBack();
                    AllErrors.goBack();
                    parseAssign();
                    type = Type.ASSIGN;
                } else {
                    goBack();
                    AllErrors.goBack();
                    parseExp();
                    type = Type.EXP;
                }
            }
        }
    }

    public Type getType() {
        return type;
    }

    private void parseIf() {
        BasicToken ifToken = new BasicToken(tokenStream);
        ifToken.parse();
        addChild(ifToken);

        BasicToken lparent = new BasicToken(tokenStream);
        lparent.parse();
        addChild(lparent);

        Cond cond = new Cond(tokenStream);
        cond.parse();
        addChild(cond);
        this.cond = cond;

        if (getCurToken().getType() == Token.Type.RPARENT) {
            BasicToken rparent = new BasicToken(tokenStream);
            rparent.parse();
            addChild(rparent);
        } else {
            // error-j
            AllErrors.addError("j", beforeToken().getLine());
        }

        Stmt stmt = new Stmt(tokenStream);
        stmt.parse();
        addChild(stmt);
        this.stmt1 = stmt;

        if (getCurToken().getType() == Token.Type.ELSETK) {
            haveElse = true;
            BasicToken elSetToken = new BasicToken(tokenStream);
            elSetToken.parse();
            addChild(elSetToken);

            Stmt stmt2 = new Stmt(tokenStream);
            stmt2.parse();
            addChild(stmt2);
            this.stmt2 = stmt2;
        }
    }

    public boolean haveElse() {
        return haveElse;
    }

    private void parseFor() {
        BasicToken forToken = new BasicToken(tokenStream);
        forToken.parse();
        addChild(forToken);

        BasicToken lparent = new BasicToken(tokenStream);
        lparent.parse();
        addChild(lparent);

        if (getCurToken().getType() != Token.Type.SEMICN) {
            ForStmt forStmt = new ForStmt(tokenStream);
            forStmt.parse();
            addChild(forStmt);
            this.forStmt1 = forStmt;
        }
        BasicToken semicnToken = new BasicToken(tokenStream);
        semicnToken.parse();
        addChild(semicnToken);

        if (getCurToken().getType() != Token.Type.SEMICN) {
            Cond cond = new Cond(tokenStream);
            cond.parse();
            addChild(cond);
            this.cond = cond;
        }

        semicnToken = new BasicToken(tokenStream);
        semicnToken.parse();
        addChild(semicnToken);

        if (getCurToken().getType() != Token.Type.RPARENT) {
            ForStmt forStmt = new ForStmt(tokenStream);
            forStmt.parse();
            addChild(forStmt);
            this.forStmt2 = forStmt;

            if (getCurToken().getType() != Token.Type.RPARENT) {
                //TODO error-j
                AllErrors.addError("j", beforeToken().getLine());
            } else {
                BasicToken rparent = new BasicToken(tokenStream);
                rparent.parse();
                addChild(rparent);
            }
        } else {
            BasicToken rparent = new BasicToken(tokenStream);
            rparent.parse();
            addChild(rparent);
        }

        Stmt stmt = new Stmt(tokenStream);
        stmt.parse();
        addChild(stmt);
        this.stmt1 = stmt;
    }

    private void parseBreak() {
        BasicToken breakToken = new BasicToken(tokenStream);
        breakToken.parse();
        addChild(breakToken);
        bcLine = breakToken.getLine();

        if (getCurToken().getType() != Token.Type.SEMICN) {
            //TODO error-i
            AllErrors.addError("i", beforeToken().getLine());
        } else {
            BasicToken semicnToken = new BasicToken(tokenStream);
            semicnToken.parse();
            addChild(semicnToken);
        }
    }

    private void parseContinue() {
        BasicToken continueToken = new BasicToken(tokenStream);
        continueToken.parse();
        addChild(continueToken);
        bcLine = continueToken.getLine();

        if (getCurToken().getType() != Token.Type.SEMICN) {
            //TODO error-i
            AllErrors.addError("i",  beforeToken().getLine());
        } else {
            BasicToken semicnToken = new BasicToken(tokenStream);
            semicnToken.parse();
            addChild(semicnToken);
        }
    }

    private void parseReturn() {
        BasicToken returnToken = new BasicToken(tokenStream);
        returnToken.parse();
        addChild(returnToken);
        returnLine = returnToken.getLine();

        if (isExp()) {
            Exp exp = new Exp(tokenStream);
            exp.parse();
            addChild(exp);
            this.exp = exp;
        }
        if (getCurToken().getType() == Token.Type.SEMICN) {
            BasicToken semicnToken = new BasicToken(tokenStream);
            semicnToken.parse();
            addChild(semicnToken);
        } else {
            AllErrors.addError("i", beforeToken().getLine());
        }
    }

    private void parsePrintf() {
        BasicToken printfToken = new BasicToken(tokenStream);
        printfToken.parse();
        addChild(printfToken);
        printLine = printfToken.getLine();

        int leftLine = getCurToken().getLine();
        BasicToken lparent = new BasicToken(tokenStream);
        lparent.parse();
        addChild(lparent);

        BasicToken stringToken = new BasicToken(tokenStream);
        stringToken.parse();
        addChild(stringToken);
        this.strConst = stringToken;

        while (getCurToken().getType() == Token.Type.COMMA) {
            BasicToken commaToken = new BasicToken(tokenStream);
            commaToken.parse();
            addChild(commaToken);

            Exp exp = new Exp(tokenStream);
            exp.parse();
            addChild(exp);
            printExps.add(exp);
        }

        if (getCurToken().getType() != Token.Type.RPARENT) {
            //error-j
            AllErrors.addError("j", leftLine);
        } else {
            BasicToken rparent = new BasicToken(tokenStream);
            rparent.parse();
            addChild(rparent);
        }

        if (getCurToken().getType() != Token.Type.SEMICN) {
            // error-i
            AllErrors.addError("i", beforeToken().getLine());
        } else {
            BasicToken semicnToken = new BasicToken(tokenStream);
            semicnToken.parse();
            addChild(semicnToken);
        }
    }

    private void parseExp() {
        if (isExp()) {
            Exp exp = new Exp(tokenStream);
            exp.parse();
            addChild(exp);
            this.exp = exp;
        }
        if (getCurToken().getType() == Token.Type.SEMICN) {
            BasicToken semicnToken = new BasicToken(tokenStream);
            semicnToken.parse();
            addChild(semicnToken);
        } else {
            AllErrors.addError("i", beforeToken().getLine());
        }
    }

    private void parseAssign() {
        LVal lVal = new LVal(tokenStream);
        lVal.parse();
        addChild(lVal);
        this.lval = lVal;

        BasicToken assignToken = new BasicToken(tokenStream);
        assignToken.parse();
        addChild(assignToken);

        Exp exp = new Exp(tokenStream);
        exp.parse();
        addChild(exp);
        this.exp = exp;

        if (getCurToken().getType() == Token.Type.SEMICN) {
            BasicToken semicnToken = new BasicToken(tokenStream);
            semicnToken.parse();
            addChild(semicnToken);
        } else {
            // error-i
            AllErrors.addError("i", beforeToken().getLine());
        }
    }

    private boolean isExp() {
        return getCurToken().getType() == Token.Type.PLUS ||
                getCurToken().getType() == Token.Type.MINU ||
                getCurToken().getType() == Token.Type.NOT ||
                getCurToken().getType() == Token.Type.IDENFR ||
                getCurToken().getType() == Token.Type.LPARENT ||
                getCurToken().getType() == Token.Type.INTCON;
    }

    public Block getBlock() {
        return block;
    }

    public LVal getLval() {
        return lval;
    }

    public Exp getExp() {
        return exp;
    }

    public Cond getCond() {
        return cond;
    }

    public ForStmt getForStmt1() {
        return forStmt1;
    }

    public ForStmt getForStmt2() {
        return forStmt2;
    }

    public Stmt getStmt1() {
        return stmt1;
    }

    public Stmt getStmt2() {
        return stmt2;
    }

    public BasicToken getStrConst() {
        return strConst;
    }

    public ArrayList<Exp> getPrintExps() {
        return printExps;
    }

    public int getReturnLine() {
        return returnLine;
    }

    public int getBcLine() {
        return bcLine;
    }

    public int getPrintLine() {
        return printLine;
    }
}
