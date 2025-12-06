package frontend.unit.decl;

import frontend.AllErrors;
import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.exp.ConstExp;
import frontend.unit.token.BasicToken;
import frontend.unit.value.ConstInitVal;

public class ConstDef extends Node {
    private Def def;
    private ConstExp size = null;
    public ConstDef(TokenStream tokenStream) {
        super(true, Syntype.ConstDef);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        //ident
        BasicToken ident = new BasicToken(tokenStream);
        ident.parse();
        this.children.add(ident);

        boolean isArray = false;

        if (getCurToken().getType().equals(Token.Type.LBRACK)) {
            isArray = true;
            int nowLine = getCurToken().getLine();
            BasicToken lbrack = new BasicToken(tokenStream);
            lbrack.parse();
            this.children.add(lbrack);

            //TODO实际数量在这里处理(中间代码时需要更改)
            ConstExp constExp = new ConstExp(tokenStream);
            constExp.parse();
            this.children.add(constExp);
            this.size = constExp;

            if (getCurToken().getType().equals(Token.Type.RBRACK)) {
                BasicToken rbrack = new BasicToken(tokenStream);
                rbrack.parse();
                this.children.add(rbrack);
            } else {
                //TODO error-k
                AllErrors.addError("k", nowLine);
            }
        }

        BasicToken assign = new BasicToken(tokenStream);
        assign.parse();
        this.children.add(assign);

        ConstInitVal constInitVal = new ConstInitVal(tokenStream);
        constInitVal.parse();
        this.children.add(constInitVal);

        def = new Def(ident.getName(), size);
        def.setLine(ident.getLine());
        for (ConstExp constExp : constInitVal.getValues()) {
            def.addValue(constExp);
        }
    }

    public Def getDef() {
        return def;
    }
}
