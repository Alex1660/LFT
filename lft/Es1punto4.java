/* segno o no -> numero/i oppure .numero/i -> e(esp base 10) -> da segno o no -> numero/i oppure .numero/i (non posso iniziare con e) */
/* q0(inizio) --- qS(segno) --- qN(numero) --- qP(.) --- qPN(decimali) --- qE(esp) --- qES(segno dopo esp) --- qEN(numero dopo esp) --- qEP(. dopo esp) --- qEPN(decimali dopo esp)*/
public class Es1punto4 {

    public static boolean scan(String s) {
        int state = 0;
        int i = 0;
        
        while (state >= 0 && i < s.length()) {
            char ch = s.charAt(i++);

            switch (state) {

                case 0: // inizio: segno, numero oppure .
                    if (ch == '+' || ch == '-')
                        state = 1;
                    else if (Character.isDigit(ch))
                        state = 2;
                    else if (ch == '.')
                        state = 3;
                    else
                        state = -1;
                    break;

                case 1: // segno
                    if (Character.isDigit(ch))
                        state = 2;
                    else if (ch == '.')
                        state = 3;
                    else
                        state = -1;
                    break;

                case 2: // numero
                    if (Character.isDigit(ch))
                        state = 2;
                    else if (ch == '.')
                        state = 3;
                    else if (ch == 'e')
                        state = 5;
                    else
                        state = -1;
                    break;

                case 3: // punto
                    if (Character.isDigit(ch))
                        state = 4;
                    else
                        state = -1;
                    break;

                case 4: // decimali
                    if (Character.isDigit(ch))
                        state = 4;
                    else if (ch == 'e')
                        state = 5;
                    else
                        state = -1;
                    break;

                case 5: // esp
                    if (ch == '+' || ch == '-')
                        state = 6;
                    else if (Character.isDigit(ch))
                        state = 7;
                    else if (ch == '.')
                        state = 8;
                    else
                        state = -1;
                    break;

                case 6: // segno dopo esp
                    if (Character.isDigit(ch))
                        state = 7;
                    else if (ch == '.')
                        state = 8;
                    else
                        state = -1;
                    break;

                case 7: // numero dopo esp
                    if (Character.isDigit(ch))
                        state = 7;
                    else if (ch == '.')
                        state = 9;
                    else
                        state = -1;
                    break;

                case 8: // punto dopo esp
                    if (Character.isDigit(ch))
                        state = 9;
                    else
                        state = -1;
                    break;

                case 9: // decimali esp
                    if (Character.isDigit(ch))
                        state = 9;
                    else
                        state = -1;
                    break;
            }
        }

        return state == 2 || state == 4 || state == 7 || state == 9;
    }

    public static void main(String[] args) {
        String[] tests = {"123","123.5",".567","+7.5","-.7","67e10","1e-2","-.7e2","1e2.3",".","e2","123.","+e6","1.2.3","4e5e6","++3"};

        for (String s : tests) {
            System.out.println(s + " -> " + (scan(s) ? "OK" : "NOPE"));
        }
    }
}