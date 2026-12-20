package pk.edu.uni.fittrack;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class ResultActivity extends AppCompatActivity {

    // Keys used to pass data between activities
    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_BMI = "bmi";
    public static final String EXTRA_CATEGORY = "category";
    public static final String EXTRA_COLOR = "color";
    public static final String EXTRA_MIN = "min_weight";
    public static final String EXTRA_MAX = "max_weight";
    public static final String EXTRA_WATER = "water";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Back arrow in the action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Receive the data sent with putExtra()
        Intent intent = getIntent();
        String name = intent.getStringExtra(EXTRA_NAME);
        double bmi = intent.getDoubleExtra(EXTRA_BMI, 0);
        String category = intent.getStringExtra(EXTRA_CATEGORY);
        int colorRes = intent.getIntExtra(EXTRA_COLOR, R.color.normal);
        double minWeight = intent.getDoubleExtra(EXTRA_MIN, 0);
        double maxWeight = intent.getDoubleExtra(EXTRA_MAX, 0);
        double water = intent.getDoubleExtra(EXTRA_WATER, 0);

        TextView tvName = findViewById(R.id.tvName);
        TextView tvBmi = findViewById(R.id.tvBmi);
        TextView tvCategory = findViewById(R.id.tvCategory);
        TextView tvRange = findViewById(R.id.tvRange);
        TextView tvWater = findViewById(R.id.tvWater);
        Button btnTips = findViewById(R.id.btnTips);
        Button btnShare = findViewById(R.id.btnShare);
        Button btnRecalculate = findViewById(R.id.btnRecalculate);

        String bmiText = String.format(Locale.US, "%.1f", bmi);
        int color = ContextCompat.getColor(this, colorRes);

        tvName.setText(getString(R.string.result_greeting, name));
        tvBmi.setText(bmiText);
        tvBmi.setTextColor(color);
        tvCategory.setText(category);
        tvCategory.setBackgroundTintList(ColorStateList.valueOf(color));
        tvRange.setText(getString(R.string.value_range,
                String.format(Locale.US, "%.1f", minWeight),
                String.format(Locale.US, "%.1f", maxWeight)));
        tvWater.setText(getString(R.string.value_water,
                String.format(Locale.US, "%.1f", water)));

        // Go back to MainActivity and open the Tips tab
        btnTips.setOnClickListener(v -> {
            Intent tipsIntent = new Intent(this, MainActivity.class);
            tipsIntent.putExtra(MainActivity.EXTRA_OPEN_TAB, "tips");
            tipsIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(tipsIntent);
            finish();
        });

        // Implicit intent: share the result as plain text
        btnShare.setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT,
                    getString(R.string.share_text, bmiText, category));
            startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
        });

        // Close this screen; the calculator is still behind it
        btnRecalculate.setOnClickListener(v -> finish());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
