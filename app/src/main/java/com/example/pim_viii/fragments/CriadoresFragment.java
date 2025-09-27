package com.example.pim_viii.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout; // Added

import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast; // Added

import com.example.pim_viii.R;
import com.example.pim_viii.models.Criador;
import com.example.pim_viii.services.NetworkService;
import com.example.pim_viii.ui.CriadorAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class CriadoresFragment extends Fragment implements CriadorAdapter.OnCriadorInteractionListener {

    private RecyclerView recyclerViewCriadores;
    private CriadorAdapter criadorAdapter;
    private List<Criador> listaDeCriadores;
    private FloatingActionButton fabAddCriador;
    private SwipeRefreshLayout swipeRefreshLayout;

    public CriadoresFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_criadores, container, false);

        recyclerViewCriadores = view.findViewById(R.id.recyclerViewCriadores);
        fabAddCriador = view.findViewById(R.id.fabAddCriador);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayoutCriadores); // Initialize SwipeRefreshLayout

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        listaDeCriadores = new ArrayList<>();

        criadorAdapter = new CriadorAdapter(getContext(), listaDeCriadores, this);

        recyclerViewCriadores.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewCriadores.setAdapter(criadorAdapter);

        fabAddCriador.setOnClickListener(v -> showAddCriadorDialog());

        // Setup for Pull-to-refresh
        swipeRefreshLayout.setOnRefreshListener(this::fetchCriadores);

        fetchCriadores(); // Initial data fetch
    }

    private void fetchCriadores() {
        swipeRefreshLayout.setRefreshing(true); // Show refresh indicator

        NetworkService.getApiService().getCriadores().enqueue(new Callback<List<Criador>>() {
            @Override
            public void onResponse(@NonNull Call<List<Criador>> call, @NonNull Response<List<Criador>> response) {
                swipeRefreshLayout.setRefreshing(false); // Hide refresh indicator
                if (response.isSuccessful() && response.body() != null) {
                    // Use the adapter's update method
                    criadorAdapter.updateCriadores(response.body());
                } else {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Erro ao buscar criadores: " + response.message(), Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Criador>> call, @NonNull Throwable t) {
                swipeRefreshLayout.setRefreshing(false); // Hide refresh indicator
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void showAddCriadorDialog() {
        if (getContext() == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Novo Criador");

        final EditText input = new EditText(getContext());
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint("Nome do Criador");
        builder.setView(input);

        builder.setPositiveButton("Salvar", (dialog, which) -> {
            String nomeCriador = input.getText().toString().trim();
            if (!nomeCriador.isEmpty()) {
                Criador novoCriador = new Criador();
                novoCriador.setNome(nomeCriador);
                createCriadorOnApi(novoCriador);
            } else {
                Toast.makeText(getContext(), "O nome não pode ser vazio.", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void createCriadorOnApi(Criador criador) {
        NetworkService.getApiService().createCriador(criador).enqueue(new Callback<Criador>() {
            @Override
            public void onResponse(@NonNull Call<Criador> call, @NonNull Response<Criador> response) {
                if (response.isSuccessful() && response.body() != null) {
                    criadorAdapter.addCriador(response.body()); // Add to adapter
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Criador adicionado!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Erro ao adicionar criador: " + response.message(), Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<Criador> call, @NonNull Throwable t) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Falha ao adicionar criador: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    @Override
    public void onCriadorSelected(Criador criador) {
        if (criador == null || getContext() == null) return;


        ConteudosFragment conteudosFragment = ConteudosFragment.newInstance(criador.getId(), criador.getNome());
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container_view, conteudosFragment) // Ensure this ID is in MainActivity's layout
                .addToBackStack(null) // Optional: Adds this transaction to the back stack
                .commit();
    }

    @Override
    public void onCriadorDeleteClicked(Criador criador) {
        if (getContext() == null) return;

        new AlertDialog.Builder(getContext())
                .setTitle("Excluir Criador")
                .setMessage("Tem certeza que deseja excluir \"" + criador.getNome() + "\"? Esta ação não pode ser desfeita.")
                .setPositiveButton("Excluir", (dialog, which) -> deleteCriadorOnApi(criador))
                .setNegativeButton("Cancelar", null)
                .setIcon(android.R.drawable.ic_dialog_alert) // Optional: adds a warning icon
                .show();
    }

    private void deleteCriadorOnApi(final Criador criador) {
        NetworkService.getApiService().deleteCriador(criador.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    criadorAdapter.removeCriador(criador); // Remove from adapter
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Criador \"" + criador.getNome() + "\" excluído.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Erro ao excluir criador: " + response.code() + " " + response.message(), Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Falha ao excluir criador: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
