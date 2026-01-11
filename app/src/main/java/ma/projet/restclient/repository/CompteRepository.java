package ma.projet.restclient.repository;

import java.util.List;

import ma.projet.restclient.api.CompteApi;
import ma.projet.restclient.config.ApiClient;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.entities.CompteXmlList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CompteRepository {

    private final boolean xmlMode;
    private final CompteApi api;

    public CompteRepository(boolean xmlMode) {
        this.xmlMode = xmlMode;
        this.api = (xmlMode ? ApiClient.xml() : ApiClient.json()).create(CompteApi.class);
    }

    public void fetchAll(Callback<List<Compte>> callback) {
        if (!xmlMode) {
            api.allJson().enqueue(callback);
            return;
        }

        api.allXml().enqueue(new Callback<CompteXmlList>() {
            @Override
            public void onResponse(Call<CompteXmlList> call, Response<CompteXmlList> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onResponse(null, Response.success(response.body().getItems()));
                } else {
                    callback.onResponse(null, Response.success(null));
                }
            }

            @Override
            public void onFailure(Call<CompteXmlList> call, Throwable t) {
                callback.onFailure(null, t);
            }
        });
    }

    public void add(Compte c, Callback<Compte> callback) {
        api.create(c).enqueue(callback);
    }

    public void edit(Long id, Compte c, Callback<Compte> callback) {
        api.update(id, c).enqueue(callback);
    }

    public void remove(Long id, Callback<Void> callback) {
        api.delete(id).enqueue(callback);
    }
}
