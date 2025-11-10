package com.example.weatherapp;

import android.graphics.drawable.Drawable;
import android.media.Image;
import android.os.Bundle;
import android.text.Layout;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {
    private FrameLayout flFrameLayout;
    private TextView tvCityName, tvTemperatureText, tvHumidityText, tvWindText, tvDescriptionText;
    private ImageView ivHumidityIcon, ivWeatherIcon, ivWeatherBackground;
    private Button btnSubmit;
    private EditText etCityNameInput;

    private String API_KEY = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        API_KEY=getApiKey();

        tvCityName = findViewById(R.id.tvCityName);
        tvTemperatureText = findViewById(R.id.tvTemperatureText);
        tvHumidityText = findViewById(R.id.tvHumidityText);
        tvWindText = findViewById(R.id.tvWindText);
        tvDescriptionText = findViewById(R.id.tvDescriptionText);
        ivHumidityIcon = findViewById(R.id.ivHumidityIcon);
        ivWeatherIcon = findViewById(R.id.ivWeatherIcon);
        //ivWeatherBackground = findViewById(R.id.ivWeatherBackground);
        btnSubmit = findViewById(R.id.btnSubmit);
        etCityNameInput = findViewById(R.id.etCityNameInput);
        flFrameLayout = findViewById(R.id.flWeatherLayout);

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String cityName = etCityNameInput.getText().toString().trim();
                if (!cityName.isEmpty()) {
                    FetchWeatherData(cityName);
//
                } else {
                    etCityNameInput.setError("Introduce una ciudad");
                }
            }
        });

        FetchWeatherData("Spain");
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
    }

    private void FetchWeatherData(String cityName) {
        String url = "https:api.openweathermap.org/data/2.5/weather?q=" + cityName + "&appid=" + API_KEY + "&units=metric";
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() ->
                {
                    OkHttpClient client = new OkHttpClient();
                    Request request = new Request.Builder().url(url).build();

                    try {
                        Response response = client.newCall(request).execute();
                        String result = response.body().string();
                        runOnUiThread(() -> updateUI(result));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                }


        );
    }

    private void updateUI(String result) {
        if (result != null) {
            try {
                JSONObject jsonObject = new JSONObject(result);
                JSONObject main = jsonObject.getJSONObject("main");
                double temperature = main.getDouble("temp");
                double humidity = main.getDouble("humidity");
                double windSpeed = jsonObject.getJSONObject("wind").getDouble("speed");

                String description = jsonObject.getJSONArray("weather").getJSONObject(0).getString("description");
                String iconCode = jsonObject.getJSONArray("weather").getJSONObject(0).getString("icon");
                String resourceName = "ic_" + iconCode;
                int resId = getResources().getIdentifier(resourceName, "drawable", getPackageName());
                ivWeatherIcon.setImageResource(resId);

                tvCityName.setText(jsonObject.getString("name"));
                tvTemperatureText.setText(String.format("%.0f °C", temperature));
                tvHumidityText.setText(String.format("%.0f%%", humidity));
                tvWindText.setText(String.format("%.0f km/h", windSpeed));
                tvDescriptionText.setText(description);

                //setWeatherBackground(description);


            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void setWeatherBackground(String description) {
        description = description.toLowerCase();

        Map<String, Integer> barckgroundMap = new LinkedHashMap<>();
        barckgroundMap.put("clear", R.drawable.bg_clear);
        barckgroundMap.put("cloud", R.drawable.bg_cloud);
        barckgroundMap.put("rain", R.drawable.bg_rain);
        barckgroundMap.put("snow", R.drawable.bg_snow);
        barckgroundMap.put("thunder", R.drawable.bg_thunder);
        barckgroundMap.put("storm", R.drawable.bg_storm);

        boolean match = false;
        for (Map.Entry<String, Integer> entry : barckgroundMap.entrySet()) {
            if (description.contains(entry.getKey())) {
                ivWeatherIcon.setBackgroundResource(entry.getValue());
                match = true;
                break;
            }
        }if (!match) {
            ivWeatherIcon.setBackgroundResource(R.drawable.background2);
        }


    }

    private String getApiKey() {
        try (InputStream input = getAssets().open("secrets.properties")) {
            Properties props = new Properties();
            props.load(input);
            return props.getProperty("WEATHER_API_KEY", "");
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }
}
