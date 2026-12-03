import java.util.*;
import java.math.*;
import java.security.SecureRandom;

public class RSA {
    static final SecureRandom random = new SecureRandom();
    static final int BIT_LENGTH = 512;
    static BigInteger p, q, n, phi, e, d;

    public static void main(String[] args) {
        p = BigInteger.probablePrime(BIT_LENGTH, random);
        q = BigInteger.probablePrime(BIT_LENGTH, random);
        n = p.multiply(q);

        phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
        e = BigInteger.valueOf(65537);

        while (!phi.gcd(e).equals(BigInteger.ONE))
            e = e.add(BigInteger.TWO);

        d = e.modInverse(phi);

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter the message: ");
        byte[] message = scanner.nextLine().getBytes();

        BigInteger m = new BigInteger(1, message);

        if (m.compareTo(n) >= 0) {
            System.out.println("Message is too long for this demonstration.");
            scanner.close();
            return;
        }

        BigInteger encrypted = m.modPow(e, n);
        BigInteger decrypted = encrypted.modPow(d, n);

        byte[] result = decrypted.toByteArray();

        if (result.length > 1 && result[0] == 0)
            result = Arrays.copyOfRange(result, 1, result.length);

        System.out.println("Encrypted: " + encrypted);
        System.out.println("Decrypted: " + new String(result));

        scanner.close();
    }
}
