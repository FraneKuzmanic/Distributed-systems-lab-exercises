package hr.fer.rassus.client;

import hr.fer.rassus.client.models.Sensor;
import hr.fer.rassus.client.models.SensorReading;
import hr.fer.rassus.client.models.SensorRegisterRequest;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public class RetrofitConfig {
    private static final String SERVER_URL = "http://localhost:8090";
    private static Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(SERVER_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build();
    public interface SensorApi {
        @POST("/api/sensor/register")
        Call<Void> registerSensor(@Body SensorRegisterRequest request);

        @GET("/api/sensor/{id}/nearest")
        Call<Sensor> getNearestSensor(@Path("id") int sensorId);

        @POST("/api/reading/sensor/{id}")
        Call<Void> sendReading(@Path("id") int sensorId, @Body SensorReading request);

    }

    public static SensorApi getSensorApi() {
        return retrofit.create(SensorApi.class);
    }

}
