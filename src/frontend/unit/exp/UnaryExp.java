package frontend.unit.exp;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.funcDef.FuncRParams;
import frontend.unit.token.BasicToken;
import frontend.unit.token.UnaryOp;

public class UnaryExp extends Node {
    private PrimaryExp primaryExp;
    private UnaryOp unaryOp;
    private FuncRParams funcRParams;
    private UnaryExp unaryExp;
    private String funcName;
    private int typeNum = 4;
    private int line = 0;
    public UnaryExp(TokenStream tokenStream) {
        super(true, Syntype.UnaryExp);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        if (isUnaryOp()) {
            parseUnaryExp();
            typeNum = 3;
        } else if (getCurToken().getType() == Token.Type.INTCON ||
            getCurToken().getType() == Token.Type.LPARENT) {
            parsePriExp();
            typeNum = 1;
        } else if (getCurToken().getType() == Token.Type.IDENFR){
            if (readAfter(1).getType() == Token.Type.LPARENT) {
                parseFunc();
                typeNum = 2;
            } else {
                parsePriExp();
                typeNum = 1;
            }
        }
    }

    public int getLine() {
        return line;
    }

    private void parseFunc() {
        BasicToken ident = new BasicToken(tokenStream);
        ident.parse();
        addChild(ident);
        funcName = ident.getName();
        line = ident.getLine();

        int leftLine = getCurToken().getLine();
        BasicToken lparen = new BasicToken(tokenStream);
        lparen.parse();
        addChild(lparen);

        if (isFuncRParams()) {
            FuncRParams funcRParams = new FuncRParams(tokenStream);
            funcRParams.parse();
            addChild(funcRParams);
            this.funcRParams = funcRParams;
        }

        if (getCurToken().getType() == Token.Type.RPARENT) {
            BasicToken rparen = new BasicToken(tokenStream);
            rparen.parse();
            addChild(rparen);
        } else {
            // error-j
            AllErrors.addError("j", leftLine);
        }
    }

    private void parsePriExp() {
        PrimaryExp primaryExp = new PrimaryExp(tokenStream);
        primaryExp.parse();
        addChild(primaryExp);
        this.primaryExp = primaryExp;
    }

    private void parseUnaryExp() {
        UnaryOp unaryOp = new UnaryOp(tokenStream);
        unaryOp.parse();
        addChild(unaryOp);
        this.unaryOp = unaryOp;

        UnaryExp unaryExp = new UnaryExp(tokenStream);
        unaryExp.parse();
        addChild(unaryExp);
        this.unaryExp = unaryExp;
    }

    private boolean isUnaryOp() {
        return getCurToken().getType().equals(Token.Type.NOT) ||
                getCurToken().getType().equals(Token.Type.PLUS) ||
                getCurToken().getType().equals(Token.Type.MINU);
    }

    private boolean isFuncRParams() {
        return isUnaryOp() || getCurToken().getType().equals(Token.Type.LPARENT) ||
                getCurToken().getType().equals(Token.Type.IDENFR) ||
                getCurToken().getType().equals(Token.Type.INTCON);
    }

    public PrimaryExp getPrimaryExp() {
        return primaryExp;
    }

    public FuncRParams getFuncRParams() {
        return funcRParams;
    }

    public UnaryOp getUnaryOp() {
        return unaryOp;
    }

    public String getFuncName() {
        return funcName;
    }
    public int getTypeNum() {
        return typeNum;
    }

    public UnaryExp getUnaryExp() {
        return unaryExp;
    }
}
