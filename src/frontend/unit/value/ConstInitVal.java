package frontend.unit.value;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.exp.ConstExp;
import frontend.unit.token.BasicToken;

import java.util.ArrayList;

public class ConstInitVal extends Node {
    private ArrayList<ConstExp> values = new ArrayList<>();
    public ConstInitVal(TokenStream tokenStream) {
        super(true, Syntype.ConstInitVal);
        setTokenStream(tokenStream);
    }

    @Override
    public void parse() {
        if (getCurToken().getType().equals(Token.Type.LBRACE)) {
            BasicToken lebace = new BasicToken(tokenStream);
            lebace.parse();
            this.addChild(lebace);

            if (getCurToken().getType().equals(Token.Type.RBRACE)) {
                BasicToken rbrace = new BasicToken(tokenStream);
                rbrace.parse();
                this.addChild(rbrace);
                return;
            }

            ConstExp constExp = new ConstExp(tokenStream);
            constExp.parse();
            addChild(constExp);
            values.add(constExp);

            while (getCurToken().getType().equals(Token.Type.COMMA)) {
                BasicToken comma = new BasicToken(tokenStream);
                comma.parse();
                addChild(comma);

                ConstExp constExp2 = new ConstExp(tokenStream);
                constExp2.parse();
                addChild(constExp2);
                values.add(constExp2);
            }

            BasicToken ribace = new BasicToken(tokenStream);
            ribace.parse();
            addChild(ribace);
        } else {
            ConstExp constExp = new ConstExp(tokenStream);
            constExp.parse();
            addChild(constExp);
            values.add(constExp);
        }
    }

    public ArrayList<ConstExp> getValues() {
        return values;
    }
}
