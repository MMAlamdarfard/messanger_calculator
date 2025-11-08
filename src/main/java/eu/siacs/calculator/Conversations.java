package eu.siacs.calculator;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.DynamicColorsOptions;

import eu.siacs.calculator.services.XmppConnectionService;
import eu.siacs.calculator.ui.CalculatorActivity;
import eu.siacs.calculator.ui.XmppActivity;
import eu.siacs.calculator.utils.ExceptionHelper;

public class Conversations extends Application implements Application.ActivityLifecycleCallbacks {

    @SuppressLint("StaticFieldLeak")
    private static Context CONTEXT;
    private boolean FirstCapture=false;
    private int activityReferences = 0; // Tracks number of activities in foreground
    private boolean isActivityChangingConfigurations = false;
    public static Context getContext() {
        return Conversations.CONTEXT;
    }

   public static boolean shouldGoTOCalculator=true;

    public static boolean isAppAccount=false;
    public static boolean inApp=true;

    public boolean isEnable=false;
   public static XmppConnectionService xmppConnectionService;


    @Override

    public void onCreate() {
        super.onCreate();
        Log.d("DDDD", "on: ");
        registerActivityLifecycleCallbacks(this);
        CONTEXT = this.getApplicationContext();

        ExceptionHelper.init(getApplicationContext());
        applyThemeSettings();
    }

    public void applyThemeSettings() {
        final var sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        if (sharedPreferences == null) {
            return;
        }
        applyThemeSettings(sharedPreferences);
    }

    private void applyThemeSettings(final SharedPreferences sharedPreferences) {
        AppCompatDelegate.setDefaultNightMode(getDesiredNightMode(this, sharedPreferences));
        var dynamicColorsOptions =
                new DynamicColorsOptions.Builder()
                        .setPrecondition((activity, t) -> isDynamicColorsDesired(activity))
                        .build();
        DynamicColors.applyToActivitiesIfAvailable(this, dynamicColorsOptions);
    }

    public static int getDesiredNightMode(final Context context) {
        final var sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        if (sharedPreferences == null) {
            return AppCompatDelegate.getDefaultNightMode();
        }
        return getDesiredNightMode(context, sharedPreferences);
    }

    public static boolean isDynamicColorsDesired(final Context context) {
        final var preferences = PreferenceManager.getDefaultSharedPreferences(context);
        return preferences.getBoolean(AppSettings.DYNAMIC_COLORS, false);
    }

    private static int getDesiredNightMode(
            final Context context, final SharedPreferences sharedPreferences) {
        final String theme =
                sharedPreferences.getString(AppSettings.THEME, context.getString(R.string.theme));
        return getDesiredNightMode(theme);
    }

    public static int getDesiredNightMode(final String theme) {
        if ("automatic".equals(theme)) {
            return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        } else if ("light".equals(theme)) {
            return AppCompatDelegate.MODE_NIGHT_NO;
        } else {
            return AppCompatDelegate.MODE_NIGHT_YES;
        }
    }

    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {

    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {

//        if(activity instanceof XmppActivity){
//
//            XmppActivity  xmppActivity = (XmppActivity) activity;
//            xmppConnectionService= xmppActivity.xmppConnectionService;
//        }
//        if(activity instanceof CalculatorActivity){
//            if(xmppConnectionService!=null){
//                xmppConnectionService.disableAccount();
//                Log.d("TAGG", "onActivityStopped: "+isAppAccount);
//                isAppAccount=false;
//            }
//        }else{
//            if(xmppConnectionService!=null){
//                xmppConnectionService.EnableAllAccount();
//                Log.d("TAGG", "onActivityStopped: "+isAppAccount);
//                isAppAccount=false;
//            }
//        }
        Log.d("TAGGG", "onActivityStarted: "+xmppConnectionService);
        if (activityReferences == 0 && !isActivityChangingConfigurations && shouldGoTOCalculator) {


            // Check if FirstCapture is true and the activity wasn't started by sharing a file
            if (FirstCapture) {

                //if(activity instanceof XmppActivity && isAppAccount){
                   // xmppActivity = (XmppActivity) activity;
                    //xmppActivity.xmppConnectionService.EnableAllAccount();

               // }
                if(xmppConnectionService!=null &&isEnable){
                    xmppConnectionService.toggleForegroundService();
                    xmppConnectionService.disableAccount();
                    isEnable=false;
                }
               if(!(activity instanceof CalculatorActivity)){
                Intent calculatorIntent = new Intent(activity, CalculatorActivity.class);
                calculatorIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(calculatorIntent);
               }
                inApp=false;

            }
            else{

                FirstCapture = true;

            }
//            if(xmppConnectionService!=null ){
//                xmppConnectionService.EnableAllAccount();
//
//            }

        }else{



        }
        if((activity instanceof CalculatorActivity)){
            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.cancelAll(); // Clears all active notifications
            }
            if(xmppConnectionService!=null &&isEnable){
                xmppConnectionService.toggleForegroundService();
                xmppConnectionService.disableAccount();
                isEnable=false;
            }
        }
        else{
            if(xmppConnectionService!=null &&!isEnable){
                xmppConnectionService.toggleForegroundService();
                xmppConnectionService.EnableAllAccount();
                isEnable=true;
            }
        }
        shouldGoTOCalculator=true;
        activityReferences++;

    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {

    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {

    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
        //activity.getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);

        activityReferences--;
        isActivityChangingConfigurations = activity.isChangingConfigurations() ;
        Log.d("TAGG", "onActivityStopped: ");Log.d("TAGG", "onActivityStopped: ");
        if (activityReferences == 0 && !isActivityChangingConfigurations) {

            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.cancelAll(); // Clears all active notifications
            }
            if((xmppConnectionService!=null &&isEnable)){
                xmppConnectionService.toggleForegroundService();
                xmppConnectionService.disableAccount();
                isEnable=false;
            }
          inApp  =false;


        }
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle o){
    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {

    }
}