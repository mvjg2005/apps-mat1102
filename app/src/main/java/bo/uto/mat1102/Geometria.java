package bo.uto.mat1102;

/** Cálculos geométricos en R3. No depende de Android. */
public final class Geometria {
    private Geometria() {}

    public static double punto(double[] u, double[] v) {
        return u[0] * v[0] + u[1] * v[1] + u[2] * v[2];
    }

    public static double[] resta(double[] u, double[] v) {
        return new double[] {u[0] - v[0], u[1] - v[1], u[2] - v[2]};
    }

    /** Devuelve a + t·v */
    public static double[] avanzar(double[] a, double t, double[] v) {
        return new double[] {a[0] + t * v[0], a[1] + t * v[1], a[2] + t * v[2]};
    }

    public static double distancia(double[] a, double[] b) {
        double[] d = resta(b, a);
        return Math.sqrt(punto(d, d));
    }

    public static double[] puntoMedio(double[] a, double[] b) {
        return new double[] {(a[0] + b[0]) / 2, (a[1] + b[1]) / 2, (a[2] + b[2]) / 2};
    }

    /** t tal que P' = P - t·n, para el plano n·X + d = 0 */
    public static double parametroPlano(double[] p, double[] n, double d) {
        double nn = punto(n, n);
        if (nn == 0) throw new IllegalArgumentException("a, b y c no pueden ser todos cero.");
        return (punto(n, p) + d) / nn;
    }

    /** t tal que P' = A + t·v */
    public static double parametroRecta(double[] p, double[] a, double[] v) {
        double vv = punto(v, v);
        if (vv == 0) throw new IllegalArgumentException("El vector director no puede ser (0, 0, 0).");
        return punto(resta(p, a), v) / vv;
    }
}
