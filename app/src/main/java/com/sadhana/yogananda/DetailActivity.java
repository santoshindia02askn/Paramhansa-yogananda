package com.sadhana.yogananda;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import com.example.paramahansayogananda.R;

public class DetailActivity extends Activity {

    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_SUBTITLE = "extra_subtitle";
    public static final String EXTRA_BADGE = "extra_badge";
    public static final String EXTRA_BODY = "extra_body";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvSubtitle = findViewById(R.id.tvDetailSubtitle);
        TextView tvBadge = findViewById(R.id.tvDetailBadge);
        TextView tvBody = findViewById(R.id.tvDetailBody);

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String subtitle = getIntent().getStringExtra(EXTRA_SUBTITLE);
        String badge = getIntent().getStringExtra(EXTRA_BADGE);
        String body = getIntent().getStringExtra(EXTRA_BODY);

        if (title != null) {
            tvTitle.setText(title);
        }
        if (subtitle != null) {
            tvSubtitle.setText(subtitle);
        }
        if (badge != null) {
            tvBadge.setText(badge);
        }
        if (body != null) {
            tvBody.setText(body);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
