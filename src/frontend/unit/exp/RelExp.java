package frontend.unit.exp;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;
import frontend.unit.Node;
import frontend.unit.Syntype;
import frontend.unit.token.BasicToken;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.GregorianCalendar;

public class RelExp extends Node {
    private ArrayList<BasicToken> ops = new ArrayList<>();
    private ArrayList<AddExp>  addExps = new ArrayList<>();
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
        addExps.add(addExp);

        while (isOp()) {
            BasicToken op = new BasicToken(tokenStream);
            op.parse();
            addChild(op);
            ops.add(op);

            AddExp addExp2 = new AddExp(tokenStream);
            addExp2.parse();
            addChild(addExp2);
            addExps.add(addExp2);
        }
    }

    public ArrayList<Token.Type> getOps() {
        ArrayList<Token.Type> result = new ArrayList<>();
        for (BasicToken op : ops) {
            result.add(op.getType());
        }
        return result;
    }

    public ArrayList<AddExp> getAddExps() {
        return addExps;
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
