import java.util.Scanner;

class InputHelper {
    private final Scanner sc;
    public InputHelper(Scanner sc){ this.sc=sc; }

    public int readInt(String prompt){
        while(true){
            System.out.print(prompt);
            String line = sc.nextLine();
            try { return Integer.parseInt(line.trim()); } catch (NumberFormatException e){ System.out.println(ConsoleColors.warn("Enter a valid number.")); }
        }
    }

    public double readDouble(String prompt){
        while(true){
            System.out.print(prompt);
            String line = sc.nextLine();
            try { return Double.parseDouble(line.trim()); } catch (NumberFormatException e){ System.out.println(ConsoleColors.warn("Enter a valid decimal number.")); }
        }
    }

    /**  for fields that must NOT be blank */
    public String readNonEmpty(String prompt){
        while(true){
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if(!s.isBlank()) return s;
            System.out.println(ConsoleColors.warn("Field cannot be empty."));
        }
    }

    /** New: Read a full line (may be blank). Use this when blank is allowed. */
    public String readLine(String prompt){
        System.out.print(prompt);
        return sc.nextLine();
    }
}
