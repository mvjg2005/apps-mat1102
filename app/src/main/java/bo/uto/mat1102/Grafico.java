package bo.uto.mat1102;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

/** Gráfico 3D: un dedo gira, dos dedos acercan o alejan. */
public class Grafico extends View {
    private final Geometria.Escena escena;
    private final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ScaleGestureDetector pellizco;
    private final double[] centro = new double[3];
    private final double radio;
    private double giro = 0.7, inclinacion = 0.45, zoom = 1;
    private float xPrevio, yPrevio;
    private boolean pellizcando;

    public Grafico(Context contexto, Geometria.Escena escena) {
        super(contexto);
        this.escena = escena;
        double[] min = {0, 0, 0}, max = {0, 0, 0};
        for (double[] p : escena.puntos)
            for (int i = 0; i < 3; i++) {
                min[i] = Math.min(min[i], p[i]);
                max[i] = Math.max(max[i], p[i]);
            }
        double r = 0;
        for (int i = 0; i < 3; i++) centro[i] = (min[i] + max[i]) / 2;
        for (int i = 0; i < 3; i++) r += Math.pow((max[i] - min[i]) / 2, 2);
        radio = Math.max(Math.sqrt(r), 1e-6);
        pellizco = new ScaleGestureDetector(contexto, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override public boolean onScale(ScaleGestureDetector d) {
                zoom = Math.max(0.4, Math.min(5, zoom * d.getScaleFactor()));
                invalidate();
                return true;
            }
        });
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        getParent().requestDisallowInterceptTouchEvent(true);
        pellizco.onTouchEvent(e);
        if (e.getPointerCount() > 1) pellizcando = true;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                pellizcando = false;
                break;
            case MotionEvent.ACTION_MOVE:
                if (!pellizcando) {
                    giro += (e.getX() - xPrevio) * 0.01;
                    inclinacion = Math.max(-1.5, Math.min(1.5, inclinacion + (e.getY() - yPrevio) * 0.01));
                    invalidate();
                }
                break;
        }
        xPrevio = e.getX();
        yPrevio = e.getY();
        return true;
    }

    private float[] pantalla(double[] p) {
        double x = p[0] - centro[0], y = p[1] - centro[1], z = p[2] - centro[2];
        double x1 = x * Math.cos(giro) - y * Math.sin(giro);
        double y1 = x * Math.sin(giro) + y * Math.cos(giro);
        double alto = z * Math.cos(inclinacion) - y1 * Math.sin(inclinacion);
        double esc = Math.min(getWidth(), getHeight()) * 0.34 / radio * zoom;
        return new float[] {(float) (getWidth() / 2.0 + x1 * esc), (float) (getHeight() / 2.0 - alto * esc)};
    }

    private void linea(Canvas c, double[] a, double[] b, int color, float grosor) {
        float[] p = pantalla(a), q = pantalla(b);
        pincel.setStyle(Paint.Style.STROKE);
        pincel.setColor(color);
        pincel.setStrokeWidth(grosor * getResources().getDisplayMetrics().density);
        c.drawLine(p[0], p[1], q[0], q[1], pincel);
    }

    private void rotulo(Canvas c, String s, float[] p, int color) {
        float dp = getResources().getDisplayMetrics().density;
        pincel.setStyle(Paint.Style.FILL);
        pincel.setColor(color);
        pincel.setTextSize(14 * dp);
        c.drawText(s, p[0] + 7 * dp, p[1] - 7 * dp, pincel);
    }

    private static double[] mas(double[] a, double k, double[] v) {
        return new double[] {a[0] + k * v[0], a[1] + k * v[1], a[2] + k * v[2]};
    }

    private static double[] unitario(double[] v) {
        double m = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return new double[] {v[0] / m, v[1] / m, v[2] / m};
    }

    private static double[] cruz(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    @Override
    protected void onDraw(Canvas c) {
        float dp = getResources().getDisplayMetrics().density;
        c.drawColor(Color.parseColor("#141419"));
        double[] o = {0, 0, 0};
        String[] ejes = {"x", "y", "z"};
        for (int i = 0; i < 3; i++) {
            double[] fin = new double[3], ini = new double[3];
            fin[i] = radio * 1.4;
            ini[i] = -radio * 0.6;
            linea(c, ini, fin, Color.parseColor("#6C6876"), 1);
            rotulo(c, ejes[i], pantalla(fin), Color.parseColor("#9C98A6"));
        }
        if (escena.normal != null) {
            double[] n = unitario(escena.normal);
            double[] u = unitario(cruz(n, Math.abs(n[2]) < 0.9 ? new double[] {0, 0, 1} : new double[] {0, 1, 0}));
            double[] w = cruz(n, u);
            double l = radio * 1.1;
            double[][] esquinas = {mas(mas(escena.base, l, u), l, w), mas(mas(escena.base, -l, u), l, w),
                    mas(mas(escena.base, -l, u), -l, w), mas(mas(escena.base, l, u), -l, w)};
            Path forma = new Path();
            for (int i = 0; i < 4; i++) {
                float[] p = pantalla(esquinas[i]);
                if (i == 0) forma.moveTo(p[0], p[1]); else forma.lineTo(p[0], p[1]);
            }
            forma.close();
            pincel.setStyle(Paint.Style.FILL);
            pincel.setColor(Color.parseColor("#44D4AF37"));
            c.drawPath(forma, pincel);
            for (int i = 0; i < 4; i++) linea(c, esquinas[i], esquinas[(i + 1) % 4], Color.parseColor("#D4AF37"), 1);
        }
        if (escena.director != null) {
            double[] v = unitario(escena.director);
            linea(c, mas(escena.base, -radio * 2, v), mas(escena.base, radio * 2, v), Color.parseColor("#D4AF37"), 3);
        }
        for (double[][] s : escena.segmentos) linea(c, s[0], s[1], Color.parseColor("#7FD1FF"), 2);
        for (int i = 0; i < escena.puntos.size(); i++) {
            float[] p = pantalla(escena.puntos.get(i));
            String nombre = escena.nombres.get(i);
            int color = nombre.equals("P'") || nombre.equals("M") ? Color.parseColor("#7FD1FF") : Color.parseColor("#F2D675");
            pincel.setStyle(Paint.Style.FILL);
            pincel.setColor(color);
            c.drawCircle(p[0], p[1], 5 * dp, pincel);
            rotulo(c, nombre, p, color);
        }
        rotulo(c, "Arrastra para girar · pellizca para zoom", new float[] {dp, getHeight() - dp}, Color.parseColor("#9C98A6"));
    }
}
