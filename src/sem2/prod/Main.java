package sem2.prod;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Random random = new Random();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Введите ограничение на простыпе числа: ");
        int maxPrime = scanner.nextInt();

        ArrayList<Integer> primes = getPrimes(maxPrime);

        long p = primes.get(random.nextInt(primes.size()));
        long q = primes.get(random.nextInt(primes.size()));

        long n = p * q;

        long eurlerFunc = (p - 1) * (q - 1);

        long e = 0;

        for (long i = 2; i < eurlerFunc; i++) {
            if (extendedGcd(eurlerFunc, i).gcd() == 1) {
                e = i;
                break;
            }
        }

        long d = extendedGcd(eurlerFunc, e).b();

        RsaPublicKey publicKey = new RsaPublicKey(e, n);
        RsaPrivateKey privateKey = new RsaPrivateKey(d, n);

        System.out.println(publicKey);
        System.out.println(privateKey);

        long m = scanner.nextInt();

        long encrypted = publicKey.encrypt(m);
        System.out.println("Зашифрованное сообщение: " + encrypted);
        System.out.println("Расшифрованное сообщение: " + privateKey.decrypt(encrypted));
    }

    private static long prod(long a, long b, long m) {
        return ((a * b) % m + m) % m;
    }

    private record RsaPrivateKey(long d, long n) {
        public long decrypt(long c) {
            long result = 1;

            for (long i = 0; i < d; i++) {
                result = prod(result, c, n);
            }

            return result;
        }
    }

    private record RsaPublicKey(long e, long n) {
        public long encrypt(long m) {
            long result = 1;

            for (long i = 0; i < e; i++) {
                result = prod(result, m, n);
            }

            return result;
        }
    }

    private record GcdResult(long gcd, long a, long b) {

    }

    private static GcdResult extendedGcd(long n, long m) {
        if (n < m) {
            long t = m;

            m = n;
            n = t;
        }

        if (m == 0) {
            return new GcdResult(n, 1, 0);
        }

        GcdResult gcdResult = extendedGcd(m, n % m);

        long b = gcdResult.a() - (n / m) * gcdResult.b();
        long a = gcdResult.b();

        return new GcdResult(gcdResult.gcd(), a, b);
    }

    private static ArrayList<Integer> getPrimes(int n) {
        boolean[] notPrimes = new boolean[n];
        ArrayList<Integer> primes = new ArrayList<Integer>();

        for (int i = 2; i < n; i++) {
            if (!notPrimes[i]) {
                primes.add(i);

                for (int k = i; k < n; k++) {
                    if (i * k < n) {
                        notPrimes[i * k] = true;
                    }
                }
            }
        }

        return primes;
    }
}
