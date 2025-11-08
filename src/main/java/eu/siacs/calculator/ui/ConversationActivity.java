package eu.siacs.calculator.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class ConversationActivity extends AppCompatActivity {

	public static boolean isPassSet=true;
	@Override
	protected void onCreate(@Nullable Bundle savedInstanceState) {

		super.onCreate(savedInstanceState);

          if(isPassSet){
			  startActivity(new Intent(this, CalculatorActivity.class));
			 // finish();
		  }else {
			  startActivity(new Intent(this, ConversationsActivity.class));
			  finish();
		  }


	}
}
