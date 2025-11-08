package eu.siacs.calculator.ui.calculatorMain.calculator;

import static android.content.Context.MODE_PRIVATE;


import static eu.siacs.calculator.ui.calculatorMain.calculator.CalculatorUtils.highlightSpecialSymbols;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;

import eu.siacs.calculator.Conversations;
import eu.siacs.calculator.R;
import eu.siacs.calculator.ui.ConversationsActivity;
import eu.siacs.calculator.ui.calculatorMain.utils.TouchAnimation;


/**
 * @author 30415
 */
public class CalculatorFragment extends Fragment implements SharedPreferences.OnSharedPreferenceChangeListener
        , View.OnClickListener{
    private TextView inputView;
    private TextView outputView;
    SharedPreferences defaultSp, historySp;
    private boolean switched = false;

    private String password;
    private boolean ttsAvailable;
    private ColorStateList color;
    private boolean fromUser;

    private String getPassword="pas";
    private static final int[] BUTTON_IDS = {R.id.div, R.id.mul, R.id.sub, R.id.add, R.id.seven,
            R.id.eight, R.id.nine, R.id.brackets, R.id.four, R.id.five, R.id.six, R.id.inverse, R.id.delete,
            R.id.e, R.id.pi, R.id.factorial, R.id.time, R.id.SHOW_ALL, R.id.percentage, R.id.g,
            R.id.switchViews, R.id.sin, R.id.cos, R.id.tan, R.id.cot,
            R.id.three, R.id.two, R.id.one, R.id.dot, R.id.zero, R.id.equal, R.id.Clean};
    private CalculatorViewModel viewModel;
    private SharedPreferences sharedPreferences;
    public CalculatorFragment() {
    }

    public static CalculatorFragment newInstance() {
        return new CalculatorFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedPreferences = requireActivity().getSharedPreferences("PASSWORD", MODE_PRIVATE);
        password= sharedPreferences.getString(getPassword, null);
        viewModel = new ViewModelProvider(this).get(CalculatorViewModel.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_calculator, container, false);
    }

    @SuppressLint({"ClickableViewAccessibility", "SetTextI18n"})
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        defaultSp = PreferenceManager.getDefaultSharedPreferences(requireContext());
        defaultSp.registerOnSharedPreferenceChangeListener(this);
        historySp = requireActivity().getSharedPreferences("history", MODE_PRIVATE);

        // 初始化TextToSpeech对象


        inputView = view.findViewById(R.id.edit);
        outputView = view.findViewById(R.id.view);
        if(password==null){
            outputView.setText("please insert password ");
            Toast.makeText(requireContext(),"please insert password and click = ",Toast.LENGTH_LONG).show();
        }
        color = outputView.getTextColors();
        outputView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
               // Log.d("LLALL", "onTextChanged: "+password);
                if(password!=null){
                if(inputView.getText().toString().equals(password)){
                    startActivity(new Intent(requireActivity(), ConversationsActivity.class));
                    requireActivity().finish();
                    Conversations.inApp=true;

                }
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

                if (editable.toString().equals(getString(R.string.formatError)) || editable.toString().equals(getString(R.string.bigNum))) {
                    outputView.setTextColor(Color.RED);
                } else {
                    outputView.setTextColor(color);
                }
            }
        });

        for (int buttonId : BUTTON_IDS) {
            View view1 = view.findViewById(buttonId);
            if (null != view1) {
                view1.setHapticFeedbackEnabled(defaultSp.getBoolean("vib", false));
                view1.setOnClickListener(this);
                TouchAnimation touchAnimation = new TouchAnimation(view1);
                view1.setOnTouchListener(touchAnimation);
            }
        }

        updateSpeaker();

        getParentFragmentManager().setFragmentResultListener("requestKey", getViewLifecycleOwner(), (requestKey, bundle) -> {
            if (null != bundle.getString("select")) {
                String selected = bundle.getString("select");
                // 负数加括号
                if (selected != null && selected.contains("-")) {
                    selected = "(" + selected + ")";
                }
                String inputtedEquation = inputView.getText().toString();
                if (inputtedEquation.isEmpty()) {
                    // 输入框为空，直接显示点击的历史记录
                    inputView.setText(selected);
                } else {
                    char last = inputtedEquation.charAt(inputtedEquation.length() - 1);
                    if (last == '+' || last == '-' || last == '(' || last == '×' || last == '÷' || last == '^') {
                        inputView.setText(inputtedEquation + selected);
                    } else {
                        inputView.setText(inputtedEquation + "+" + selected);
                    }
                    boolean useDeg = defaultSp.getBoolean("mode", false);
                    Calculator formulaUtil1 = new Calculator(useDeg);
                    fromUser = false;
                    viewModel.handleEqualButton(inputView.getText().toString(), formulaUtil1, defaultSp, historySp, fromUser, getString(R.string.bigNum), getString(R.string.formatError));
                }
                highlightSpecialSymbols(inputView);
            }
        });

        viewModel.getInputTextState().observe(getViewLifecycleOwner(), input -> inputView.setText(input));
        viewModel.getOutputTextState().observe(getViewLifecycleOwner(), output -> outputView.setText(output));
    }


    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, @Nullable String s) {
        if ("vib".equals(s)) {
            for (int buttonId : BUTTON_IDS) {
                View view = requireView().findViewById(buttonId);
                if (view != null) {
                    view.setHapticFeedbackEnabled(defaultSp.getBoolean("vib", false));
                }
            }
        } else if ("scale".equals(s) || "mode".equals(s)) {
            String inputStr1 = inputView.getText().toString();
            //自动运算
            boolean useDeg = defaultSp.getBoolean("mode", false);
            if (!inputStr1.isEmpty()) {
                Calculator formulaUtil1 = new Calculator(useDeg);
                fromUser = false;
                viewModel.handleEqualButton(inputStr1, formulaUtil1, defaultSp, historySp, false, getString(R.string.bigNum), getString(R.string.formatError));
            }
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);


    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // 释放TextToSpeech资源

        defaultSp.unregisterOnSharedPreferenceChangeListener(this);
    }

    @SuppressLint({"UseCompatLoadingForDrawables", "SetTextI18n"})
    @Override
    public void onClick(View v) {

        boolean useDeg = defaultSp.getBoolean("mode", false);
        boolean canSpeak = defaultSp.getBoolean("voice", false);

        //获取输入
        String inputStr = inputView.getText().toString();
        Calculator formulaUtil = new Calculator(useDeg);

        try {
            if (v.getId() == R.id.equal && !inputStr.isEmpty()) {
                if(password==null){
                    password=inputStr;
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString(getPassword, inputStr); // Save a string
                      // Save a boolean
                    editor.apply();
                    inputView.setText("");
                    Toast.makeText(requireContext(), "please insert password again", Toast.LENGTH_SHORT).show();
                }else{
                    Log.d("LSL", "onClick: "+inputStr);
                    fromUser = true;
                    viewModel.handleEqualButton(inputStr, formulaUtil, defaultSp, historySp, true, getString(R.string.bigNum), getString(R.string.formatError));
                }

            } else if (v.getId() == R.id.Clean) {

                viewModel.handleCleanButton();
            } else if (v.getId() == R.id.factorial) {
                String fac = getString(R.string.factorial);
                String doubleFac = getString(R.string.double_factorial);
                viewModel.handleFactorial(inputStr, canSpeak, fac, doubleFac);
            } else if (v.getId() == R.id.delete) {
                viewModel.handleDeleteButton(inputStr);
            } else if (v.getId() == R.id.brackets) {

                viewModel.handleBracketsButton(inputStr);
            } else if (v.getId() == R.id.inverse) {

                viewModel.handleInverseButton(inputStr);
            } else if (v.getId() == R.id.switchViews) {
                View view = requireView();
                if (!switched) {
                    ((Button) view.findViewById(R.id.sin)).setText("sin⁻¹");
                    ((Button) view.findViewById(R.id.cos)).setText("cos⁻¹");
                    ((Button) view.findViewById(R.id.tan)).setText("tan⁻¹");
                    ((Button) view.findViewById(R.id.cot)).setText("cot⁻¹");
                    ((Button) view.findViewById(R.id.g)).setText("ln");
                    ((Button) view.findViewById(R.id.e)).setText("exp");
                } else {
                    ((Button) view.findViewById(R.id.sin)).setText("sin");
                    ((Button) view.findViewById(R.id.cos)).setText("cos");
                    ((Button) view.findViewById(R.id.tan)).setText("tan");
                    ((Button) view.findViewById(R.id.cot)).setText("cot");
                    ((Button) view.findViewById(R.id.g)).setText("log");
                    ((Button) view.findViewById(R.id.e)).setText("e");
                }
                switched = !switched;
            } else {
                viewModel.handleOtherButtons(v, inputStr, fromUser);
            }
            String inputStr1 = inputView.getText().toString();
            highlightSpecialSymbols(inputView);
            if (v.getId() != R.id.equal) {
                //自动运算
                if (!inputStr1.isEmpty()) {
                    Calculator formulaUtil1 = new Calculator(useDeg);
                    fromUser = false;
                    viewModel.handleEqualButton(inputStr1, formulaUtil1, defaultSp, historySp, false, getString(R.string.bigNum), getString(R.string.formatError));
                }
            }
        } catch (Exception e) {
            outputView.setText("");
        }
    }



    private void updateSpeaker() {
        try {
            ImageButton readoutButton = requireView().findViewById(R.id.speak);
            if (!ttsAvailable) {
                readoutButton.setVisibility(View.INVISIBLE);
            } else {
                readoutButton.setVisibility(View.VISIBLE);
                readoutButton.bringToFront();
                readoutButton.setOnClickListener(v -> {
                    if (!inputView.getText().toString().isEmpty() && !outputView.getText().toString().isEmpty()) {

                    }
                });
            }
        } catch (Exception e) {
            Log.e("updateSpeaker", e.toString());
        }
    }
}
