import java.io.*;

public class Translator {
    private Lexer lex;
    private BufferedReader pbr;
    private Token look;
    
    SymbolTable st = new SymbolTable();
    CodeGenerator code = new CodeGenerator();
    int count=0;

    public Translator(Lexer l, BufferedReader br) {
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

    public void prog() { // prog ::= statlist EOF
        int lnext_prog = code.newLabel();
        statlist(lnext_prog);
        code.emitLabel(lnext_prog);
        match(Tag.EOF);
        try {
        	code.toJasmin();
        }
        catch(java.io.IOException e) {
        	System.out.println("IO error\n");
        };
    }
    //statlist ::= stat statlistp
    public void statlist(int lnext) { //lnext = etichetta di dove andare dopo
        stat(lnext);
        statlistp(lnext);
    }

    private void statlistp(int lnext) { //statlistp == ; stat statlistp | epsilon
        switch(look.tag) {
            case ';':
                match(';');
                stat(lnext);
                statlistp(lnext);
                break;
            case Tag.EOF:
            case '}':
                break;
            default:
                break;
        }
    }

    public void stat(int lnext) {
        switch(look.tag) {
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
	            idlist(0);
                match(')');
                break;

            case Tag.FOR:{
                match(Tag.FOR);
                match('(');

                int lstart = code.newLabel(); // controllo condizione
                int ltrue  = code.newLabel(); 
                // false = lnext

                if (look.tag == Tag.ID) { // for ( ID := expr ; bexpr ) do stat
                    int id_addr = st.lookupAddress(((Word)look).lexeme);
                    if (id_addr == -1) {
                        id_addr = count;
                        st.insert(((Word)look).lexeme, count++);
                    }
                    match(Tag.ID);
                    match(Tag.INIT);   // :=
                    expr();
                    code.emit(OpCode.istore, id_addr);
                    match(';');

                    code.emitLabel(lstart);
                    bexpr(ltrue, lnext);
                    match(')');
                    match(Tag.DO);
                    code.emitLabel(ltrue);
                    stat(lstart);
                    code.emit(OpCode.GOto, lstart);
                } else {
                    // for ( bexpr ) do stat
                    code.emitLabel(lstart);
                    bexpr(ltrue, lnext);
                    match(')');
                    match(Tag.DO);
                    code.emitLabel(ltrue);
                    stat(lstart);
                    code.emit(OpCode.GOto, lstart);
                }
                break;
            }

            case Tag.IF: {
                match(Tag.IF);
                match('(');

                int ltrue  = code.newLabel(); // if == true
                int lfalse = code.newLabel();
                // lnext if finito

                bexpr(ltrue, lfalse);
                match(')');

                code.emitLabel(ltrue);
                stat(lnext);

                if (look.tag == Tag.ELSE) {
                    int salto = code.newLabel();
                    code.emit(OpCode.GOto, salto);
                    code.emitLabel(lfalse);
                    match(Tag.ELSE);
                    stat(lnext);
                    match(Tag.END);
                    code.emitLabel(salto);
                } else {
                    match(Tag.END);
                    code.emitLabel(lfalse);
                }
                break;
            }

            case '{':
                match('{');
                statlist(lnext);
                match('}');
                break;

                default:
                error("stat");
            }
        }

    private void idlist(int n) { // idlist ::= ID idlistp
        switch(look.tag) {
	    case Tag.ID:
        	int id_addr = st.lookupAddress(((Word)look).lexeme);
                if (id_addr==-1) {
                    id_addr = count;
                    st.insert(((Word)look).lexeme,count++);
                }
                match(Tag.ID);
            if (n == 0) { // READ
                code.emit(OpCode.invokestatic, 2); // read()I (operand != 1)
                code.emit(OpCode.istore, id_addr);
            } else { // ASSIGN: valore già in stack
                if (look.tag == ',') code.emit(OpCode.dup);
                code.emit(OpCode.istore, id_addr);
            }
            idlistp(n);
            break;

        default:
            error("idlist");
        }
    }
    private void idlistp(int mode) { // idlistp ::= , ID idlistp | epsilon
        switch(look.tag) {
            case ',':
                match(',');
                idlist(mode);
                break;
            default:
                break;
        }
    }

    private void assignlist() { // assignlist ::= [ expr to idlist ] assignlistp
    match('[');
    expr();
    match(Tag.TO);
    idlist(1);
    match(']');
    assignlistp();
}

    private void assignlistp() { // assignlistp ::= [ expr to idlist ] assignlistp | epsilon
        switch(look.tag) {
        case '[':
            match('[');
            expr();
            match(Tag.TO);
            idlist(1);
            match(']');
            assignlistp();
            break;
        default:
            break;
        }
    }

    private void expr( /* completare */ ) {
        switch(look.tag) {
            case '+':
                match('+');
                match('(');
                expr();
                exprlistp_add();
                match(')');
                break;

            case '*':
                match('*');
                match('(');
                expr();
                exprlistp_mul();
                match(')');
                break;

            case '-':
                match('-');
                expr();
                expr();
                code.emit(OpCode.isub);
                break;

            case '/':
                match('/');
                expr();
                expr();
                code.emit(OpCode.idiv);
                break;

            case Tag.NUM:
                code.emit(OpCode.ldc, ((NumberTok)look).value);
                match(Tag.NUM);
                break;

            case Tag.ID: {
                int addr = st.lookupAddress(((Word)look).lexeme);
                if (addr == -1) error("undefined id");
                code.emit(OpCode.iload, addr);
                match(Tag.ID);
                }
                break;

            default:
                error("expr");
        }
    }
    private void exprlist() {
        expr();
        code.emit(OpCode.invokestatic, 1); // print
        exprlistp_print();
    }

    private void exprlistp_print() {
    switch(look.tag) {
        case ',':
            match(',');
            expr();
            code.emit(OpCode.invokestatic, 1);
            exprlistp_print();
            break;
        default:
            break;
        }
    }
    private void exprlistp_add() {
        switch(look.tag) {
        case ',':
            match(',');
            expr();
            code.emit(OpCode.iadd);
            exprlistp_add();
            break;
        default:
            break;
        }
    }

    private void exprlistp_mul() {
        switch(look.tag) {
        case ',':
            match(',');
            expr();
            code.emit(OpCode.imul);
            exprlistp_mul();
            break;
        default:
            break;
        }
    }
    private void bexpr(int ltrue, int lfalse) {
        if (look.tag != Tag.RELOP) error("bexpr");
        String op = ((Word)look).lexeme;
        match(Tag.RELOP);
        expr();
        expr();

        if (op.equals("==")) code.emit(OpCode.if_icmpeq, ltrue);
        else if (op.equals("<>")) code.emit(OpCode.if_icmpne, ltrue);
        else if (op.equals("<=")) code.emit(OpCode.if_icmple, ltrue);
        else if (op.equals(">=")) code.emit(OpCode.if_icmpge, ltrue);
        else if (op.equals("<"))  code.emit(OpCode.if_icmplt, ltrue);
        else if (op.equals(">"))  code.emit(OpCode.if_icmpgt, ltrue);
        else error("unknown relop");

        code.emit(OpCode.GOto, lfalse);
    }
}
