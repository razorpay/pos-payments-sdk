package com.razorpay.pos.sdk.sample.cordova;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;

public class MainActivity extends Activity implements OnClickListener {
	Button btnNative, btnCordova, btnSettings;
	Intent intent = null;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);
		btnNative = (Button) findViewById(R.id.btnNative);
		btnNative.setOnClickListener(this);
		btnCordova = (Button) findViewById(R.id.btnCordova);
		btnCordova.setOnClickListener(this);
		btnSettings = (Button) findViewById(R.id.btnSettings);
		btnSettings.setOnClickListener(this);
	}

	@Override
	public void onClick(View v) {
		switch (v.getId()) {
		case R.id.btnNative:
			intent = new Intent(MainActivity.this,
					NativeSampleActivity.class);
			startActivity(intent);
			break;
		case R.id.btnCordova:
			intent = new Intent(MainActivity.this,
					CordovaSampleActivity.class);
			startActivity(intent);
			break;
		case R.id.btnSettings:
				intent = new Intent(MainActivity.this,
					Setting.class);
				startActivity(intent);
				break;
		default:
			break;
		}

	}

	@Override
	public void onBackPressed() {
		super.onBackPressed();
		finish();
	}

}
