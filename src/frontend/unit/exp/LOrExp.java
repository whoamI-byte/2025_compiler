package frontend.unit.exp;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.ArrayList;

public class LOrExp extends Node {
    private ArrayList<LAndExp> andExps = new ArrayList<>();
    public LOrExp(TokenStream tokenStream) {
        super(false, Syntype.LOrExp);
        setTokenStream(tokenStream);
    }

    //LOrExp → LAndExp | LOrExp '||' LAndExp
    @Override
    public void parse() {
        LAndExp lAndExp = new LAndExp(tokenStream);
        lAndExp.parse();
        addChild(lAndExp);
        andExps.add(lAndExp);

        while (getCurToken().getType() == Token.Type.OR) {
            BasicToken orToken = new BasicToken(tokenStream);
            orToken.parse();
            addChild(orToken);

            LAndExp lAndExp2 = new LAndExp(tokenStream);
            lAndExp2.parse();
            addChild(lAndExp2);
            andExps.add(lAndExp2);
        }
    }

    @Override
    public void print(BufferedWriter writer) throws IOException {
        String str = '<' + syntype.name() + '>';
        for (Node child : children) {
            child.print(writer);
            if (child instanceof LAndExp) {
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

    public  ArrayList<LAndExp> getAndExps() {
        return andExps;
    }
}
