package com.example.pim_viii.fragments;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.provider.OpenableColumns;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.pim_viii.R;
import com.example.pim_viii.models.ApiResponse;
import com.example.pim_viii.models.Conteudo;
import com.example.pim_viii.models.Criador;
import com.example.pim_viii.services.NetworkService;
import com.example.pim_viii.ui.ConteudoAdapter;
import com.example.pim_viii.ui.MediaPlayerActivity;
import com.example.pim_viii.utils.Constants;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ConteudosFragment extends Fragment implements ConteudoAdapter.OnConteudoInteractionListener {

    private static final String TAG = "ConteudosFragment";
    private static final String ARG_CRIADOR_ID = "criador_id";
    private static final String ARG_CRIADOR_NOME = "criador_nome";

    private int criadorId;
    private String criadorNome;

    private RecyclerView recyclerViewConteudos;
    private ConteudoAdapter conteudoAdapter;
    private List<Conteudo> listaDeConteudos;
    private FloatingActionButton fabAddConteudo;
    private TextView tvCriadorSelecionado;
    private SwipeRefreshLayout swipeRefreshLayoutConteudos;

    private ActivityResultLauncher<Intent> filePickerLauncher;
    private Uri selectedFileUri;
    private TextView tvSelectedFileNameDialog;

    public ConteudosFragment() {
        // Required empty public constructor
    }

    public static ConteudosFragment newInstance(int criadorId, String criadorNome) {
        ConteudosFragment fragment = new ConteudosFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_CRIADOR_ID, criadorId);
        args.putString(ARG_CRIADOR_NOME, criadorNome);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            criadorId = getArguments().getInt(ARG_CRIADOR_ID);
            criadorNome = getArguments().getString(ARG_CRIADOR_NOME, "Criador");
        }

        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        selectedFileUri = result.getData().getData();
                        if (selectedFileUri != null && tvSelectedFileNameDialog != null) {
                            String fileName = getFileNameFromUri(selectedFileUri);
                            tvSelectedFileNameDialog.setText(fileName != null ? fileName : selectedFileUri.getPath());
                            tvSelectedFileNameDialog.setVisibility(View.VISIBLE);
                        }
                    }
                });
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_conteudos, container, false);
        tvCriadorSelecionado = view.findViewById(R.id.tvCriadorSelecionado);
        recyclerViewConteudos = view.findViewById(R.id.recyclerViewConteudos);
        fabAddConteudo = view.findViewById(R.id.fabAddConteudo);
        swipeRefreshLayoutConteudos = view.findViewById(R.id.swipeRefreshLayoutConteudos);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvCriadorSelecionado.setText("Conteúdos de: " + criadorNome);
        listaDeConteudos = new ArrayList<>();
        conteudoAdapter = new ConteudoAdapter(getContext(), listaDeConteudos, this);
        recyclerViewConteudos.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewConteudos.setAdapter(conteudoAdapter);
        fabAddConteudo.setOnClickListener(v -> showAddOrEditConteudoDialog(null));
        swipeRefreshLayoutConteudos.setOnRefreshListener(this::fetchConteudos);
        fetchConteudos();
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*"); // Allow all file types for selection
        String[] mimetypes = {"audio/*", "video/*"}; // More general audio/video types
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimetypes);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            filePickerLauncher.launch(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error launching file picker", e);
            if (getContext() != null) {
                Toast.makeText(getContext(), "Não foi possível abrir o seletor de arquivos.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String getFileNameFromUri(Uri uri) {
        if (getContext() == null || uri == null) return null;
        String fileName = null;
        if (uri.getScheme() != null && uri.getScheme().equals("content")) {
            try (Cursor cursor = getContext().getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex);
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error getting file name from URI (content scheme)", e);
            }
        }
        if (fileName == null) {
            fileName = uri.getLastPathSegment();
            // Basic sanitization for file name from path segment
            if (fileName != null) {
                fileName = fileName.substring(fileName.lastIndexOf('/') + 1);
            }
        }
        return fileName;
    }


    private void showAddOrEditConteudoDialog(@Nullable final Conteudo existingConteudo) {
        if (getContext() == null) return;
        selectedFileUri = null; // Reset for new dialog instance

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(existingConteudo == null ? "Novo Conteúdo" : "Editar Conteúdo");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);

        final EditText inputTitulo = new EditText(getContext());
        inputTitulo.setHint("Título do Conteúdo");
        inputTitulo.setInputType(InputType.TYPE_CLASS_TEXT);
        if (existingConteudo != null) inputTitulo.setText(existingConteudo.getTitulo());
        layout.addView(inputTitulo);

        final EditText inputTipo = new EditText(getContext());
        inputTipo.setHint("Tipo (ex: Vídeo, Áudio)");
        inputTipo.setInputType(InputType.TYPE_CLASS_TEXT);
        if (existingConteudo != null) inputTipo.setText(existingConteudo.getVarchar());
        layout.addView(inputTipo);

        Button btnSelectFile = new Button(getContext());
        btnSelectFile.setText("Selecionar Arquivo");
        btnSelectFile.setOnClickListener(v -> openFilePicker());
        layout.addView(btnSelectFile);

        tvSelectedFileNameDialog = new TextView(getContext());
        tvSelectedFileNameDialog.setPadding(0, 20, 0, 20);
        if (existingConteudo != null && existingConteudo.getArquivoPath() != null && !existingConteudo.getArquivoPath().isEmpty()) {
            String currentFileName = existingConteudo.getArquivoPath();
            // Try to display just the file name if it's a URL/path
            try {
                Uri pathUri = Uri.parse(currentFileName);
                String name = pathUri.getLastPathSegment();
                if (name != null && !name.isEmpty()) {
                    currentFileName = name;
                }
            } catch (Exception e) {
                 // Keep original if parsing fails
            }
            tvSelectedFileNameDialog.setText("Arquivo atual: " + currentFileName);
            tvSelectedFileNameDialog.setVisibility(View.VISIBLE);
        } else {
            tvSelectedFileNameDialog.setVisibility(View.GONE);
            tvSelectedFileNameDialog.setText(""); // Clear previous text
        }
        layout.addView(tvSelectedFileNameDialog);

        builder.setView(layout);

        builder.setPositiveButton("Salvar", (dialog, which) -> {
            String titulo = inputTitulo.getText().toString().trim();
            String tipo = inputTipo.getText().toString().trim();
            if (titulo.isEmpty() || tipo.isEmpty()) {
                Toast.makeText(getContext(), "Título e Tipo são obrigatórios.", Toast.LENGTH_SHORT).show();
                return;
            }

            Conteudo conteudo = existingConteudo == null ? new Conteudo() : existingConteudo;
            conteudo.setTitulo(titulo);
            conteudo.setVarchar(tipo);

            if (existingConteudo == null) {
                Criador criadorRef = new Criador(); // Create a shallow Criador reference for the request
                criadorRef.setId(criadorId);
                conteudo.setCriador(criadorRef); // This will also set criadorId due to the fix in Conteudo.java
                createConteudoOnApi(conteudo, selectedFileUri);
            } else {
                updateConteudoOnApi(conteudo, selectedFileUri);
            }
        });
        builder.setNegativeButton("Cancelar", (dialog, which) -> {
            selectedFileUri = null;
            if (tvSelectedFileNameDialog != null) tvSelectedFileNameDialog.setText("");
            dialog.cancel();
        });
        builder.show();
    }

    private void createConteudoOnApi(Conteudo conteudo, @Nullable Uri fileUriToUpload) {
        NetworkService.getApiService().createConteudo(conteudo).enqueue(new Callback<Conteudo>() {
            @Override
            public void onResponse(@NonNull Call<Conteudo> call, @NonNull Response<Conteudo> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Conteudo savedConteudo = response.body();
                    Toast.makeText(getContext(), "Conteúdo adicionado!", Toast.LENGTH_SHORT).show();
                    if (fileUriToUpload != null) {
                        uploadFileForConteudo(fileUriToUpload, savedConteudo); // Pass the newly created Conteudo
                    } else {
                        fetchConteudos();
                    }
                } else {
                    Toast.makeText(getContext(), "Erro ao adicionar: " + response.code() + " " + response.message(), Toast.LENGTH_LONG).show();
                }

                selectedFileUri = null;
                if (tvSelectedFileNameDialog != null) tvSelectedFileNameDialog.setText("");
            }

            @Override
            public void onFailure(@NonNull Call<Conteudo> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Falha ao adicionar: " + t.getMessage(), Toast.LENGTH_LONG).show();
                selectedFileUri = null;
                if (tvSelectedFileNameDialog != null) tvSelectedFileNameDialog.setText("");
            }
        });
    }

    private void updateConteudoOnApi(Conteudo conteudo, @Nullable Uri fileUriToUpload) {
        NetworkService.getApiService().updateConteudo(conteudo.getId(), conteudo).enqueue(new Callback<Conteudo>() {
            @Override
            public void onResponse(@NonNull Call<Conteudo> call, @NonNull Response<Conteudo> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Conteudo updatedConteudo = response.body();
                    Toast.makeText(getContext(), "Conteúdo atualizado!", Toast.LENGTH_SHORT).show();
                    if (fileUriToUpload != null) {
                        uploadFileForConteudo(fileUriToUpload, updatedConteudo);
                    } else {

                        fetchConteudos();
                    }
                } else {
                    Toast.makeText(getContext(), "Erro ao atualizar: " + response.code() + " " + response.message(), Toast.LENGTH_LONG).show();
                }

                selectedFileUri = null;
                if (tvSelectedFileNameDialog != null) tvSelectedFileNameDialog.setText("");
            }

            @Override
            public void onFailure(@NonNull Call<Conteudo> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Falha ao atualizar: " + t.getMessage(), Toast.LENGTH_LONG).show();
                selectedFileUri = null;
                if (tvSelectedFileNameDialog != null) tvSelectedFileNameDialog.setText("");
            }
        });
    }

    private void uploadFileForConteudo(Uri fileUri, Conteudo conteudoToUpdateWithFilePath) {
        if (getContext() == null || fileUri == null || conteudoToUpdateWithFilePath == null) {
            if (getContext() != null) Toast.makeText(getContext(), "Informação inválida para upload.", Toast.LENGTH_SHORT).show();
            return;
        }

        File tempFile = null;
        try {
            InputStream inputStream = getContext().getContentResolver().openInputStream(fileUri);
            if (inputStream == null) throw new Exception("InputStream is null for URI: " + fileUri.toString());

            String fileName = getFileNameFromUri(fileUri);
            if (fileName == null || fileName.isEmpty()) fileName = "upload_" + System.currentTimeMillis(); // More unique default

            tempFile = new File(getContext().getCacheDir(), fileName);
            try (OutputStream outputStream = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[4 * 1024];
                int read;
                while ((read = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, read);
                }
                outputStream.flush();
            }
            inputStream.close();

            String mimeType = getContext().getContentResolver().getType(fileUri);
            if (mimeType == null || mimeType.isEmpty()) {
                mimeType = "application/octet-stream";
            }

            RequestBody requestFile = RequestBody.create(MediaType.parse(mimeType), tempFile);

            MultipartBody.Part body = MultipartBody.Part.createFormData("arquivo", tempFile.getName(), requestFile);

            final File finalTempFile = tempFile;
            NetworkService.getApiService().uploadFile(conteudoToUpdateWithFilePath.getId(), body).enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        ApiResponse apiResponse = response.body();
                        Toast.makeText(getContext(), "Upload com sucesso: " + apiResponse.getMessage(), Toast.LENGTH_LONG).show();

                        if (apiResponse.getFilePath() != null && !apiResponse.getFilePath().isEmpty()) {
                            conteudoToUpdateWithFilePath.setArquivoPath(apiResponse.getFilePath());
                            NetworkService.getApiService().updateConteudo(conteudoToUpdateWithFilePath.getId(), conteudoToUpdateWithFilePath).enqueue(new Callback<Conteudo>() {
                                @Override
                                public void onResponse(@NonNull Call<Conteudo> call, @NonNull Response<Conteudo> updateResponse) {
                                    if (updateResponse.isSuccessful()) {
                                        Log.d(TAG, "Caminho do arquivo salvo no backend para Conteudo ID: " + conteudoToUpdateWithFilePath.getId());
                                    } else {
                                        Log.e(TAG, "Erro ao salvar caminho do arquivo no backend. Code: " + updateResponse.code());
                                    }
                                    fetchConteudos(); // Refresh the list from server to get the latest state
                                }
                                @Override
                                public void onFailure(@NonNull Call<Conteudo> call, @NonNull Throwable t) {
                                    Log.e(TAG, "Falha ao salvar caminho do arquivo no backend.", t);
                                    fetchConteudos(); // Still refresh
                                }
                            });
                        } else {
                             Log.w(TAG, "File upload successful, but API did not return a filePath.");
                            fetchConteudos();
                        }
                    } else {
                        String errorBodyStr = "";
                        try {
                            if (response.errorBody() != null) errorBodyStr = response.errorBody().string();
                        } catch (Exception e) { Log.e(TAG, "Error reading error body for upload failure", e); }
                        Log.e(TAG, "Erro no upload: " + response.code() + " " + response.message() + " Body: " + errorBodyStr);
                        Toast.makeText(getContext(), "Erro no upload: " + response.code(), Toast.LENGTH_LONG).show();
                        fetchConteudos();
                    }
                    if (finalTempFile != null && finalTempFile.exists()) {
                        finalTempFile.delete();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    Log.e(TAG, "Falha crítica no upload", t);
                    if (getContext() != null) Toast.makeText(getContext(), "Falha crítica no upload: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    if (finalTempFile != null && finalTempFile.exists()) {
                        finalTempFile.delete();
                    }
                    fetchConteudos();
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Erro ao preparar arquivo para upload", e);
            if (getContext() != null) Toast.makeText(getContext(), "Erro ao preparar arquivo: " + e.getMessage(), Toast.LENGTH_LONG).show();
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }


    private void fetchConteudos() {
        if (!isAdded() || getContext() == null) return;
        swipeRefreshLayoutConteudos.setRefreshing(true);
        if (criadorId == 0) {
            Toast.makeText(getContext(), "ID do Criador inválido.", Toast.LENGTH_SHORT).show();
            swipeRefreshLayoutConteudos.setRefreshing(false);
            return;
        }
        NetworkService.getApiService().getConteudosByCriador(criadorId).enqueue(new Callback<List<Conteudo>>() {
            @Override
            public void onResponse(@NonNull Call<List<Conteudo>> call, @NonNull Response<List<Conteudo>> response) {
                if (!isAdded() || getContext() == null) return;
                swipeRefreshLayoutConteudos.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    conteudoAdapter.updateConteudos(response.body());
                } else {
                    Log.e(TAG, "Erro ao buscar conteúdos: " + response.code() + " - " + response.message());
                    Toast.makeText(getContext(), "Erro ao buscar conteúdos: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<Conteudo>> call, @NonNull Throwable t) {
                if (!isAdded() || getContext() == null) return;
                swipeRefreshLayoutConteudos.setRefreshing(false);
                Log.e(TAG, "Falha na conexão ao buscar conteúdos", t);
                Toast.makeText(getContext(), "Falha na conexão ao buscar conteúdos.", Toast.LENGTH_LONG).show();
            }
        });
    }

    // --- ConteudoAdapter.OnConteudoInteractionListener Callbacks ---
    @Override
    public void onConteudoSelected(Conteudo conteudo) {
        if (getContext() == null) return;
        if (conteudo.getArquivoPath() == null || conteudo.getArquivoPath().isEmpty()) {
            Toast.makeText(getContext(), "Arquivo de mídia não disponível para este conteúdo.", Toast.LENGTH_SHORT).show();
            return;
        }

        String mediaUrl = conteudo.getArquivoPath();
        // Smartly combine with BASE_URL if it's not a full URL
        if (!(mediaUrl.toLowerCase().startsWith("http://") || mediaUrl.toLowerCase().startsWith("https://"))) {
            String baseUrl = Constants.BASE_URL; // e.g., "http://10.0.2.2:5011/"
            if (baseUrl.endsWith("/") && mediaUrl.startsWith("/")) {
                mediaUrl = baseUrl + mediaUrl.substring(1);
            } else if (!baseUrl.endsWith("/") && !mediaUrl.startsWith("/")) {
                mediaUrl = baseUrl + "/" + mediaUrl;
            } else {
                mediaUrl = baseUrl + mediaUrl; // Hope for the best
            }
        }
        
        Log.d(TAG, "Attempting to play media from URL: " + mediaUrl);

        Intent intent = new Intent(getContext(), MediaPlayerActivity.class);
        intent.putExtra(MediaPlayerActivity.EXTRA_MEDIA_URL, mediaUrl);
        intent.putExtra(MediaPlayerActivity.EXTRA_MEDIA_TITLE, conteudo.getTitulo());
        startActivity(intent);
    }

    @Override
    public void onConteudoEditClicked(Conteudo conteudo) {
        showAddOrEditConteudoDialog(conteudo);
    }

    @Override
    public void onConteudoDeleteClicked(final Conteudo conteudo) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("Excluir Conteúdo")
                .setMessage("Tem certeza que quer excluir \"" + conteudo.getTitulo() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> deleteConteudoOnApi(conteudo))
                .setNegativeButton("Cancelar", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void deleteConteudoOnApi(final Conteudo conteudo) {
        if (getContext() == null) return;
        NetworkService.getApiService().deleteConteudo(conteudo.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (!isAdded() || getContext() == null) return;
                if (response.isSuccessful()) {
                    conteudoAdapter.removeConteudo(conteudo); // Update UI
                    Toast.makeText(getContext(), "\"" + conteudo.getTitulo() + "\" excluído.", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e(TAG, "Erro ao excluir conteúdo: " + response.code() + " - " + response.message());
                    Toast.makeText(getContext(), "Erro ao excluir: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                if (!isAdded() || getContext() == null) return;
                Log.e(TAG, "Falha na conexão ao excluir conteúdo", t);
                Toast.makeText(getContext(), "Falha na conexão ao excluir.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
