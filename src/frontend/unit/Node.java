package frontend.unit;

import frontend.lexer.Token;
import frontend.lexer.TokenStream;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.ArrayList;

public class Node {
        protected boolean needPrint;
        protected Syntype syntype;
        protected ArrayList<Node> children = new ArrayList<>();
        protected TokenStream tokenStream;
        protected int line;


        public Node(boolean needPrint, Syntype syntype) {
            this.needPrint = needPrint;
            this.syntype = syntype;
        }

        public void parse() {

        }

    public void print(BufferedWriter writer) throws IOException {
        for (Node child : children) {
            child.print(writer);
        }
        if (!needPrint) {
            return;
        }
        String str = '<' + syntype.name() + '>';
        writer.write(str);
        writer.newLine();
    }

        public void setTokenStream(TokenStream tokenStream) {
            this.tokenStream = tokenStream;
        }

        public void addChild(Node child) {
            children.add(child);
        }

        public void setBackPosition() {
            tokenStream.setBackPosition();
        }

        public void goBack() {
            tokenStream.goBack();
        }

        public Token getCurToken() {
            return tokenStream.peek();
        }

        public void nextToken() {
            tokenStream.next();
        }

        public Token readAfter(int step) {
            return tokenStream.readAfter(step);
        }

        public Token beforeToken() {
            return tokenStream.beforeToken();
        }
}
