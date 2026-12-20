package pk.edu.uni.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

public class CalculatorFragment extends Fragment {

    private EditText etName, etAge, etHeight, etWeight;
    private RadioGroup rgGender;
    private Spinner spActivity;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calculator, container, false);

        etName = view.findViewById(R.id.etName);
        etAge = view.findViewById(R.id.etAge);
        etHeight = view.findViewById(R.id.etHeight);
        etWeight = view.findViewById(R.id.etWeight);
        rgGender = view.findViewById(R.id.rgGender);
        spActivity = view.findViewById(R.id.spActivity);
        Button btnCalculate = view.findViewById(R.id.btnCalculate);
        Button btnReset = view.findViewById(R.id.btnReset);

        // Fill the spinner from the string-array resource
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.activity_levels,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spActivity.setAdapter(adapter);

        // Restore the entered data after a screen rotation
        if (savedInstanceState != null) {
            etName.setText(savedInstanceState.getString("name", ""));
            etAge.setText(savedInstanceState.getString("age", ""));
            etHeight.setText(savedInstanceState.getString("height", ""));
            etWeight.setText(savedInstanceState.getString("weight", ""));
            int genderId = savedInstanceState.getInt("gender", -1);
            if (genderId != -1) {
                rgGender.check(genderId);
            }
            spActivity.setSelection(savedInstanceState.getInt("activity", 0));
        }

        btnCalculate.setOnClickListener(v -> calculate());
        btnReset.setOnClickListener(v -> confirmReset());

        return view;
    }

    /** Saves the form values before the screen is rotated. */
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("name", etName.getText().toString());
        outState.putString("age", etAge.getText().toString());
        outState.putString("height", etHeight.getText().toString());
        outState.putString("weight", etWeight.getText().toString());
        outState.putInt("gender", rgGender.getCheckedRadioButtonId());
        outState.putInt("activity", spActivity.getSelectedItemPosition());
    }

    /** Validates the form, calculates everything and opens ResultActivity. */
    private void calculate() {
        if (!validateInputs()) {
            return;
        }

        String name = etName.getText().toString().trim();
        double heightM = parseValue(etHeight) / 100;
        double weight = parseValue(etWeight);

        double bmi = weight / (heightM * heightM);
        double minWeight = 18.5 * heightM * heightM;
        double maxWeight = 24.9 * heightM * heightM;

        // Water = weight x 35 ml, plus 500 ml for High activity (spinner position 2)
        double waterLitres = weight * 35 / 1000;
        if (spActivity.getSelectedItemPosition() == 2) {
            waterLitres += 0.5;
        }

        String category = getCategory(bmi);

        // Used by the Tips tab and the water reminder
        MainActivity main = (MainActivity) requireActivity();
        main.setLastCategory(category);
        main.setLastName(name);

        // Pass all results to ResultActivity with putExtra()
        Intent intent = new Intent(requireContext(), ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_NAME, name);
        intent.putExtra(ResultActivity.EXTRA_BMI, bmi);
        intent.putExtra(ResultActivity.EXTRA_CATEGORY, category);
        intent.putExtra(ResultActivity.EXTRA_COLOR, getCategoryColor(bmi));
        intent.putExtra(ResultActivity.EXTRA_MIN, minWeight);
        intent.putExtra(ResultActivity.EXTRA_MAX, maxWeight);
        intent.putExtra(ResultActivity.EXTRA_WATER, waterLitres);
        startActivity(intent);
    }

    /** Checks every field; shows setError() or a Toast. Returns true if all valid. */
    private boolean validateInputs() {
        boolean valid = true;

        if (etName.getText().toString().trim().isEmpty()) {
            etName.setError(getString(R.string.err_name));
            valid = false;
        }

        double age = parseValue(etAge);
        if (age < 5 || age > 100) {
            etAge.setError(getString(R.string.err_age));
            valid = false;
        }

        double height = parseValue(etHeight);
        if (height < 50 || height > 250) {
            etHeight.setError(getString(R.string.err_height));
            valid = false;
        }

        double weight = parseValue(etWeight);
        if (weight < 10 || weight > 300) {
            etWeight.setError(getString(R.string.err_weight));
            valid = false;
        }

        if (rgGender.getCheckedRadioButtonId() == -1) {
            Toast.makeText(requireContext(), R.string.err_gender,
                    Toast.LENGTH_SHORT).show();
            valid = false;
        }

        return valid;
    }

    /** Returns the number typed in the EditText, or -1 if empty or invalid. */
    private double parseValue(EditText editText) {
        try {
            return Double.parseDouble(editText.getText().toString().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** BMI ranges: below 18.5, 18.5-24.9, 25-29.9, 30 and above. */
    private String getCategory(double bmi) {
        if (bmi < 18.5) {
            return getString(R.string.cat_underweight);
        } else if (bmi < 25) {
            return getString(R.string.cat_normal);
        } else if (bmi < 30) {
            return getString(R.string.cat_overweight);
        } else {
            return getString(R.string.cat_obese);
        }
    }

    /** Colour resource for the category: blue, green, orange, red. */
    private int getCategoryColor(double bmi) {
        if (bmi < 18.5) {
            return R.color.underweight;
        } else if (bmi < 25) {
            return R.color.normal;
        } else if (bmi < 30) {
            return R.color.overweight;
        } else {
            return R.color.obese;
        }
    }

    /** Asks for confirmation, then clears the form. */
    private void confirmReset() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_reset_title)
                .setMessage(R.string.dialog_reset_msg)
                .setPositiveButton(R.string.dialog_yes, (dialog, which) -> clearForm())
                .setNegativeButton(R.string.dialog_no, null)
                .show();
    }

    private void clearForm() {
        etName.setText("");
        etAge.setText("");
        etHeight.setText("");
        etWeight.setText("");
        rgGender.clearCheck();
        spActivity.setSelection(0);
        etName.requestFocus();
    }
}
