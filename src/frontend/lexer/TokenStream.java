package frontend.lexer;

import java.util.ArrayList;
import java.util.Stack;

public class TokenStream {
    private ArrayList<Token> tokens;
    private int index;
    private Stack<Integer> backStack;

    public TokenStream(ArrayList<Token> tokens) {
        this.tokens = tokens;
        backStack = new Stack<>();
        index = 0;
    }

    public void next() {
        index++;
    }

    public Token readAfter(int step) {
        if (index + step >= tokens.size()) {
            return null;
        }
        return tokens.get(index + step);
    }

    public Token peek() {
        if (index >= tokens.size()) {
            return null;
        }
        return tokens.get(index);
    }

    public void setBackPosition() {
        backStack.push(index);
    }

    public void goBack() {
        if (backStack.empty()) {
            return;
        }
        this.index = backStack.pop();
    }

    public Token beforeToken() {
        if (index == 0) {
            return null;
        }
        return tokens.get(index - 1);
    }
}
