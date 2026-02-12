import java.io.*; 

public class Valutatore {
    private Lexer lex;
    private BufferedReader pbr;
    private Token look;

    public Valutatore(Lexer l, BufferedReader br) { 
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

    public void start() { 
	    int expr_val;
    	expr_val = expr();
	    match(Tag.EOF);
        System.out.println(expr_val);
    }

    private int expr() { 
	    int term_val, exprp_val;
    	term_val = term();
	    exprp_val = exprp(term_val);
	    return exprp_val;
    }

    private int exprp(int exprp_i) {
	int term_val, exprp_val;
	switch (look.tag) {
	    case '+':
            match('+');
            term_val = term();
            exprp_val = exprp(exprp_i + term_val);
            break;
        case '-':
            match('-');
            term_val = term();
            exprp_val = exprp(exprp_i - term_val);
            break;
        case ')':
        case Tag.EOF:
            exprp_val = exprp_i; // epsilon
            break;
        default:
            error("in exprp");
            exprp_val = 0; // irraggiungibile, serve per compilare
        }
        return exprp_val;
	}

    private int term() { 
	    int fact_val, termp_val;
        fact_val = fact();
        termp_val = termp(fact_val);
        return termp_val;
    }
    
    private int termp(int termp_i) { 
	    int fact_val, termp_val;

        switch (look.tag) {
            case '*':
                match('*');
                fact_val = fact();
                termp_val = termp(termp_i * fact_val);
                break;
            case '/':
                match('/');
                fact_val = fact();
                termp_val = termp(termp_i / fact_val); // divisione intera
                break;
            case '+':
            case '-':
            case ')':
            case Tag.EOF:
                termp_val = termp_i; // epsilon
                break;
            default:
                error("in termp");
                termp_val = 0;
        }
        return termp_val;
    }
    
    private int fact() { 
	    int fact_val;

        switch (look.tag) {
            case '(':
                match('(');
                fact_val = expr();
                match(')');
                break;
            case Tag.NUM:
                fact_val = ((NumberTok) look).value;
                match(Tag.NUM);
                break;
            default:
                error("in fact");
                fact_val = 0;
        }

        return fact_val;
    }

    public static void main(String[] args) {
        Lexer lex = new Lexer();
        if (args.length == 0) {
            System.err.println("Uso: java Valutatore <file>");
            return;
        }
        try {
            BufferedReader br = new BufferedReader(new FileReader(args[0]));
            Valutatore valutatore = new Valutatore(lex, br);
            valutatore.start();
            br.close();
        } catch (IOException e) {e.printStackTrace();}
    }
}
