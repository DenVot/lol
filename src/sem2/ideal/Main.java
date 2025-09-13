package sem2.ideal;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        var random = new Random();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Введите ограничение на простое число:");
        int maxPrimes = scanner.nextInt();

        if (maxPrimes < 2) {
            System.out.println("Неверное ограничение на максимальный размер простого числа");
            return;
        }

        ArrayList<Integer> primes = calcPrimes(maxPrimes);
        long p = primes.get(random.nextInt(primes.size()));
        long q = primes.get(random.nextInt(primes.size()));

        long eulerFunc = (p - 1) * (q - 1);

        System.out.println("Значение функции Эйлера: " + eulerFunc);

        long exponent = 0;

        for (long eCandidate = 2; eCandidate < eulerFunc; eCandidate++) {
            if (extendedGcd(eCandidate, eulerFunc).gcd() == 1) {
                exponent = eCandidate;
                break;
            }
        }

        System.out.println("Экспонента: " + exponent);

        long reverseExponent = findReverseZm(exponent, eulerFunc);

        var openRsaKey = new RsaPublicKey(exponent, p * q);
        var privateRsaKey = new RsaPrivateKey(reverseExponent, p * q);

        System.out.println("Открытый ключ: " + openRsaKey);
        System.out.println("Закрытый ключ: " + privateRsaKey);

        System.out.println("Введите данные:");

        long data = scanner.nextLong();

        long encrypted = openRsaKey.encrypt(data);
        System.out.println("Шифрованные данные: " + encrypted);
        System.out.println("Дешифрованные данные: " + privateRsaKey.decrypt(encrypted));
    }

    private static ArrayList<Integer> calcPrimes(int to) {
        boolean[] notPrimes = new boolean[to];
        ArrayList<Integer> primes = new ArrayList<>();
        notPrimes[0] = true;
        notPrimes[1] = true;

        for (int i = 2; i < to; i++) {
            if (!notPrimes[i]) {
                primes.add(i);
                for (int j = i * i; j < to; j += i) {
                    notPrimes[j] = true;
                }
            }
        }

        return primes;
    }

    private static GcdResult extendedGcd(long n, long m) {
        if (n < m) {
            long temp = n;
            n = m;
            m = temp;
        }

        if (m == 0) {
            return new GcdResult(n, 1, 0);
        }

        GcdResult result = extendedGcd(m, n % m);

        long y = result.a() - (n / m) * result.b();
        long x = result.b();

        return new GcdResult(result.gcd(), x, y);
    }

    private static long findReverseZm(long n, long m) {
        if (n >= m) {
            throw new RuntimeException("n is not in Z_m!");
        }

        GcdResult result = extendedGcd(m, n);

        return (result.b() + m) % m;
    }

    public static long powInZm(long a, long b, long m) {
        long result = 1;
        for (long i = 0; i < b; i++) {
            result = prodInZm(result, a, m);
        }

        return result;
    }

    public static long prodInZm(long a, long b, long m) {
        return ((a * b) % m + m) % m;
    }

    record GcdResult(long gcd, long a, long b) {}

    record RsaPublicKey(long exp, long n) {
        public long encrypt(long data) {
            return powInZm(data, exp, n);
        }
    }

    record RsaPrivateKey(long revExp, long n) {
        public long decrypt(long data) {
            return powInZm(data, revExp, n);
        }
    }
}


