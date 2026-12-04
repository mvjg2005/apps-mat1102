package bo.uto.mat1102;

import java.util.ArrayList;
import java.util.List;

/** Cálculos exactos en R3 con su procedimiento. No depende de Android. */
public final class Geometria {
    private Geometria() {}

    public static final class Paso {
        public final String titulo, detalle;
        Paso(String titulo, String detalle) { this.titulo = titulo; this.detalle = detalle; }
    }

    /** Datos para el gráfico 3D. */
    public static final class Escena {
        public final List<double[]> puntos = new ArrayList<>();
        public final List<String> nombres = new ArrayList<>();
        public final List<double[][]> segmentos = new ArrayList<>();
        public double[] normal;          // plano que pasa por 'base'
        public double[] director;        // recta que pasa por 'base'
        public double[] base;

        void punto(String nombre, Fraccion[] p) { nombres.add(nombre); puntos.add(real(p)); }
        void segmento(Fraccion[] a, Fraccion[] b) { segmentos.add(new double[][] {real(a), real(b)}); }
    }

    public static final class Resultado {
        public String titulo, datos, respuesta;
        public final List<Paso> pasos = new ArrayList<>();
        public final Escena escena = new Escena();

        void paso(String t, String d) { pasos.add(new Paso((pasos.size() + 1) + ". " + t, d)); }

        public String comoTexto() {
            StringBuilder s = new StringBuilder(titulo).append("\n\nDATOS\n").append(datos);
            for (Paso p : pasos) s.append("\n\n").append(p.titulo).append('\n').append(p.detalle);
            return s.append("\n\nRESPUESTA\n").append(respuesta).toString();
        }
    }

    public static Resultado distancia(Fraccion[] a, Fraccion[] b) {
        Resultado r = new Resultado();
        r.titulo = "Distancia y punto medio";
        r.datos = "A = " + par(a) + "\nB = " + par(b);
        Fraccion[] d = resta(b, a);
        Fraccion s = punto(d, d);
        Fraccion[] m = escalar(Fraccion.de(1).entre(Fraccion.de(2)), suma(a, b));
        r.paso("Restar B − A", "Δ = " + restaTexto(b, a) + "\nΔ = " + par(d));
        r.paso("Elevar al cuadrado y sumar", "Δx² + Δy² + Δz² = " + cuadrados(d) + " = " + s);
        r.paso("Sacar la raíz", "d = √(" + s + ")\nd = " + s.raizCompleta());
        r.paso("Punto medio M = (A + B)/2", "M = ((" + a[0] + " + " + n(b[0]) + ")/2, ("
                + a[1] + " + " + n(b[1]) + ")/2, (" + a[2] + " + " + n(b[2]) + ")/2)\nM = " + par(m));
        r.respuesta = "d = " + s.raizCompleta() + "\nM = " + parCompleto(m);
        r.escena.punto("A", a);
        r.escena.punto("B", b);
        r.escena.punto("M", m);
        r.escena.segmento(a, b);
        return r;
    }

    /** Proyección de p sobre el plano n·X + k = 0 */
    public static Resultado plano(Fraccion[] p, Fraccion[] nor, Fraccion k) {
        Fraccion nn = punto(nor, nor);
        if (nn.esCero()) throw new IllegalArgumentException("a, b y c no pueden ser todos cero.");
        Resultado r = new Resultado();
        r.titulo = "Proyección de un punto sobre un plano";
        r.datos = "P = " + par(p) + "\nPlano: (" + nor[0] + ")x + (" + nor[1] + ")y + (" + nor[2] + ")z + (" + k + ") = 0";
        Fraccion arriba = punto(nor, p).mas(k);
        Fraccion t = arriba.entre(nn);
        Fraccion[] q = resta(p, escalar(t, nor));
        r.paso("Vector normal del plano", "n = (a, b, c) = " + par(nor));
        r.paso("Evaluar P en el plano", "n·P + d = " + productos(nor, p) + " + " + n(k) + " = " + arriba);
        r.paso("Módulo de n al cuadrado", "|n|² = " + cuadrados(nor) + " = " + nn);
        r.paso("Parámetro t = (n·P + d)/|n|²", "t = (" + arriba + ") / (" + nn + ") = " + t.completo());
        r.paso("Proyección P' = P − t·n", "P' = " + par(p) + " − (" + t + ")·" + par(nor) + "\nP' = " + par(q));
        Fraccion[] v = resta(p, q);
        Fraccion s = punto(v, v);
        r.paso("Distancia de P al plano", "|P − P'| = √(" + s + ") = " + s.raizCompleta());
        r.paso("Comprobación: P' está en el plano", "n·P' + d = " + punto(nor, q).mas(k));
        r.respuesta = "P' = " + parCompleto(q) + "\nDistancia = " + s.raizCompleta();
        r.escena.punto("P", p);
        r.escena.punto("P'", q);
        r.escena.segmento(p, q);
        r.escena.normal = real(nor);
        r.escena.base = real(q);
        return r;
    }

    /** Proyección de p sobre la recta X = a + t·v */
    public static Resultado recta(Fraccion[] p, Fraccion[] a, Fraccion[] v) {
        return recta(p, a, v, null);
    }

    public static Resultado rectaPorDosPuntos(Fraccion[] p, Fraccion[] a, Fraccion[] b) {
        Fraccion[] v = resta(b, a);
        if (punto(v, v).esCero()) throw new IllegalArgumentException("A y B deben ser puntos distintos.");
        return recta(p, a, v, b);
    }

    private static Resultado recta(Fraccion[] p, Fraccion[] a, Fraccion[] v, Fraccion[] b) {
        Fraccion vv = punto(v, v);
        if (vv.esCero()) throw new IllegalArgumentException("El vector director no puede ser (0, 0, 0).");
        Resultado r = new Resultado();
        r.titulo = "Proyección de un punto sobre una recta";
        r.datos = "P = " + par(p) + "\nA = " + par(a) + (b == null ? "\nv = " + par(v) : "\nB = " + par(b));
        if (b != null) r.paso("Vector director v = B − A", "v = " + restaTexto(b, a) + "\nv = " + par(v));
        Fraccion[] ap = resta(p, a);
        Fraccion arriba = punto(ap, v);
        Fraccion t = arriba.entre(vv);
        Fraccion[] q = suma(a, escalar(t, v));
        r.paso("Vector P − A", "P − A = " + restaTexto(p, a) + "\nP − A = " + par(ap));
        r.paso("Producto punto (P − A)·v", productos(ap, v) + " = " + arriba);
        r.paso("Módulo de v al cuadrado", "|v|² = " + cuadrados(v) + " = " + vv);
        r.paso("Parámetro t = (P − A)·v / |v|²", "t = (" + arriba + ") / (" + vv + ") = " + t.completo());
        r.paso("Proyección P' = A + t·v", "P' = " + par(a) + " + (" + t + ")·" + par(v) + "\nP' = " + par(q));
        Fraccion[] w = resta(p, q);
        Fraccion s = punto(w, w);
        r.paso("Distancia de P a la recta", "|P − P'| = √(" + s + ") = " + s.raizCompleta());
        r.paso("Comprobación: (P − P') ⟂ v", "(P − P')·v = " + punto(w, v));
        r.respuesta = "P' = " + parCompleto(q) + "\nDistancia = " + s.raizCompleta();
        r.escena.punto("P", p);
        r.escena.punto("P'", q);
        r.escena.punto("A", a);
        if (b != null) r.escena.punto("B", b);
        r.escena.segmento(p, q);
        r.escena.director = real(v);
        r.escena.base = real(q);
        return r;
    }

    static Fraccion punto(Fraccion[] u, Fraccion[] v) {
        return u[0].por(v[0]).mas(u[1].por(v[1])).mas(u[2].por(v[2]));
    }
    private static Fraccion[] suma(Fraccion[] u, Fraccion[] v) {
        return new Fraccion[] {u[0].mas(v[0]), u[1].mas(v[1]), u[2].mas(v[2])};
    }
    private static Fraccion[] resta(Fraccion[] u, Fraccion[] v) {
        return new Fraccion[] {u[0].menos(v[0]), u[1].menos(v[1]), u[2].menos(v[2])};
    }
    private static Fraccion[] escalar(Fraccion k, Fraccion[] v) {
        return new Fraccion[] {k.por(v[0]), k.por(v[1]), k.por(v[2])};
    }
    private static double[] real(Fraccion[] p) {
        return new double[] {p[0].valor(), p[1].valor(), p[2].valor()};
    }

    /** Pone paréntesis a negativos y fracciones. */
    private static String n(Fraccion f) {
        String s = f.toString();
        return s.startsWith("-") || s.contains("/") ? "(" + s + ")" : s;
    }
    static String par(Fraccion[] v) { return "(" + v[0] + ", " + v[1] + ", " + v[2] + ")"; }
    private static String parCompleto(Fraccion[] v) {
        if (v[0].esEntero() && v[1].esEntero() && v[2].esEntero()) return par(v);
        return par(v) + "\n   ≈ (" + Fraccion.decimal(v[0].valor()) + ", " + Fraccion.decimal(v[1].valor())
                + ", " + Fraccion.decimal(v[2].valor()) + ")";
    }
    private static String restaTexto(Fraccion[] u, Fraccion[] v) {
        return "(" + u[0] + " − " + n(v[0]) + ", " + u[1] + " − " + n(v[1]) + ", " + u[2] + " − " + n(v[2]) + ")";
    }
    private static String cuadrados(Fraccion[] v) { return "(" + v[0] + ")² + (" + v[1] + ")² + (" + v[2] + ")²"; }
    private static String productos(Fraccion[] u, Fraccion[] v) {
        return n(u[0]) + "·" + n(v[0]) + " + " + n(u[1]) + "·" + n(v[1]) + " + " + n(u[2]) + "·" + n(v[2]);
    }
}
