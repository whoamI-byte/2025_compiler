package frontend.unit.exp;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

import java.io.BufferedWriter;
import java.io.IOException;

public class LAndExp extends Node {
    public LAndExp(TokenStream tokenStream) {
        super(false, Syntype.LAndExp);
        setTokenStream(tokenStream);
    }

    //LAndExp → EqExp | LAndExp '&&' EqExp
    @Override
    public void parse() {
        EqExp eqExp = new EqExp(tokenStream);
        eqExp.parse();
        addChild(eqExp);

        while (getCurToken().getType() == Token.Type.AND) {
            BasicToken andToken = new BasicToken(tokenStream);
            andToken.parse();
            addChild(andToken);

            EqExp eqExp2 = new EqExp(tokenStream);
            eqExp2.parse();
            addChild(eqExp2);
        }
    }

    @Override
    public void print(BufferedWriter writer) throws IOException {
        String str = '<' + syntype.name() + '>';
        for (Node child : children) {
            child.print(writer);
            if (child instanceof EqExp) {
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
