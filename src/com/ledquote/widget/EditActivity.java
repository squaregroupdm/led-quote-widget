package com.ledquote.widget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

/** The screen where the quote, color, glow, background and text size are chosen. */
public class EditActivity extends Activity {
    private static final int[] COLORS = {
            0xFF39FF14, 0xFFFF3B30, 0xFFFFB000, 0xFF00E5FF, 0xFFFF2BD6, 0xFFFFFFFF
    };

    private int id = AppWidgetManager.INVALID_APPWIDGET_ID;
    private Cfg cfg;
    private ImageView preview;
    private LinearLayout colors;
    private SeekBar size;
    private TextView sizeLabel;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.edit);

        id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID);
        boolean forWidget = id != AppWidgetManager.INVALID_APPWIDGET_ID;
        if (forWidget) {
            Intent result = new Intent();
            result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            setResult(RESULT_OK, result);
        }
        cfg = Cfg.load(this, id);

        ((TextView) findViewById(R.id.hint))
                .setText(forWidget ? R.string.hint_widget : R.string.hint_app);
        preview = (ImageView) findViewById(R.id.preview);
        colors = (LinearLayout) findViewById(R.id.colors);
        size = (SeekBar) findViewById(R.id.size);
        sizeLabel = (TextView) findViewById(R.id.size_label);
        EditText quote = (EditText) findViewById(R.id.quote);
        CheckBox glow = (CheckBox) findViewById(R.id.glow);
        CheckBox bg = (CheckBox) findViewById(R.id.bg);
        CheckBox auto = (CheckBox) findViewById(R.id.auto);
        Button save = (Button) findViewById(R.id.save);

        quote.setText(cfg.text);
        glow.setChecked(cfg.glow);
        bg.setChecked(cfg.bg);
        auto.setChecked(cfg.auto);
        size.setProgress(cfg.size);

        quote.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                cfg.text = s.toString();
                refresh();
            }
        });
        glow.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean on) {
                cfg.glow = on;
                refresh();
            }
        });
        bg.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean on) {
                cfg.bg = on;
                refresh();
            }
        });
        auto.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean on) {
                cfg.auto = on;
                refresh();
            }
        });
        size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                cfg.size = value;
                refresh();
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfg.save(EditActivity.this, id);
                LedWidget.updateAll(EditActivity.this);
                Toast.makeText(EditActivity.this, R.string.saved, Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        buildColors();
        refresh();
    }

    private void buildColors() {
        colors.removeAllViews();
        float d = getResources().getDisplayMetrics().density;
        int box = Math.round(44f * d);
        int gap = Math.round(10f * d);
        for (final int col : COLORS) {
            View v = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(box, box);
            lp.setMargins(0, 0, gap, 0);
            v.setLayoutParams(lp);
            boolean picked = col == cfg.color;
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(col);
            g.setStroke(Math.round(3f * d), picked ? 0xFFFFFFFF : 0xFF2A2A2A);
            v.setBackground(g);
            v.setAlpha(picked ? 1f : 0.4f);
            v.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View x) {
                    cfg.color = col;
                    buildColors();
                    refresh();
                }
            });
            colors.addView(v);
        }
    }

    private void refresh() {
        int[] wh = LedWidget.sizePx(this, AppWidgetManager.getInstance(this), id);
        preview.setImageBitmap(Render.render(this, cfg, wh[0], wh[1]));
        size.setEnabled(!cfg.auto);
        sizeLabel.setAlpha(cfg.auto ? 0.4f : 1f);
    }
}
