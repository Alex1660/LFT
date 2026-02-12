import java.io.*;

public class Parser2 {
    private Lexer lex;
    private BufferedReader pbr;
    private Token look;

    public Parser2(Lexer l, BufferedReader br) {
        lex = l;
        pbr = br;
        move();
    }

    void move() {
        look = lex.lexical_scan(pbr);
        System.out.println("token = " + look);
    }

    void error(String s) {
	throw new Error("near line " + lex.line + ": " + s);
    }

    void match(int t) {
        if (look.tag == t) {
            if (look.tag != Tag.EOF) move();
        } else error("syntax error");
    }

    public void prog() {
        statlist();
        match(Tag.EOF);
    }

    private void statlist() {
        stat();
        statlistp();
    }

    private void statlistp() {
        switch (look.tag) {
            case ';':
                match(';');
                stat();
                statlistp();
                break;
            case Tag.EOF:
            case '}':
                break;
                
            default:
                error("statlistp");
        }
    }

    private void stat() {
        switch (look.tag) {
            case Tag.ASSIGN:
                match(Tag.ASSIGN);
                assignlist();
                break;

            case Tag.PRINT:
                match(Tag.PRINT);
                match('(');
                exprlist();
                match(')');
                break;

            case Tag.READ:
                match(Tag.READ);
                match('(');
                idlist();
                match(')');
                break;

            case Tag.FOR:
                match(Tag.FOR);
                match('(');
                forvar();
                match(')');
                match(Tag.DO);
                stat();
                break;

            case Tag.IF:
                match(Tag.IF);
                match('(');
                bexpr();
                match(')');
                stat();
                ifvar();
                break;

            case '{':
                match('{');
                statlist();
                match('}');
                break;

            default:
                error("stat");
        }
    }

    // per le diverse variazioni di for
    private void forvar() {
        switch (look.tag) {
            case Tag.ID:
                match(Tag.ID);
                match(Tag.INIT); // :=
                expr();
                match(';');
                bexpr();
                break;

            case Tag.RELOP:
                bexpr();
                break;

            default:
                error("forvar");
        }
    }

    // ifp ::= else stat end | end
    private void ifvar() {
        switch (look.tag) {
            case Tag.ELSE:
                match(Tag.ELSE);
                stat();
                match(Tag.END);
                break;

            case Tag.END:
                match(Tag.END);
                break;

            default:
                error("ifvar");
        }
    }

    private void assignlist() {
        match('[');
        expr();
        match(Tag.TO);
        idlist();
        match(']');
        assignlistp();
    }

    private void assignlistp() {
        switch (look.tag) {
            case '[':
                match('[');
                expr();
                match(Tag.TO);
                idlist();
                match(']');
                assignlistp();
                break;

            case ';':
            case Tag.EOF:
            case '}':
            case Tag.ELSE:
            case Tag.END:
            case ')':
                break;

            default:
                error("assignlistp");
        }
    }

    private void idlist() {
        match(Tag.ID);
        idlistp();
    }

    private void idlistp() {
        switch (look.tag) {
            case ',':
                match(',');
                match(Tag.ID);
                idlistp();
                break;

            case ']':
            case ')':
                break;

            default:
                error("idlistp");
        }
    }

    private void bexpr() {
        match(Tag.RELOP);
        expr();
        expr();
    }

    private void expr() {
        switch (look.tag) {
            case '+':
                match('+');
                match('(');
                exprlist();
                match(')');
                break;

            case '*':
                match('*');
                match('(');
                exprlist();
                match(')');
                break;

            case '-':
                match('-');
                expr();
                expr();
                break;

            case '/':
                match('/');
                expr();
                expr();
                break;

            case Tag.NUM:
                match(Tag.NUM);
                break;

            case Tag.ID:
                match(Tag.ID);
                break;

            default:
                error("expr");
        }
    }

    private void exprlist() {
        expr();
        exprlistp();
    }

    private void exprlistp() {
        switch (look.tag) {
            case ',':
                match(',');
                expr();
                exprlistp();
                break;

            case ')':
            case ']':
                break;

            default:
                error("exprlistp");
        }
    }

    public static void main(String[] args) {
        Lexer lex = new Lexer();
        String path = args.length > 0 ? args[0] : "...path...";

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            Parser2 parser = new Parser2(lex, br);
            parser.prog();
            System.out.println("Input OK");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
