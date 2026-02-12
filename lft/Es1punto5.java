/* q0(inizio) --- q1(/e*) --- q2(stringa) --- q3(*e/) */

public class Es1punto5 {

    public static boolean scan(String s) {
        int state = 0;
        int i = 0;

        while (state >= 0 && i < s.length()) {
            char ch = s.charAt(i++);

            switch (state) {

                case 0: // inizio
                    if (ch == '/')
                        state = 1;
                    else
                        state = -1;
                    break;

                case 1: // letto /
                    if (ch == '*') // se * va bene
                        state = 2;
                    else
                        state = -1;
                    break;

                case 2: 
                    if (ch == '*') //possibile fine della stringa
                        state = 3;
                    else if (ch == '/' || ch == 'a')
                        state = 2;
                    else
                        state = -1;
                    break;

                case 3: // possibile fine
                    if (ch == '/') // se / finisco la stringa
                        state = 4; 
                    else if (ch == '*') // possibile fine 
                        state = 3;
                    else if (ch == 'a')
                        state = 2;
                    else
                        state = -1;
                    break;

                case 4:
                    state = -1;
                    break;
            }
        }

        return state == 4;
    }

    public static void main(String[] args) {
        String[] tests = {"/****/","/*a*a*/","/*a/**/","/**a///a/a**/","/**/","/*/*/","/*/","/**/***/"};

        for (String s : tests) {
            System.out.println(s + " -> " + (scan(s) ? "OK" : "NOPE"));
        }
    }
}