package bo.uto.mat1102;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;

/** Número racional exacto. */
public final class Fraccion {
    public static final Fraccion CERO = new Fraccion(BigInteger.ZERO, BigInteger.ONE);

    private final BigInteger n, d;

    private Fraccion(BigInteger num, BigInteger den) {
        if (den.signum() == 0) throw new IllegalArgumentException("No se puede dividir entre cero.");
        if (den.signum() < 0) { num = num.negate(); den = den.negate(); }
        BigInteger g = num.gcd(den);
        n = num.divide(g);
        d = den.divide(g);
    }

    public static Fraccion de(long v) { return new Fraccion(BigInteger.valueOf(v), BigInteger.ONE); }

    /** Acepta enteros, decimales (punto o coma) y fracciones como -3/4. */
    public static Fraccion leer(String texto) {
        String s = texto.trim().replace(',', '.');
        String[] partes = s.split("/", -1);
        if (partes.length > 2) throw new NumberFormatException(s);
        Fraccion a = decimalExacto(partes[0]);
        return partes.length == 1 ? a : a.entre(decimalExacto(partes[1]));
    }

    private static Fraccion decimalExacto(String s) {
        if (!s.matches("-?(\\d+(\\.\\d*)?|\\.\\d+)")) throw new NumberFormatException(s);
        BigDecimal b = new BigDecimal(s);
        return new Fraccion(b.unscaledValue(), BigInteger.TEN.pow(b.scale()));
    }

    public Fraccion mas(Fraccion o) { return new Fraccion(n.multiply(o.d).add(o.n.multiply(d)), d.multiply(o.d)); }
    public Fraccion menos(Fraccion o) { return mas(o.negada()); }
    public Fraccion por(Fraccion o) { return new Fraccion(n.multiply(o.n), d.multiply(o.d)); }
    public Fraccion entre(Fraccion o) { return new Fraccion(n.multiply(o.d), d.multiply(o.n)); }
    public Fraccion negada() { return new Fraccion(n.negate(), d); }
    public boolean esCero() { return n.signum() == 0; }
    public boolean esEntero() { return d.equals(BigInteger.ONE); }

    public double valor() {
        return new BigDecimal(n).divide(new BigDecimal(d), MathContext.DECIMAL64).doubleValue();
    }

    @Override
    public String toString() { return esEntero() ? n.toString() : n + "/" + d; }

    public static String decimal(double x) {
        BigDecimal b = BigDecimal.valueOf(x).setScale(4, RoundingMode.HALF_UP);
        return b.signum() == 0 ? "0" : b.stripTrailingZeros().toPlainString();
    }

    /** "3/2 ≈ 1.5", o solo el número si es entero. */
    public String completo() { return esEntero() ? toString() : this + " ≈ " + decimal(valor()); }

    /** Raíz cuadrada exacta y simplificada de un número no negativo, p. ej. 3√2/5. */
    public String raiz() {
        if (esCero()) return "0";
        BigInteger dentro = n.multiply(d), fuera = BigInteger.ONE;
        BigInteger r = entera(dentro);
        if (r.multiply(r).equals(dentro)) {
            fuera = r;
            dentro = BigInteger.ONE;
        } else {
            for (long k = 2; k <= 100000; k++) {
                BigInteger c = BigInteger.valueOf(k * k);
                if (c.compareTo(dentro) > 0) break;
                while (dentro.mod(c).signum() == 0) {
                    dentro = dentro.divide(c);
                    fuera = fuera.multiply(BigInteger.valueOf(k));
                }
            }
        }
        BigInteger g = fuera.gcd(d);
        fuera = fuera.divide(g);
        BigInteger den = d.divide(g);
        String s = dentro.equals(BigInteger.ONE) ? fuera.toString()
                : (fuera.equals(BigInteger.ONE) ? "" : fuera.toString()) + "√" + dentro;
        return den.equals(BigInteger.ONE) ? s : s + "/" + den;
    }

    public String raizCompleta() {
        String s = raiz();
        return s.matches("\\d+") ? s : s + " ≈ " + decimal(Math.sqrt(valor()));
    }

    private static BigInteger entera(BigInteger x) {
        BigInteger a = BigInteger.ONE.shiftLeft(x.bitLength() / 2 + 1);
        while (true) {
            BigInteger b = a.add(x.divide(a)).shiftRight(1);
            if (b.compareTo(a) >= 0) return a;
            a = b;
        }
    }
}
