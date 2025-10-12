package frontend.unit.exp;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

import java.io.BufferedWriter;
import java.io.IOException;

public class EqExp extends Node {
    public EqExp(TokenStream tokenStream) {
        super(false, Syntype.EqExp);
        setTokenStream(tokenStream);
    }

    //EqExp → RelExp | EqExp ('==' | '!=') RelExp
    @Override
    public void parse() {
        RelExp relExp = new RelExp(tokenStream);
        relExp.parse();
        addChild(relExp);

        while (isOp()) {
            BasicToken token = new BasicToken(tokenStream);
            token.parse();
            addChild(token);

            RelExp relExp2 = new RelExp(tokenStream);
            relExp2.parse();
            addChild(relExp2);
        }
    }

    private boolean isOp() {
        return getCurToken().getType() == Token.Type.EQL ||
                getCurToken().getType() == Token.Type.NEQ;
    }

    @Override
    public void print(BufferedWriter writer) throws IOException {
        String str = '<' + syntype.name() + '>';
        for (Node child : children) {
            child.print(writer);
            if (child instanceof RelExp) {
                writer.write(str);
                writer.newLine();
            }
        }
        if (!needPrint) {
            return;
        }
        writer.write(str);
        writer.newLine();
    }
}
