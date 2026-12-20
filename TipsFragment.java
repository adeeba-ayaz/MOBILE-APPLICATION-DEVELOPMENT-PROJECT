package pk.edu.uni.fittrack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class TipsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tips, container, false);

        TextView tvTitle = view.findViewById(R.id.tvTipsTitle);
        LinearLayout tipsContainer = view.findViewById(R.id.tipsContainer);

        // Category of the last calculation, kept in MainActivity
        String category = ((MainActivity) requireActivity()).getLastCategory();
        int arrayId = getTipsArray(category);

        if (arrayId == 0) {
            // Nothing calculated yet
            tvTitle.setText(R.string.tips_empty);
        } else {
            tvTitle.setText(getString(R.string.tips_title, category));

            // One card per tip, loaded from the string-array resource
            String[] tips = getResources().getStringArray(arrayId);
            for (String tip : tips) {
                View card = inflater.inflate(R.layout.item_tip, tipsContainer, false);
                TextView tvTip = card.findViewById(R.id.tvTip);
                tvTip.setText(tip);
                tipsContainer.addView(card);
            }
        }

        return view;
    }

    /** Returns the tips array for the category, or 0 if no category yet. */
    private int getTipsArray(String category) {
        if (category.equals(getString(R.string.cat_underweight))) {
            return R.array.tips_underweight;
        } else if (category.equals(getString(R.string.cat_normal))) {
            return R.array.tips_normal;
        } else if (category.equals(getString(R.string.cat_overweight))) {
            return R.array.tips_overweight;
        } else if (category.equals(getString(R.string.cat_obese))) {
            return R.array.tips_obese;
        }
        return 0;
    }
}
