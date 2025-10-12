package frontend.unit.exp;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

import java.io.BufferedWriter;
import java.io.IOException;

public class AddExp extends Node {
    public AddExp(TokenStream tokenStream) {
        super(false, Syntype.AddExp);
        setTokenStream(tokenStream);
    }

    //改写文法为  AddExp → MulExp { ('+' | '-') MulExp }
    @Override
    public void parse() {
        MulExp mulExp = new MulExp(tokenStream);
        mulExp.parse();
        addChild(mulExp);

        while (isOp()) {
            BasicToken op = new BasicToken(tokenStream);
            op.parse();
            addChild(op);

            MulExp mulExp2 = new MulExp(tokenStream);
            mulExp2.parse();
            addChild(mulExp2);
        }
    }

    private boolean isOp() {
        return getCurToken().getType() == Token.Type.PLUS ||
                getCurToken().getType() == Token.Type.MINU;
    }

    @Override
    public void print(BufferedWriter writer) throws IOException {
        String str = '<' + syntype.name() + '>';
        for (Node child : children) {
            child.print(writer);
            if (child instanceof MulExp) {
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
