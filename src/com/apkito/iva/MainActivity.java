package com.apkito.iva;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apkito.uikit.Ui;

/**
 * Calculadora de IVA — añade o quita el IVA con tipos de España, México, Colombia,
 * Perú, Chile, Argentina y tipos reducidos. APKito, com.apkito.iva.
 */
public class MainActivity extends Activity {
    private static final int C1 = 0xFF5B4BE8, C2 = 0xFF9F8CF7;
    private static final int DARK = 0xFF1B1648, LIME = 0xFFC7F464, SOFT = 0xFFC9C5F5;

    private Ui ui;
    private EditText importe, otro;
    private final TextView[] rateChips = new TextView[6];
    private final TextView[] modeChips = new TextView[2];
    private final int[] rates = {21, 16, 19, 18, 10, 4};
    private final String[] labels = {"21% ES", "16% MX", "19% CO", "18% PE", "10%", "4%"};
    private int rateIdx = 0, mode = 0;
    private LinearLayout out;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ui = new Ui(this);
        ui.statusBar(C1);
        LinearLayout root = ui.col();
        root.addView(ui.hero("APKito · Impuestos sin líos", "Calculadora de IVA",
                "Suma o quita el IVA con los tipos de España, México, Colombia, Perú, Chile y Argentina.", C1, C2));
        LinearLayout body = ui.body();
        root.addView(body);

        LinearLayout form = ui.card();
        form.addView(ui.tv("Importe", 13, ui.muted, false));
        importe = (EditText) ui.input("Ej.: 120,50", false);
        form.addView(importe, ui.match(6));

        form.addView(ui.tv("Tipo de IVA", 13, ui.muted, false), ui.match(14));
        LinearLayout r1 = ui.row(), r2 = ui.row();
        for (int i = 0; i < 6; i++) {
            final int idx = i;
            TextView c = ui.chip(labels[i], i == 0, C1);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { rateIdx = idx; otro.setText(""); paint(); } });
            rateChips[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            if (i < 3) r1.addView(c, lp); else r2.addView(c, lp);
        }
        form.addView(r1); form.addView(r2);
        otro = (EditText) ui.input("Otro tipo personalizado: ej. 8,5", false);
        form.addView(otro, ui.match(10));

        form.addView(ui.tv("Operación", 13, ui.muted, false), ui.match(14));
        LinearLayout mr = ui.row();
        String[] ms = {"Añadir IVA", "Quitar IVA"};
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            TextView c = ui.chip(ms[i], i == 0, C2);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { mode = idx; paint(); } });
            modeChips[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            mr.addView(c, lp);
        }
        form.addView(mr);
        body.addView(form);

        TextView calc = ui.button("Calcular IVA", C1, C2);
        calc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        body.addView(calc);

        out = ui.col();
        body.addView(out);

        LinearLayout rules = ui.card();
        rules.addView(ui.tv("Tipos generales de referencia", 16, ui.ink, true));
        rules.addView(ui.kv("España (Península y Baleares)", "21 %", ui.ink, true));
        rules.addView(ui.kv("México", "16 %", ui.ink, true));
        rules.addView(ui.kv("Colombia", "19 %", ui.ink, true));
        rules.addView(ui.kv("Chile", "19 %", ui.ink, true));
        rules.addView(ui.kv("Perú", "18 %", ui.ink, true));
        rules.addView(ui.kv("Argentina", "21 %", ui.ink, true));
        rules.addView(ui.tv("En España existen tipos reducidos del 10 % y del 4 % para alimentos, libros, medicinas y otros bienes. Canarias aplica IGIC (7 % general) y Ceuta y Melilla aplican IPSI. Este cálculo es informativo: consulta la normativa vigente o a tu asesor antes de facturar.", 12.5f, ui.muted, false), ui.match(10));
        body.addView(rules);

        TextView foot = ui.tv("Hecho por APKito · cálculos orientativos, no es asesoría fiscal.", 12, ui.muted, false);
        foot.setPadding(0, ui.dp(14), 0, 0);
        body.addView(foot);

        setContentView(ui.scroll(root));
        paint();
    }

    private void paint() {
        for (int i = 0; i < 6; i++) {
            boolean on = i == rateIdx && otro.getText().toString().trim().length() == 0;
            rateChips[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            rateChips[i].setBackground(on ? ui.rd(C1, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            rateChips[i].setTypeface(on ? Ui.heavy() : Typeface.DEFAULT);
        }
        for (int i = 0; i < 2; i++) {
            boolean on = i == mode;
            modeChips[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            modeChips[i].setBackground(on ? ui.rd(C2, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            modeChips[i].setTypeface(on ? Ui.heavy() : Typeface.DEFAULT);
        }
    }

    private void kv(LinearLayout box, String k, String v, int col, boolean bold) {
        LinearLayout r = ui.row();
        r.setPadding(0, ui.dp(6), 0, ui.dp(6));
        r.addView(ui.tv(k, 13.5f, SOFT, false), ui.weight(1f));
        TextView c = ui.tv(v, 14.5f, col, bold);
        c.setGravity(Gravity.END);
        r.addView(c);
        box.addView(r);
    }

    private void calc() {
        out.removeAllViews();
        double amt = Ui.parse(importe.getText().toString());
        if (!(amt > 0) || amt > 1e12) { ui.toast("Introduce un importe válido (ej.: 120,50)"); return; }
        double rate = rates[rateIdx];
        String custom = otro.getText().toString().trim();
        if (custom.length() > 0) {
            double cr = Ui.parse(custom);
            if (!(cr >= 0) || cr > 100) { ui.toast("El tipo personalizado debe estar entre 0 y 100"); return; }
            rate = cr;
        }
        String rt = Ui.num(rate, rate == Math.rint(rate) ? 0 : 2) + " %";
        double base, iva, total;
        if (mode == 0) {
            base = amt; iva = base * rate / 100.0; total = base + iva;
        } else {
            total = amt; base = total / (1 + rate / 100.0); iva = total - base;
        }

        LinearLayout panel = ui.panel(DARK, 26, 18);
        panel.setLayoutParams(ui.match(16));
        panel.addView(ui.tv(mode == 0 ? "TOTAL CON IVA" : "BASE SIN IVA", 11.5f, SOFT, true));
        panel.addView(ui.tv(Ui.brl(total), 36, LIME, true), ui.match(2));
        panel.addView(ui.divider());
        if (mode == 0) {
            kv(panel, "Base imponible", Ui.brl(base), 0xFFFFFFFF, false);
            kv(panel, "IVA (" + rt + ")", Ui.brl(iva), 0xFFFFFFFF, true);
            kv(panel, "Total con IVA", Ui.brl(total), LIME, true);
        } else {
            kv(panel, "Importe con IVA", Ui.brl(total), 0xFFFFFFFF, false);
            kv(panel, "Base imponible (sin IVA)", Ui.brl(base), LIME, true);
            kv(panel, "IVA incluido (" + rt + ")", Ui.brl(iva), 0xFFFFFFFF, true);
        }
        out.addView(panel);

        LinearLayout tc = ui.card();
        tc.addView(ui.tv("El mismo importe como base, según el tipo", 15.5f, ui.ink, true));
        double b0 = mode == 0 ? amt : amt / (1 + rate / 100.0);
        int[] all = {21, 19, 18, 16, 10, 4};
        String[] names = {"21 % · España", "19 % · Colombia / Chile", "18 % · Perú", "16 % · México", "10 % · reducido ES", "4 % · superreducido ES"};
        for (int i = 0; i < all.length; i++) {
            double iv = b0 * all[i] / 100.0;
            tc.addView(ui.kv(names[i], "+" + Ui.brl(iv) + "  →  " + Ui.brl(b0 + iv), ui.ink, false));
        }
        tc.addView(ui.tv("Calculado sobre la base imponible: " + Ui.brl(b0) + ".", 12, ui.muted, false), ui.match(8));
        out.addView(tc);
        out.requestFocus();
    }
}
