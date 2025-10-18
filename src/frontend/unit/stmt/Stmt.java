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

public class Stmt extends Node {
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
        } else if (getCurToken().getType() == Token.Type.IFTK) {
            parseIf();
        } else if (getCurToken().getType() == Token.Type.FORTK) {
            parseFor();
        } else if (getCurToken().getType() == Token.Type.BREAKTK) {
            parseBreak();
        } else if (getCurToken().getType() == Token.Type.CONTINUETK) {
            parseContinue();
        } else if (getCurToken().getType() == Token.Type.RETURNTK) {
            parseReturn();
        } else if (getCurToken().getType() == Token.Type.PRINTFTK) {
            parsePrintf();
        } else {
            if (getCurToken().getType() == Token.Type.SEMICN) {
                parseExp();
            } else {
                //尝试解析一个Exp，然后判断后面是不是"="
                setBackPosition();
                Exp exp = new Exp(tokenStream);
                exp.parse();

                if (getCurToken().getType() == Token.Type.ASSIGN) {
                    goBack();
                    parseAssign();
                } else {
                    goBack();
                    parseExp();
                }
            }
        }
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

        if (getCurToken().getType() == Token.Type.RPARENT) {
            BasicToken rparent = new BasicToken(tokenStream);
            rparent.parse();
            addChild(rparent);
        } else {
            // error-j
            Error error = new Error("j", beforeToken().getLine());
            AllErrors.errors.add(error);
        }

        Stmt stmt = new Stmt(tokenStream);
        stmt.parse();
        addChild(stmt);

        if (getCurToken().getType() == Token.Type.ELSETK) {
            BasicToken elSetToken = new BasicToken(tokenStream);
            elSetToken.parse();
            addChild(elSetToken);

            Stmt stmt2 = new Stmt(tokenStream);
            stmt2.parse();
            addChild(stmt2);
        }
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
        }
        BasicToken semicnToken = new BasicToken(tokenStream);
        semicnToken.parse();
        addChild(semicnToken);

        if (getCurToken().getType() != Token.Type.SEMICN) {
            Cond cond = new Cond(tokenStream);
            cond.parse();
            addChild(cond);
        }

        semicnToken = new BasicToken(tokenStream);
        semicnToken.parse();
        addChild(semicnToken);

        if (getCurToken().getType() != Token.Type.RPARENT) {
            ForStmt forStmt = new ForStmt(tokenStream);
            forStmt.parse();
            addChild(forStmt);

            if (getCurToken().getType() != Token.Type.RPARENT) {
                //TODO error-j
                Error error = new Error("j", beforeToken().getLine());
                AllErrors.errors.add(error);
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
    }

    private void parseBreak() {
        BasicToken breakToken = new BasicToken(tokenStream);
        breakToken.parse();
        addChild(breakToken);

        if (getCurToken().getType() != Token.Type.SEMICN) {
            //TODO error-i
            Error error = new Error("i",  beforeToken().getLine());
            AllErrors.errors.add(error);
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

        if (getCurToken().getType() != Token.Type.SEMICN) {
            //TODO error-i
            Error error = new Error("i", beforeToken().getLine());
            AllErrors.errors.add(error);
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

        if (isExp()) {
            Exp exp = new Exp(tokenStream);
            exp.parse();
            addChild(exp);
        }
        if (getCurToken().getType() == Token.Type.SEMICN) {
            BasicToken semicnToken = new BasicToken(tokenStream);
            semicnToken.parse();
            addChild(semicnToken);
        } else {
            Error error = new Error("i", beforeToken().getLine());
            AllErrors.errors.add(error);
        }
    }

    private void parsePrintf() {
        BasicToken printfToken = new BasicToken(tokenStream);
        printfToken.parse();
        addChild(printfToken);

        BasicToken lparent = new BasicToken(tokenStream);
        lparent.parse();
        addChild(lparent);

        BasicToken stringToken = new BasicToken(tokenStream);
        stringToken.parse();
        addChild(stringToken);

        while (getCurToken().getType() == Token.Type.COMMA) {
            BasicToken commaToken = new BasicToken(tokenStream);
            commaToken.parse();
            addChild(commaToken);

            Exp exp = new Exp(tokenStream);
            exp.parse();
            addChild(exp);
        }

        if (getCurToken().getType() != Token.Type.RPARENT) {
            //error-j
            Error error = new Error("j", beforeToken().getLine());
            AllErrors.errors.add(error);
        } else {
            BasicToken rparent = new BasicToken(tokenStream);
            rparent.parse();
            addChild(rparent);
        }

        if (getCurToken().getType() != Token.Type.SEMICN) {
            // error-i
            Error error = new Error("i", beforeToken().getLine());
            AllErrors.errors.add(error);
        } else {
            BasicToken semicnToken = new BasicToken(tokenStream);
            semicnToken.parse();
            addChild(semicnToken);
        }
    }

    private void parseExp() {
        if (getCurToken().getType() == Token.Type.SEMICN) {
            BasicToken semicnToken = new BasicToken(tokenStream);
            semicnToken.parse();
            addChild(semicnToken);
        } else {
            Exp exp = new Exp(tokenStream);
            exp.parse();
            addChild(exp);

            if (getCurToken().getType() == Token.Type.SEMICN) {
                BasicToken semicnToken = new BasicToken(tokenStream);
                semicnToken.parse();
                addChild(semicnToken);
            } else {
                // error-i
                Error error = new Error("i", beforeToken().getLine());
                AllErrors.errors.add(error);
            }
        }
    }

    private void parseAssign() {
        LVal lVal = new LVal(tokenStream);
        lVal.parse();
        addChild(lVal);

        BasicToken assignToken = new BasicToken(tokenStream);
        assignToken.parse();
        addChild(assignToken);

        Exp exp = new Exp(tokenStream);
        exp.parse();
        addChild(exp);

        if (getCurToken().getType() == Token.Type.SEMICN) {
            BasicToken semicnToken = new BasicToken(tokenStream);
            semicnToken.parse();
            addChild(semicnToken);
        } else {
            // error-i
            Error error = new Error("i", beforeToken().getLine());
            AllErrors.errors.add(error);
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
}
