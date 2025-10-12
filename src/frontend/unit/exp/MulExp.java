package frontend.unit.exp;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

import java.io.BufferedWriter;
import java.io.IOException;

public class MulExp extends Node {
    public MulExp(TokenStream tokenStream) {
        super(false, Syntype.MulExp);
        setTokenStream(tokenStream);
    }

    //改写文法为
    // MulExp → UnaryExp { ('*' | '/' | '%') UnaryExp }
    @Override
    public void parse() {
        UnaryExp unaryExp = new UnaryExp(tokenStream);
        unaryExp.parse();
        addChild(unaryExp);

        while (isOp()) {
            BasicToken token = new BasicToken(tokenStream);
            token.parse();
            addChild(token);

            unaryExp = new UnaryExp(tokenStream);
            unaryExp.parse();
            addChild(unaryExp);
        }
    }

    private boolean isOp() {
        return getCurToken().getType() == Token.Type.MULT ||
                getCurToken().getType() == Token.Type.DIV ||
                getCurToken().getType() == Token.Type.MOD;
    }

    @Override
    public void print(BufferedWriter writer) throws IOException {
        String str = '<' + syntype.name() + '>';
        for (Node child : children) {
            child.print(writer);
            if (child instanceof UnaryExp) {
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
