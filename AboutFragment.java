package pk.edu.uni.fittrack;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AboutFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_about, container, false);

        Button btnWho = view.findViewById(R.id.btnWho);
        Button btnCall = view.findViewById(R.id.btnCall1122);

        // Implicit intent: open the WHO page in the browser
        btnWho.setOnClickListener(v -> {
            Intent browser = new Intent(Intent.ACTION_VIEW,
                    Uri.parse(getString(R.string.who_url)));
            startActivity(browser);
        });

        // Implicit intent: open the dialer with 1122 filled in (no permission needed)
        btnCall.setOnClickListener(v -> {
            Intent dial = new Intent(Intent.ACTION_DIAL,
                    Uri.parse("tel:" + getString(R.string.emergency_number)));
            startActivity(dial);
        });

        return view;
    }
}
