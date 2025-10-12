package frontend.unit.exp;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.GregorianCalendar;

public class RelExp extends Node {
    public RelExp(TokenStream tokenStream) {
        super(false, Syntype.RelExp);
        setTokenStream(tokenStream);
    }

    //RelExp → AddExp | RelExp ('<' | '>' | '<=' | '>=') AddExp
    @Override
    public void parse() {
        AddExp addExp = new AddExp(tokenStream);
        addExp.parse();
        addChild(addExp);

        while (isOp()) {
            BasicToken op = new BasicToken(tokenStream);
            op.parse();
            addChild(op);

            AddExp addExp2 = new AddExp(tokenStream);
            addExp2.parse();
            addChild(addExp2);
        }
    }

    private boolean isOp() {
        return getCurToken().getType() == Token.Type.LSS ||
                getCurToken().getType() == Token.Type.LEQ ||
                getCurToken().getType() == Token.Type.GRE ||
                getCurToken().getType() == Token.Type.GEQ;
    }

    @Override
    public void print(BufferedWriter writer) throws IOException {
        String str = '<' + syntype.name() + '>';
        for (Node child : children) {
            child.print(writer);
            if (child instanceof AddExp) {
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
