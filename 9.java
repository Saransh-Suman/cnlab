import java.math.BigInteger;
import java.security.SecureRandom;

public class DiffieHellman {
    static BigInteger power(BigInteger base, BigInteger exp, BigInteger mod) {
        return base.modPow(exp, mod);
    }

    public static void main(String[] args) {
        SecureRandom random = new SecureRandom();

        BigInteger p = BigInteger.valueOf(23);
        BigInteger g = BigInteger.valueOf(5);

        System.out.println("Public parameters: p = " + p + ", g = " + g);

        BigInteger a = new BigInteger(p.bitLength(), random)
            .mod(p.subtract(BigInteger.ONE)).add(BigInteger.ONE);

        BigInteger b = new BigInteger(p.bitLength(), random)
            .mod(p.subtract(BigInteger.ONE)).add(BigInteger.ONE);

        BigInteger A = power(g, a, p);
        BigInteger B = power(g, b, p);

        System.out.println("Alice's public key: " + A);
        System.out.println("Bob's public key: " + B);

        BigInteger secretAlice = power(B, a, p);
        BigInteger secretBob = power(A, b, p);

        System.out.println("Alice's shared secret: " + secretAlice);
        System.out.println("Bob's shared secret: " + secretBob);

        if (secretAlice.equals(secretBob))
            System.out.println("SUCCESS: Shared keys match.");
        else
            System.out.println("ERROR: Key exchange failed.");
    }
}
