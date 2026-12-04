package bo.uto.mat1102;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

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

    private LinearLayout historial;

    private interface Calculo { Geometria.Resultado resolver(); }

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);

        LinearLayout raiz = columna();
        raiz.setBackgroundColor(FONDO);
        raiz.setPadding(dp(16), dp(16), dp(16), 0);

        raiz.addView(texto("Geometría 3D", 28, DORADO, true));

        LinearLayout barra = new LinearLayout(this);
        String[] nombres = {"Distancia", "Plano", "Recta", "Historial"};
        for (int i = 0; i < nombres.length; i++) {
            final int indice = i;
            Button b = boton(nombres[i]);
            b.setTextSize(13);
            b.setPadding(0, 0, 0, 0);
            b.setOnClickListener(v -> mostrar(indice));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(46), 1);
            lp.setMargins(i == 0 ? 0 : dp(3), 0, i == nombres.length - 1 ? 0 : dp(3), 0);
            barra.addView(b, lp);
            pestanas.add(b);
        }
        raiz.addView(barra, margen(16, 4));

        LinearLayout contenido = columna();
        paginas.add(paginaDistancia());
        paginas.add(paginaPlano());
        paginas.add(paginaRecta());
        historial = columna();
        paginas.add(historial);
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
        if (indice == 3) llenarHistorial();
        aparecer(paginas.get(indice));
        scroll.scrollTo(0, 0);
    }

    private View paginaDistancia() {
        LinearLayout p = columna();
        indicaciones(p, "Ingrese los datos para calcular la distancia y el punto medio entre dos puntos",
                "Escriba A y B y presione CALCULAR. Use + / − para negativos y a/b para fracciones.");
        EditText[] a = vector(p, "Punto A", "x₁", "y₁", "z₁");
        EditText[] b = vector(p, "Punto B", "x₂", "y₂", "z₂");
        p.addView(texto("Para puntos en 2D, escriba 0 en z.", 13, GRIS, false), margen(8, 0));
        acciones(p, () -> Geometria.distancia(leer(a), leer(b)),
                new String[][] {{"2", "-3", "-6", "2", "6", "5"}, {"1", "2", "3", "4", "6", "3"}}, a, b);
        return p;
    }

    private View paginaPlano() {
        LinearLayout p = columna();
        indicaciones(p, "Ingrese los datos para calcular la proyección de un punto sobre un plano",
                "Escriba P y los coeficientes a, b, c, d. Si el plano es ax + by + cz = k, entonces d = −k.");
        EditText[] punto = vector(p, "Punto P", "x", "y", "z");
        EditText[] n = vector(p, "Plano: ax + by + cz + d = 0", "a", "b", "c");
        EditText[] d = vector(p, "Término independiente", "d");
        acciones(p, () -> Geometria.plano(leer(punto), leer(n), leer(d[0])),
                new String[][] {{"3", "4", "5", "1", "1", "1", "-3"}, {"1", "2", "3", "2", "-1", "2", "5"}},
                punto, n, d);
        return p;
    }

    private View paginaRecta() {
        LinearLayout p = columna();
        indicaciones(p, "Ingrese los datos para calcular la proyección de un punto sobre una recta",
                "Elija cómo está definida la recta, escriba los datos y presione CALCULAR.");
        LinearLayout modos = new LinearLayout(this);
        Button conVector = boton("Punto + vector");
        Button conPuntos = boton("Dos puntos");
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, dp(44), 1);
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, dp(44), 1);
        l1.setMargins(0, 0, dp(4), 0);
        l2.setMargins(dp(4), 0, 0, 0);
        modos.addView(conVector, l1);
        modos.addView(conPuntos, l2);
        p.addView(modos, margen(12, 0));
        LinearLayout formulario = columna();
        p.addView(formulario);
        View porVector = formularioRecta(false);
        View porPuntos = formularioRecta(true);
        formulario.addView(porVector);
        formulario.addView(porPuntos);
        View.OnClickListener elegir = v -> {
            boolean dos = v == conPuntos;
            porVector.setVisibility(dos ? View.GONE : View.VISIBLE);
            porPuntos.setVisibility(dos ? View.VISIBLE : View.GONE);
            marcar(conVector, !dos);
            marcar(conPuntos, dos);
            aparecer(dos ? porPuntos : porVector);
        };
        conVector.setOnClickListener(elegir);
        conPuntos.setOnClickListener(elegir);
        elegir.onClick(conVector);
        return p;
    }

    private View formularioRecta(boolean dosPuntos) {
        LinearLayout p = columna();
        EditText[] punto = vector(p, "Punto P", "x", "y", "z");
        EditText[] a = vector(p, "Punto A de la recta", "x₁", "y₁", "z₁");
        EditText[] b = dosPuntos
                ? vector(p, "Punto B de la recta", "x₂", "y₂", "z₂")
                : vector(p, "Vector director v", "v₁", "v₂", "v₃");
        acciones(p, () -> dosPuntos
                        ? Geometria.rectaPorDosPuntos(leer(punto), leer(a), leer(b))
                        : Geometria.recta(leer(punto), leer(a), leer(b)),
                dosPuntos
                        ? new String[][] {{"3", "4", "5", "0", "0", "0", "1", "1", "0"}, {"2", "-1", "4", "1", "0", "2", "3", "2", "-1"}}
                        : new String[][] {{"3", "4", "5", "0", "0", "0", "1", "1", "0"}, {"2", "-1", "4", "1", "0", "2", "2", "2", "-3"}},
                punto, a, b);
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
            e.setKeyListener(DigitsKeyListener.getInstance("0123456789.,-/"));
            e.setFilters(new InputFilter[] {new InputFilter.LengthFilter(14)});
            e.setRawInputType(InputType.TYPE_CLASS_NUMBER
                    | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
            e.setBackground(fondo(CAMPO, Color.parseColor("#4A4430"), 10));
            LinearLayout.LayoutParams le = new LinearLayout.LayoutParams(-1, dp(52));
            le.setMargins(0, dp(4), 0, dp(6));
            celda.addView(e, le);

            Button signo = boton("+/−");
            signo.setTextColor(DORADO);
            signo.setPadding(0, 0, 0, 0);
            signo.setBackground(fondo(TARJETA, DORADO, 10));
            signo.setContentDescription("Cambiar signo de " + etiquetas[i]);
            signo.setOnClickListener(v -> cambiarSigno(e));
            LinearLayout teclas = new LinearLayout(this);
            teclas.addView(signo, new LinearLayout.LayoutParams(0, dp(40), 3));
            if (etiquetas.length > 1) {
                Button barra = boton("a/b");
                barra.setTextColor(DORADO);
                barra.setPadding(0, 0, 0, 0);
                barra.setBackground(fondo(TARJETA, DORADO, 10));
                barra.setContentDescription("Escribir fracción en " + etiquetas[i]);
                barra.setOnClickListener(v -> agregarBarra(e));
                LinearLayout.LayoutParams lb = new LinearLayout.LayoutParams(0, dp(40), 2);
                lb.setMargins(dp(4), 0, 0, 0);
                teclas.addView(barra, lb);
            }
            celda.addView(teclas, new LinearLayout.LayoutParams(-1, dp(40)));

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

    private void agregarBarra(EditText e) {
        String s = e.getText().toString();
        if (!s.isEmpty() && !s.equals("-") && !s.contains("/")) e.append("/");
        e.requestFocus();
        e.setSelection(e.getText().length());
    }

    private void acciones(LinearLayout padre, Calculo calculo, String[][] ejemplos, EditText[]... grupos) {
        Button calcular = boton("CALCULAR");
        calcular.setTextColor(FONDO);
        calcular.setBackground(fondo(DORADO, DORADO, 14));
        Button ejemplo = boton("Ejemplo");
        ejemplo.setTextColor(DORADO);
        ejemplo.setBackground(fondo(TARJETA, DORADO, 14));
        Button limpiar = boton("Limpiar");
        limpiar.setTextColor(DORADO);
        limpiar.setBackground(fondo(TARJETA, DORADO, 14));
        LinearLayout salida = columna();

        TextWatcher alEditar = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { salida.removeAllViews(); }
        };
        for (EditText[] g : grupos) for (EditText e : g) e.addTextChangedListener(alEditar);

        calcular.setOnClickListener(v -> {
            salida.removeAllViews();
            try {
                Geometria.Resultado r = calculo.resolver();
                mostrarResultado(salida, r);
                guardar(r);
            } catch (NumberFormatException ex) {
                salida.addView(aviso("Complete todos los campos con números válidos (ej.: -2, 0.5, 3/4)."), margen(8, 0));
            } catch (IllegalArgumentException ex) {
                salida.addView(aviso(ex.getMessage()), margen(8, 0));
            }
            ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(v.getWindowToken(), 0);
            salida.post(() -> {
                int y = 0;
                for (View x = salida; x != scroll.getChildAt(0); x = (View) x.getParent()) y += x.getTop();
                scroll.smoothScrollTo(0, y);
            });
        });
        final int[] turno = {0};
        ejemplo.setOnClickListener(v -> {
            String[] datos = ejemplos[turno[0]++ % ejemplos.length];
            int i = 0;
            for (EditText[] g : grupos) for (EditText e : g) e.setText(datos[i++]);
        });
        limpiar.setOnClickListener(v -> {
            for (EditText[] g : grupos) for (EditText e : g) e.setText("");
            salida.removeAllViews();
            grupos[0][0].requestFocus();
        });

        padre.addView(calcular, margen(16, 0));
        LinearLayout fila = new LinearLayout(this);
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, dp(46), 1);
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, dp(46), 1);
        l1.setMargins(0, 0, dp(4), 0);
        l2.setMargins(dp(4), 0, 0, 0);
        fila.addView(ejemplo, l1);
        fila.addView(limpiar, l2);
        padre.addView(fila, margen(8, 0));
        padre.addView(salida, margen(4, 24));
    }

    private void mostrarResultado(LinearLayout salida, Geometria.Resultado r) {
        List<View> tarjetas = new ArrayList<>();

        LinearLayout fin = tarjeta("RESPUESTA", r.respuesta, 19);
        fin.setBackground(fondo(Color.parseColor("#2A2412"), DORADO, 16));
        tarjetas.add(fin);

        Button compartir = boton("Compartir resultado");
        compartir.setTextColor(FONDO);
        compartir.setBackground(fondo(DORADO_CLARO, DORADO, 14));
        compartir.setOnClickListener(v -> compartir(r.comoTexto()));
        tarjetas.add(compartir);

        Grafico grafico = new Grafico(this, r.escena);
        grafico.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(320)));
        tarjetas.add(grafico);

        tarjetas.add(texto("Procedimiento", 18, DORADO, true));
        for (Geometria.Paso paso : r.pasos) tarjetas.add(tarjeta(paso.titulo, paso.detalle, 16));

        for (int i = 0; i < tarjetas.size(); i++) {
            View t = tarjetas.get(i);
            salida.addView(t, new LinearLayout.LayoutParams(-1, t == grafico ? dp(320) : -2));
            ((LinearLayout.LayoutParams) t.getLayoutParams()).setMargins(0, dp(10), 0, 0);
            t.setAlpha(0);
            t.setTranslationY(dp(24));
            t.animate().alpha(1).translationY(0).setStartDelay(i * 60L).setDuration(280).start();
        }
    }

    private LinearLayout tarjeta(String titulo, String detalle, int tam) {
        LinearLayout t = columna();
        t.setPadding(dp(14), dp(12), dp(14), dp(12));
        t.setBackground(fondo(TARJETA, Color.parseColor("#3A3420"), 14));
        t.addView(texto(titulo, 14, DORADO_CLARO, true));
        TextView d = texto(detalle, tam, TEXTO, false);
        d.setTextIsSelectable(true);
        t.addView(d, margen(4, 0));
        return t;
    }

    private View aviso(String s) {
        TextView t = texto(s, 15, TEXTO, false);
        t.setPadding(dp(14), dp(12), dp(14), dp(12));
        t.setBackground(fondo(Color.parseColor("#3A1C1C"), Color.parseColor("#E07070"), 14));
        return t;
    }

    private void compartir(String s) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, s);
        startActivity(Intent.createChooser(i, "Compartir resultado"));
    }

    private SharedPreferences memoria() { return getSharedPreferences("historial", MODE_PRIVATE); }

    private JSONArray leerHistorial() {
        try {
            return new JSONArray(memoria().getString("lista", "[]"));
        } catch (JSONException ex) {
            return new JSONArray();
        }
    }

    private void guardar(Geometria.Resultado r) {
        try {
            JSONArray antes = leerHistorial(), ahora = new JSONArray();
            JSONObject o = new JSONObject();
            o.put("titulo", r.titulo);
            o.put("fecha", new SimpleDateFormat("dd/MM HH:mm", Locale.US).format(new Date()));
            o.put("resumen", r.datos + "\n\n" + r.respuesta);
            o.put("texto", r.comoTexto());
            ahora.put(o);
            for (int i = 0; i < antes.length() && ahora.length() < 50; i++) ahora.put(antes.get(i));
            memoria().edit().putString("lista", ahora.toString()).apply();
        } catch (JSONException ignorado) {
            // si falla el historial, el cálculo ya se muestra en pantalla
        }
    }

    private void llenarHistorial() {
        historial.removeAllViews();
        JSONArray lista = leerHistorial();
        if (lista.length() == 0) {
            historial.addView(texto("Todavía no hay cálculos guardados.", 15, GRIS, false), margen(16, 0));
            return;
        }
        historial.addView(texto("Toque un cálculo para compartirlo.", 14, GRIS, false), margen(12, 0));
        for (int i = 0; i < lista.length(); i++) {
            JSONObject o = lista.optJSONObject(i);
            if (o == null) continue;
            LinearLayout t = tarjeta(o.optString("fecha") + " · " + o.optString("titulo"), o.optString("resumen"), 15);
            ((TextView) t.getChildAt(1)).setTextIsSelectable(false);
            String completo = o.optString("texto");
            t.setOnClickListener(v -> compartir(completo));
            historial.addView(t, margen(10, 0));
        }
        Button borrar = boton("Borrar historial");
        borrar.setTextColor(DORADO);
        borrar.setBackground(fondo(TARJETA, DORADO, 14));
        final boolean[] confirmado = {false};
        borrar.setOnClickListener(v -> {
            if (!confirmado[0]) {
                confirmado[0] = true;
                borrar.setText("Toque otra vez para borrar");
                return;
            }
            memoria().edit().clear().apply();
            llenarHistorial();
        });
        historial.addView(borrar, margen(16, 24));
    }

    private void aparecer(View v) {
        v.setAlpha(0);
        v.setTranslationX(dp(30));
        v.animate().alpha(1).translationX(0).setDuration(250).start();
    }

    private void marcar(Button b, boolean activo) {
        b.setTextColor(activo ? FONDO : DORADO);
        b.setBackground(fondo(activo ? DORADO : TARJETA, DORADO, 12));
    }

    private static Fraccion leer(EditText e) {
        return Fraccion.leer(e.getText().toString());
    }

    private static Fraccion[] leer(EditText[] campos) {
        Fraccion[] r = new Fraccion[campos.length];
        for (int i = 0; i < campos.length; i++) r[i] = leer(campos[i]);
        return r;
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
