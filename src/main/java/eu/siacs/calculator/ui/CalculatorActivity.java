package eu.siacs.calculator.ui;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import eu.siacs.calculator.R;
import eu.siacs.calculator.ui.calculatorMain.MainFragment;
import eu.siacs.calculator.ui.calculatorMain.MyPagerAdapter;

public class CalculatorActivity extends AppCompatActivity {

    private ViewPager2 viewPager;

    //private ImageView pageIcon;






    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_calculator);



        setupToolbar();
        setupViewPager();

    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);


        ;

    }

    private void setupViewPager() {
        // WormDotsIndicator dotsIndicator = findViewById(R.id.dotsIndicator);
        viewPager = findViewById(R.id.view_pager_main);
        if (viewPager != null) {
            reduceDragSensitivity();
            List<Fragment> fragments = new ArrayList<>();
            fragments.add(MainFragment.newInstance());
            //fragments.add(ToolBoxFragment.newInstance());
            MyPagerAdapter pagerAdapter = new MyPagerAdapter(getSupportFragmentManager(), getLifecycle(), fragments);
            viewPager.setAdapter(pagerAdapter);

            //dotsIndicator.attachTo(viewPager);
        }
    }

    private void reduceDragSensitivity() {
        try {
            Field ff = ViewPager2.class.getDeclaredField("mRecyclerView");
            ff.setAccessible(true);
            RecyclerView recyclerView = (RecyclerView) ff.get(viewPager);
            Field touchSlopField = RecyclerView.class.getDeclaredField("mTouchSlop");
            touchSlopField.setAccessible(true);
            Integer touchSlop = (Integer) touchSlopField.get(recyclerView);
            if (touchSlop != null) {
                touchSlopField.set(recyclerView, touchSlop * 5);
            }
        } catch (Exception e) {
            Log.e("MainActivity", "Error reducing drag sensitivity", e);
        }
    }




}