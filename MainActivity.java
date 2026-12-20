package pk.edu.uni.fittrack;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_OPEN_TAB = "open_tab";

    private static final String KEY_CATEGORY = "last_category";
    private static final String KEY_NAME = "last_name";
    private static final String CHANNEL_ID = "water_reminder";
    private static final int NOTIFICATION_ID = 1;

    private BottomNavigationView bottomNav;
    // Details of the last calculation (used by the Tips tab and the reminder)
    private String lastCategory = "";
    private String lastName = "";
    // Set by ResultActivity; handled in onResume when fragments can be changed safely
    private boolean openTipsPending = false;

    // Asks for the notification permission (Android 13+)
    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            showWaterNotification();
                        } else {
                            Toast.makeText(this, R.string.toast_permission_denied,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        createNotificationChannel();

        bottomNav = findViewById(R.id.bottom_nav);

        // Switch the fragment when a tab is tapped
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_calculator) {
                loadFragment(new CalculatorFragment());
            } else if (id == R.id.nav_tips) {
                loadFragment(new TipsFragment());
            } else if (id == R.id.nav_about) {
                loadFragment(new AboutFragment());
            }
            return true;
        });

        if (savedInstanceState == null) {
            // First launch: show the calculator tab
            bottomNav.setSelectedItemId(R.id.nav_calculator);
        } else {
            lastCategory = savedInstanceState.getString(KEY_CATEGORY, "");
            lastName = savedInstanceState.getString(KEY_NAME, "");
        }
    }

    /** Replaces the current fragment inside the host activity. */
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    // ---------- Options menu ----------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_reset) {
            confirmReset();
            return true;
        } else if (id == R.id.menu_water) {
            requestWaterReminder();
            return true;
        } else if (id == R.id.menu_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** AlertDialog first; on Yes a fresh (empty) calculator is shown. */
    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_reset_title)
                .setMessage(R.string.dialog_reset_msg)
                .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                    loadFragment(new CalculatorFragment());
                    bottomNav.getMenu().findItem(R.id.nav_calculator).setChecked(true);
                })
                .setNegativeButton(R.string.dialog_no, null)
                .show();
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_about_title)
                .setMessage(R.string.dialog_about_msg)
                .setPositiveButton(R.string.dialog_ok, null)
                .show();
    }

    // ---------- Notification ----------

    /** A notification channel is required on Android 8.0 and above. */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription(getString(R.string.channel_desc));
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    /** Checks the BMI was calculated and the permission is granted (Android 13+). */
    private void requestWaterReminder() {
        if (lastName.isEmpty()) {
            Toast.makeText(this, R.string.toast_calculate_first,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            showWaterNotification();
        }
    }

    private void showWaterNotification() {
        // Tapping the notification opens the app
        Intent openApp = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, openApp,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(getString(R.string.notif_title))
                .setContentText(getString(R.string.notif_water, lastName))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, builder.build());
        } catch (SecurityException e) {
            Toast.makeText(this, R.string.toast_permission_denied,
                    Toast.LENGTH_SHORT).show();
        }
    }

    // ---------- Shared data and lifecycle ----------

    public String getLastCategory() {
        return lastCategory;
    }

    public void setLastCategory(String category) {
        lastCategory = category;
    }

    public void setLastName(String name) {
        lastName = name;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        // ResultActivity asks us to open the Tips tab
        if ("tips".equals(intent.getStringExtra(EXTRA_OPEN_TAB))) {
            openTipsPending = true;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (openTipsPending) {
            openTipsPending = false;
            if (bottomNav.getSelectedItemId() == R.id.nav_tips) {
                loadFragment(new TipsFragment());
            } else {
                bottomNav.setSelectedItemId(R.id.nav_tips);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_CATEGORY, lastCategory);
        outState.putString(KEY_NAME, lastName);
    }
}
