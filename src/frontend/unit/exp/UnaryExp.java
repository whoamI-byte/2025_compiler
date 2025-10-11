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
    public UnaryExp(TokenStream tokenStream) {
        super(true, Syntype.UnaryExp);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        if (isUnaryOp()) {
            parseUnaryExp();
        } else if (getCurToken().getType() == Token.Type.INTCON ||
            getCurToken().getType() == Token.Type.LPARENT) {
            parsePriExp();
        } else if (getCurToken().getType() == Token.Type.IDENFR){
            if (readAfter(1).getType() == Token.Type.LPARENT) {
                parseFunc();
            } else {
                parsePriExp();
            }
        }
    }

    private void parseFunc() {
        BasicToken ident = new BasicToken(tokenStream);
        ident.parse();
        addChild(ident);

        BasicToken lparen = new BasicToken(tokenStream);
        lparen.parse();
        addChild(lparen);

        if (isFuncRParams()) {
            FuncRParams funcRParams = new FuncRParams(tokenStream);
            funcRParams.parse();
            addChild(funcRParams);
        }

        if (getCurToken().getType() == Token.Type.RPARENT) {
            BasicToken rparen = new BasicToken(tokenStream);
            rparen.parse();
            addChild(rparen);
        } else {
            // error-j
            Error error = new Error("j", beforeToken().getLine());
            AllErrors.errors.add(error);
        }
    }

    private void parsePriExp() {
        PrimaryExp primaryExp = new PrimaryExp(tokenStream);
        primaryExp.parse();
        addChild(primaryExp);
    }

    private void parseUnaryExp() {
        UnaryOp unaryOp = new UnaryOp(tokenStream);
        unaryOp.parse();
        addChild(unaryOp);

        UnaryExp unaryExp = new UnaryExp(tokenStream);
        unaryExp.parse();
        addChild(unaryExp);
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
}
