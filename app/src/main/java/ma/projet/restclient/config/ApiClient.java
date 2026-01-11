package ma.projet.restclient.config;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.simplexml.SimpleXmlConverterFactory;

public class ApiClient {

    private static final String BASE_URL = "http://10.0.2.2:8082/";
    private static Retrofit JSON;
    private static Retrofit XML;

    public static Retrofit json() {
        if (JSON == null) {
            JSON = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return JSON;
    }

    public static Retrofit xml() {
        if (XML == null) {
            XML = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(SimpleXmlConverterFactory.createNonStrict())
                    .build();
        }
        return XML;
    }
}
