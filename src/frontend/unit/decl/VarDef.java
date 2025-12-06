package frontend.unit.decl;

import frontend.AllErrors;
import frontend.Error;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.exp.ConstExp;
import frontend.unit.exp.Exp;
import frontend.unit.token.BasicToken;
import frontend.unit.value.InitVal;

public class VarDef extends Node {
    private Def def;
    private ConstExp constExp;
    private boolean haveValue = false;
    private InitVal initVal;
    public VarDef(TokenStream tokenStream) {
        super(true, Syntype.VarDef);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        boolean isArray = false;
        BasicToken ident = new BasicToken(tokenStream);
        ident.parse();
        addChild(ident);

        if (getCurToken().getType() == Token.Type.LBRACK) {
            isArray = true;
            int leftLine = getCurToken().getLine();
            BasicToken lbrack = new BasicToken(tokenStream);
            lbrack.parse();
            addChild(lbrack);

            ConstExp constExp = new ConstExp(tokenStream);
            constExp.parse();
            addChild(constExp);
            this.constExp = constExp;

            if (getCurToken().getType().equals(Token.Type.RBRACK)) {
                BasicToken rbrack = new BasicToken(tokenStream);
                rbrack.parse();
                this.children.add(rbrack);
            } else {
                //TODO error-k
                AllErrors.addError("k", leftLine);
            }
        }

        if (getCurToken().getType() == Token.Type.ASSIGN) {
            BasicToken assign = new BasicToken(tokenStream);
            assign.parse();
            addChild(assign);
            haveValue = true;

            InitVal initVal = new InitVal(tokenStream);
            initVal.parse();
            addChild(initVal);
            this.initVal = initVal;
        }
        if (isArray) {
            def = new Def(ident.getName(), constExp);
        } else {
            def = new Def(ident.getName(), null);
        }
        def.setLine(ident.getLine());
        if (haveValue) {
            def.setHaveValue();
            for (Exp exp : initVal.getExps()) {
                def.addVarVal(exp);
            }
        }
    }

    public Def getDef() {
        return def;
    }
}
