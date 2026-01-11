package ma.projet.restclient;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import ma.projet.restclient.adapter.CompteAdapter;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.repository.CompteRepository;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RadioGroup formatGroup;
    private FloatingActionButton fabAdd;

    private CompteAdapter adapter;
    private boolean xmlMode = false; // false=JSON, true=XML

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        formatGroup = findViewById(R.id.formatGroup);
        fabAdd = findViewById(R.id.fabAdd);

        adapter = new CompteAdapter(new CompteAdapter.OnActionListener() {
            @Override
            public void onEdit(Compte compte) {
                showCompteDialog(true, compte);
            }

            @Override
            public void onDelete(Compte compte) {
                confirmDelete(compte);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        formatGroup.setOnCheckedChangeListener((group, checkedId) -> {
            xmlMode = (checkedId == R.id.radioXml);
            loadComptes();
        });

        fabAdd.setOnClickListener(v -> showCompteDialog(false, null));

        loadComptes();
    }

    private void loadComptes() {
        CompteRepository repo = new CompteRepository(xmlMode);
        repo.fetchAll(new Callback<List<Compte>>() {
            @Override
            public void onResponse(Call<List<Compte>> call, Response<List<Compte>> response) {
                if (response.isSuccessful()) {
                    adapter.setData(response.body());
                } else {
                    toast("Erreur serveur: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Compte>> call, Throwable t) {
                toast("Connexion impossible: " + t.getMessage());
            }
        });
    }

    private void showCompteDialog(boolean editMode, Compte existing) {
        View view = getLayoutInflater().inflate(R.layout.dialog_compte, null);
        TextInputEditText etSolde = view.findViewById(R.id.etSolde);
        RadioGroup typeGroup = view.findViewById(R.id.typeGroup);

        if (editMode && existing != null) {
            etSolde.setText(String.valueOf(existing.getSolde()));
            if ("COURANT".equalsIgnoreCase(existing.getType())) {
                typeGroup.check(R.id.radioCourant);
            } else {
                typeGroup.check(R.id.radioEpargne);
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(editMode ? "Modifier compte" : "Ajouter compte")
                .setView(view)
                .setPositiveButton(editMode ? "Modifier" : "Ajouter", (d, which) -> {
                    String soldeStr = etSolde.getText() == null ? "" : etSolde.getText().toString().trim();
                    if (soldeStr.isEmpty()) {
                        toast("Solde obligatoire");
                        return;
                    }

                    double solde;
                    try {
                        solde = Double.parseDouble(soldeStr);
                    } catch (Exception e) {
                        toast("Solde invalide");
                        return;
                    }

                    String type = (typeGroup.getCheckedRadioButtonId() == R.id.radioCourant)
                            ? "COURANT" : "EPARGNE";

                    if (!editMode) {
                        addCompte(new Compte(null, solde, type, today()));
                    } else if (existing != null) {
                        existing.setSolde(solde);
                        existing.setType(type);
                        updateCompte(existing);
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void addCompte(Compte c) {
        CompteRepository repo = new CompteRepository(false); // POST en JSON
        repo.add(c, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    toast("Compte ajouté");
                    loadComptes();
                } else {
                    toast("Erreur ajout: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                toast("Erreur: " + t.getMessage());
            }
        });
    }

    private void updateCompte(Compte c) {
        CompteRepository repo = new CompteRepository(false); // PUT en JSON
        repo.edit(c.getId(), c, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    toast("Compte modifié");
                    loadComptes();
                } else {
                    toast("Erreur modification: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                toast("Erreur: " + t.getMessage());
            }
        });
    }

    private void confirmDelete(Compte c) {
        new AlertDialog.Builder(this)
                .setTitle("Suppression")
                .setMessage("Supprimer le compte ID=" + c.getId() + " ?")
                .setPositiveButton("Oui", (d, w) -> deleteCompte(c))
                .setNegativeButton("Non", null)
                .show();
    }

    private void deleteCompte(Compte c) {
        CompteRepository repo = new CompteRepository(false); // DELETE en JSON
        repo.remove(c.getId(), new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    toast("Compte supprimé");
                    loadComptes();
                } else {
                    toast("Erreur suppression: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                toast("Erreur: " + t.getMessage());
            }
        });
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(Calendar.getInstance().getTime());
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}
