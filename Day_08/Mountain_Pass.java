import java.io.File;
import java.util.Scanner;

public class Mountain_Pass {

    public static long triangular(long n) {
        long a = n;
        long b = n + 1;

        if   (a % 2 == 0)   a /= 2;
        else                b /= 2;

        return a * b;
    }

    public static boolean triangularGreaterThan(long n, long x) {
        long a = n;
        long b = n + 1;

        if   (a % 2 == 0)   a /= 2;
        else                b /= 2;

        return a > x / b;
    }

    public static char getChar(String seed, long p){
        long S = seed.length();

        while (p >= S) {
            long x = p - S;
            long low    = 1;
            long high   = 4294967296L;

            while (low < high) {
                long mid = low + (high - low) / 2;
                if (triangularGreaterThan(mid, x)) high = mid;
                else                               low  = mid + 1;
            }

            long n = low;
            long r = x - triangular(n - 1);
            p      = 2 * n - (2 + r);
        }
        return seed.charAt((int)p);
    }


    public static String getPassword(String seed, long PasswordStart, long PasswordLength){
        StringBuilder ans = new StringBuilder((int)PasswordLength);
        for (long i = 0; i < PasswordLength; i++){
            ans.append(getChar(seed, PasswordStart - 1 + i));
        }
        return ans.toString();
    }



    public static void main(String[] args) throws Exception{
        Scanner scanner = new Scanner(new File("input.txt"));

        String seed         = scanner.nextLine();
        long PasswordStart   = Long.parseLong(scanner.nextLine());
        long PasswordLength  = Long.parseLong(scanner.nextLine());
        scanner.close();

        System.out.println("seed : " + seed);
        System.out.println("PasswordStart : " + PasswordStart);
        System.out.println("PasswordLength : " + PasswordLength);

        System.out.println("\nPassword is : " + getPassword(seed, PasswordStart, PasswordLength));
        PasswordStart += 100000000000000L;
        System.out.println("\nPassword is : " + getPassword(seed, PasswordStart, PasswordLength));
    }
}
