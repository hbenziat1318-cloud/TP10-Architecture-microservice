package ma.projet.restclient.api;

import java.util.List;

import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.entities.CompteXmlList;
import retrofit2.Call;
import retrofit2.http.*;

public interface CompteApi {

    @GET("banque/comptes")
    @Headers("Accept: application/json")
    Call<List<Compte>> allJson();

    @GET("banque/comptes")
    @Headers("Accept: application/xml")
    Call<CompteXmlList> allXml();

    @POST("banque/comptes")
    Call<Compte> create(@Body Compte compte);

    @PUT("banque/comptes/{id}")
    Call<Compte> update(@Path("id") Long id, @Body Compte compte);

    @DELETE("banque/comptes/{id}")
    Call<Void> delete(@Path("id") Long id);
}
