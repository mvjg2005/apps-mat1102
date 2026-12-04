package bo.uto.mat1102;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.text.method.DigitsKeyListener;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int FONDO = Color.parseColor("#0F0F12");
    private static final int TARJETA = Color.parseColor("#1A1A20");
    private static final int CAMPO = Color.parseColor("#24242C");
    private static final int DORADO = Color.parseColor("#D4AF37");
    private static final int DORADO_CLARO = Color.parseColor("#F2D675");
    private static final int TEXTO = Color.parseColor("#F4F1E8");
    private static final int GRIS = Color.parseColor("#9C98A6");

    private final List<Button> pestanas = new ArrayList<>();
    private final List<View> paginas = new ArrayList<>();
    private ScrollView scroll;

    private interface Calculo { String resolver(); }

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);

        LinearLayout raiz = columna();
        raiz.setBackgroundColor(FONDO);
        raiz.setPadding(dp(16), dp(16), dp(16), 0);

        raiz.addView(texto("Geometría 3D", 28, DORADO, true));
        raiz.addView(texto("MAT-1102 · Gestión 2-2026", 14, GRIS, false));

        LinearLayout barra = new LinearLayout(this);
        String[] nombres = {"Distancia", "Plano", "Recta"};
        for (int i = 0; i < nombres.length; i++) {
            final int indice = i;
            Button b = boton(nombres[i]);
            b.setOnClickListener(v -> mostrar(indice));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(46), 1);
            lp.setMargins(i == 0 ? 0 : dp(4), 0, i == 2 ? 0 : dp(4), 0);
            barra.addView(b, lp);
            pestanas.add(b);
        }
        raiz.addView(barra, margen(16, 4));

        LinearLayout contenido = columna();
        paginas.add(paginaDistancia());
        paginas.add(paginaPlano());
        paginas.add(paginaRecta());
        for (View p : paginas) contenido.addView(p);

        scroll = new ScrollView(this);
        scroll.addView(contenido);
        raiz.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(raiz);
        mostrar(0);
    }

    private void mostrar(int indice) {
        for (int i = 0; i < paginas.size(); i++) {
            boolean activa = i == indice;
            paginas.get(i).setVisibility(activa ? View.VISIBLE : View.GONE);
            Button b = pestanas.get(i);
            b.setTextColor(activa ? FONDO : DORADO);
            b.setBackground(fondo(activa ? DORADO : TARJETA, DORADO, 12));
        }
        scroll.scrollTo(0, 0);
    }

    private View paginaDistancia() {
        LinearLayout p = columna();
        indicaciones(p, "Ingrese los datos para calcular la distancia y el punto medio entre dos puntos",
                "1. Escriba las coordenadas del punto A.\n"
                + "2. Escriba las coordenadas del punto B.\n"
                + "3. Para un número negativo, toque + / −.\n"
                + "4. Presione CALCULAR.");
        EditText[] a = vector(p, "Punto A", "x₁", "y₁", "z₁");
        EditText[] b = vector(p, "Punto B", "x₂", "y₂", "z₂");
        p.addView(texto("Para puntos en 2D, escribe 0 en z.", 13, GRIS, false), margen(8, 0));
        acciones(p, () -> {
            double[] pa = leer(a), pb = leer(b);
            double[] d = Geometria.resta(pb, pa);
            return "DISTANCIA\n"
                    + "d = √(Δx² + Δy² + Δz²)\n"
                    + "Δ = B − A = " + par(d) + "\n"
                    + "d = √" + num(Geometria.punto(d, d)) + "\n"
                    + "d = " + num(Geometria.distancia(pa, pb)) + "\n\n"
                    + "PUNTO MEDIO\n"
                    + "M = (A + B) / 2\n"
                    + "M = " + par(Geometria.puntoMedio(pa, pb));
        }, a, b);
        return p;
    }

    private View paginaPlano() {
        LinearLayout p = columna();
        indicaciones(p, "Ingrese los datos para calcular la proyección de un punto sobre un plano",
                "1. Escriba las coordenadas del punto P.\n"
                + "2. Escriba a, b, c y d del plano. Si es ax + by + cz = k, entonces d = −k.\n"
                + "3. Para un número negativo, toque + / −.\n"
                + "4. Presione CALCULAR.");
        EditText[] punto = vector(p, "Punto P", "x", "y", "z");
        EditText[] n = vector(p, "Plano: ax + by + cz + d = 0", "a", "b", "c");
        EditText[] d = vector(p, "Término independiente", "d");
        acciones(p, () -> {
            double[] pp = leer(punto), nn = leer(n);
            double dd = leer(d[0]);
            double t = Geometria.parametroPlano(pp, nn, dd);
            double[] q = Geometria.avanzar(pp, -t, nn);
            return "PROYECCIÓN SOBRE EL PLANO\n"
                    + "Normal n = " + par(nn) + "\n"
                    + "t = (n·P + d) / |n|²\n"
                    + "t = " + num(Geometria.punto(nn, pp) + dd) + " / " + num(Geometria.punto(nn, nn)) + "\n"
                    + "t = " + num(t) + "\n\n"
                    + "P' = P − t·n\n"
                    + "P' = " + par(q) + "\n\n"
                    + "Distancia de P al plano = " + num(Geometria.distancia(pp, q));
        }, punto, n, d);
        return p;
    }

    private View paginaRecta() {
        LinearLayout p = columna();
        indicaciones(p, "Ingrese los datos para calcular la proyección de un punto sobre una recta",
                "1. Escriba las coordenadas del punto P.\n"
                + "2. Escriba un punto A de la recta y su vector director v.\n"
                + "3. Para un número negativo, toque + / −.\n"
                + "4. Presione CALCULAR.");
        EditText[] punto = vector(p, "Punto P", "x", "y", "z");
        EditText[] a = vector(p, "Punto A de la recta", "x₀", "y₀", "z₀");
        EditText[] v = vector(p, "Vector director v", "v₁", "v₂", "v₃");
        p.addView(texto("Recta: X = A + t·v. Si tienes dos puntos A y B, usa v = B − A.", 13, GRIS, false), margen(8, 0));
        acciones(p, () -> {
            double[] pp = leer(punto), pa = leer(a), pv = leer(v);
            double t = Geometria.parametroRecta(pp, pa, pv);
            double[] q = Geometria.avanzar(pa, t, pv);
            double[] ap = Geometria.resta(pp, pa);
            return "PROYECCIÓN SOBRE LA RECTA\n"
                    + "P − A = " + par(ap) + "\n"
                    + "t = (P − A)·v / |v|²\n"
                    + "t = " + num(Geometria.punto(ap, pv)) + " / " + num(Geometria.punto(pv, pv)) + "\n"
                    + "t = " + num(t) + "\n\n"
                    + "P' = A + t·v\n"
                    + "P' = " + par(q) + "\n\n"
                    + "Distancia de P a la recta = " + num(Geometria.distancia(pp, q));
        }, punto, a, v);
        return p;
    }

    private EditText[] vector(LinearLayout padre, String titulo, String... etiquetas) {
        LinearLayout tarjeta = columna();
        tarjeta.setPadding(dp(14), dp(12), dp(14), dp(14));
        tarjeta.setBackground(fondo(TARJETA, Color.parseColor("#3A3420"), 16));
        tarjeta.addView(texto(titulo, 16, DORADO_CLARO, true));

        LinearLayout fila = new LinearLayout(this);
        EditText[] campos = new EditText[etiquetas.length];
        for (int i = 0; i < etiquetas.length; i++) {
            LinearLayout celda = columna();
            TextView etiqueta = texto(etiquetas[i], 15, GRIS, true);
            etiqueta.setGravity(Gravity.CENTER);
            celda.addView(etiqueta);

            EditText e = new EditText(this);
            e.setHint("valor");
            e.setHintTextColor(Color.parseColor("#6C6876"));
            e.setTextColor(TEXTO);
            e.setTextSize(18);
            e.setGravity(Gravity.CENTER);
            e.setSingleLine(true);
            e.setSelectAllOnFocus(false);
            e.setKeyListener(DigitsKeyListener.getInstance("0123456789.,-"));
            e.setRawInputType(InputType.TYPE_CLASS_NUMBER
                    | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
            e.setBackground(fondo(CAMPO, Color.parseColor("#4A4430"), 10));
            LinearLayout.LayoutParams le = new LinearLayout.LayoutParams(-1, dp(52));
            le.setMargins(0, dp(4), 0, dp(6));
            celda.addView(e, le);

            Button signo = boton("+ / −");
            signo.setTextColor(DORADO);
            signo.setPadding(0, 0, 0, 0);
            signo.setBackground(fondo(TARJETA, DORADO, 10));
            signo.setContentDescription("Cambiar signo de " + etiquetas[i]);
            signo.setOnClickListener(v -> cambiarSigno(e));
            celda.addView(signo, new LinearLayout.LayoutParams(-1, dp(40)));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.setMargins(i == 0 ? 0 : dp(4), 0, i == etiquetas.length - 1 ? 0 : dp(4), 0);
            fila.addView(celda, lp);
            campos[i] = e;
        }
        tarjeta.addView(fila, margen(8, 0));
        padre.addView(tarjeta, margen(12, 0));
        return campos;
    }

    private void cambiarSigno(EditText e) {
        String s = e.getText().toString();
        e.setText(s.startsWith("-") ? s.substring(1) : "-" + s);
        e.requestFocus();
        e.setSelection(e.getText().length());
    }

    private void indicaciones(LinearLayout padre, String titulo, String pasos) {
        LinearLayout caja = columna();
        caja.setPadding(dp(14), dp(12), dp(14), dp(12));
        caja.setBackground(fondo(Color.parseColor("#2A2412"), DORADO, 16));
        caja.addView(texto(titulo, 17, DORADO_CLARO, true));
        caja.addView(texto(pasos, 14, TEXTO, false), margen(6, 0));
        padre.addView(caja, margen(12, 0));
    }

    private void acciones(LinearLayout padre, Calculo calculo, EditText[]... grupos) {
        Button calcular = boton("CALCULAR");
        calcular.setTextColor(FONDO);
        calcular.setBackground(fondo(DORADO, DORADO, 14));
        Button limpiar = boton("Limpiar");
        limpiar.setTextColor(GRIS);
        limpiar.setBackgroundColor(Color.TRANSPARENT);

        TextView salida = texto("", 17, TEXTO, false);
        salida.setPadding(dp(16), dp(14), dp(16), dp(14));
        salida.setBackground(fondo(TARJETA, DORADO, 16));
        salida.setTextIsSelectable(true);
        salida.setVisibility(View.GONE);

        calcular.setOnClickListener(v -> {
            try {
                salida.setText(calculo.resolver());
            } catch (NumberFormatException ex) {
                salida.setText("Completa todos los campos con números válidos (ej.: -2.5).");
            } catch (IllegalArgumentException ex) {
                salida.setText(ex.getMessage());
            }
            salida.setVisibility(View.VISIBLE);
            ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(v.getWindowToken(), 0);
            salida.post(() -> scroll.smoothScrollTo(0, scroll.getChildAt(0).getHeight()));
        });
        limpiar.setOnClickListener(v -> {
            for (EditText[] g : grupos) for (EditText e : g) e.setText("");
            salida.setVisibility(View.GONE);
        });

        padre.addView(calcular, margen(16, 0));
        padre.addView(limpiar, margen(4, 0));
        padre.addView(salida, margen(8, 24));
    }

    private static double leer(EditText e) {
        double x = Double.parseDouble(e.getText().toString().trim().replace(',', '.'));
        if (Double.isInfinite(x) || Double.isNaN(x)) throw new NumberFormatException();
        return x;
    }

    private static double[] leer(EditText[] campos) {
        double[] r = new double[campos.length];
        for (int i = 0; i < campos.length; i++) r[i] = leer(campos[i]);
        return r;
    }

    private static String num(double x) {
        BigDecimal b = BigDecimal.valueOf(x).setScale(4, RoundingMode.HALF_UP);
        return b.signum() == 0 ? "0" : b.stripTrailingZeros().toPlainString();
    }

    private static String par(double[] v) {
        return "(" + num(v[0]) + ", " + num(v[1]) + ", " + num(v[2]) + ")";
    }

    private LinearLayout columna() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private TextView texto(String s, int tam, int color, boolean negrita) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(tam);
        t.setTextColor(color);
        if (negrita) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private Button boton(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setStateListAnimator(null);
        return b;
    }

    private GradientDrawable fondo(int relleno, int borde, int radio) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(relleno);
        g.setStroke(dp(1), borde);
        g.setCornerRadius(dp(radio));
        return g;
    }

    private LinearLayout.LayoutParams margen(int arriba, int abajo) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(arriba), 0, dp(abajo));
        return lp;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
