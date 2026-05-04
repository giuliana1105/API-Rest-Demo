package com.utn.apirestdemo;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * MainActivity - Gestiona las MARCAS (Primera tabla)
 *
 * API Base: https://69f8c367f7044aa0103e7300.mockapi.io/Marcas
 */
public class MainActivity extends AppCompatActivity {

    // ===================== CONSTANTES =====================
    private static final String API_BASE_URL = "https://69f8c367f7044aa0103e7300.mockapi.io/Marcas";
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");

    // ===================== CLIENTE HTTP Y GSON =====================
    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // ===================== VISTAS - MAESTRO =====================
    private LinearLayout layoutMaster;
    private ListView listViewMarcas;
    private Button btnAgregar;
    private ProgressBar progressBar;
    
    // Buscador
    private EditText etSearchId;
    private Button btnBuscarId;
    private Button btnEliminarId;
    private Button btnRefrescar;

    // ===================== VISTAS - DETALLE =====================
    private ScrollView layoutDetail;
    private TextView tvDetailTitle;
    private TextView tvIdLabel;
    private TextView tvIdValue;
    private EditText etNombre;
    private EditText etPais;
    private Button btnGuardar;
    private Button btnCancelar;
    private Button btnEliminar;
    private Button btnVerVehiculos;

    // ===================== DATOS =====================
    private List<Marca> marcaList = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private List<String> displayList = new ArrayList<>();

    // Estado actual: null = crear nuevo, valor = editando marca existente
    private String currentMarcaId = null;

    // ===================== CICLO DE VIDA =====================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupListeners();
        cargarMarcas();
    }

    @Override
    public void onBackPressed() {
        if (layoutDetail.getVisibility() == View.VISIBLE) {
            mostrarMaestro();
        } else {
            super.onBackPressed();
        }
    }

    // ===================== INICIALIZACIÓN =====================

    private void initViews() {
        // Maestro
        layoutMaster = findViewById(R.id.layoutMaster);
        listViewMarcas = findViewById(R.id.listViewMarcas);
        btnAgregar = findViewById(R.id.btnAgregar);
        progressBar = findViewById(R.id.progressBar);
        
        etSearchId = findViewById(R.id.etSearchId);
        btnBuscarId = findViewById(R.id.btnBuscarId);
        btnEliminarId = findViewById(R.id.btnEliminarId);
        btnRefrescar = findViewById(R.id.btnRefrescar);

        // Detalle
        layoutDetail = findViewById(R.id.layoutDetail);
        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvIdLabel = findViewById(R.id.tvIdLabel);
        tvIdValue = findViewById(R.id.tvIdValue);
        etNombre = findViewById(R.id.etNombre);
        etPais = findViewById(R.id.etPais);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnVerVehiculos = findViewById(R.id.btnVerVehiculos);

        // Configurar adaptador para la lista
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, displayList) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setPadding(24, 20, 24, 20);
                textView.setTextSize(15);
                return view;
            }
        };
        listViewMarcas.setAdapter(adapter);
    }

    private void setupListeners() {
        listViewMarcas.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < marcaList.size()) {
                mostrarDetalle(marcaList.get(position));
            }
        });

        btnAgregar.setOnClickListener(v -> mostrarDetalleNuevo());
        btnGuardar.setOnClickListener(v -> guardarMarca());
        btnCancelar.setOnClickListener(v -> mostrarMaestro());
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());
        
        btnBuscarId.setOnClickListener(v -> buscarMarcaPorId());
        btnEliminarId.setOnClickListener(v -> eliminarMarcaPorIdDesdeLista());
        
        btnRefrescar.setOnClickListener(v -> {
            etSearchId.setText("");
            cargarMarcas();
        });
        
        // NAVEGACIÓN A LA SEGUNDA TABLA
        btnVerVehiculos.setOnClickListener(v -> {
            if (currentMarcaId != null) {
                Intent intent = new Intent(MainActivity.this, VehiculosActivity.class);
                intent.putExtra("MARCA_ID", currentMarcaId);
                intent.putExtra("MARCA_NOMBRE", etNombre.getText().toString());
                startActivity(intent);
            }
        });
    }

    // ===================== NAVEGACIÓN MAESTRO-DETALLE =====================

    private void mostrarMaestro() {
        layoutMaster.setVisibility(View.VISIBLE);
        layoutDetail.setVisibility(View.GONE);
        currentMarcaId = null;
        limpiarFormulario();
        cargarMarcas(); // Refrescar lista al volver
    }

    private void mostrarDetalleNuevo() {
        currentMarcaId = null;
        limpiarFormulario();

        tvDetailTitle.setText("Nueva Marca");
        tvIdLabel.setVisibility(View.GONE);
        tvIdValue.setVisibility(View.GONE);
        btnEliminar.setVisibility(View.GONE);
        btnVerVehiculos.setVisibility(View.GONE);
        btnGuardar.setText("Crear");

        layoutMaster.setVisibility(View.GONE);
        layoutDetail.setVisibility(View.VISIBLE);
    }

    private void mostrarDetalle(Marca marca) {
        currentMarcaId = marca.id;

        tvDetailTitle.setText("Editar Marca");
        tvIdLabel.setVisibility(View.VISIBLE);
        tvIdValue.setVisibility(View.VISIBLE);
        tvIdValue.setText(marca.id);
        etNombre.setText(marca.nombre);
        etPais.setText(marca.pais);
        
        btnEliminar.setVisibility(View.VISIBLE);
        btnVerVehiculos.setVisibility(View.VISIBLE);
        btnGuardar.setText("Actualizar");

        layoutMaster.setVisibility(View.GONE);
        layoutDetail.setVisibility(View.VISIBLE);
    }

    private void limpiarFormulario() {
        etNombre.setText("");
        etPais.setText("");
        tvIdValue.setText("");
        etNombre.setError(null);
        etPais.setError(null);
    }

    // ===================== OPERACIONES CRUD =====================

    private void cargarMarcas() {
        progressBar.setVisibility(View.VISIBLE);

        Request request = new Request.Builder()
                .url(API_BASE_URL)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, "Error al cargar marcas: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                final String responseBody = response.body() != null ? response.body().string() : "[]";

                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);

                    if (response.isSuccessful()) {
                        try {
                            Type listType = new TypeToken<List<Marca>>() {}.getType();
                            marcaList = gson.fromJson(responseBody, listType);

                            if (marcaList == null) marcaList = new ArrayList<>();
                            actualizarListaVisual();
                        } catch (Exception e) {
                            Toast.makeText(MainActivity.this, "Error al procesar datos: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(MainActivity.this, "Error del servidor: " + response.code(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private void buscarMarcaPorId() {
        String idStr = etSearchId.getText().toString().trim();
        if (idStr.isEmpty()) {
            Toast.makeText(this, "Ingrese un ID", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        Request request = new Request.Builder()
                .url(API_BASE_URL + "/" + idStr)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                final String responseBody = response.body() != null ? response.body().string() : "";

                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);

                    if (response.isSuccessful()) {
                        try {
                            Marca marca = gson.fromJson(responseBody, Marca.class);
                            marcaList.clear();
                            if (marca != null) marcaList.add(marca);
                            actualizarListaVisual();
                        } catch (Exception e) {
                            Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    } else if (response.code() == 404) {
                        marcaList.clear();
                        actualizarListaVisual();
                        Toast.makeText(MainActivity.this, "No encontrada", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void crearMarca(String nombre, String pais) {
        progressBar.setVisibility(View.VISIBLE);

        Marca nuevaMarca = new Marca(nombre, pais);
        String jsonBody = gson.toJson(nuevaMarca);
        RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);

        Request request = new Request.Builder()
                .url(API_BASE_URL)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Creada exitosamente", Toast.LENGTH_SHORT).show();
                        mostrarMaestro();
                    } else {
                        Toast.makeText(MainActivity.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private void actualizarMarca(String id, String nombre, String pais) {
        progressBar.setVisibility(View.VISIBLE);

        Marca marcaActualizada = new Marca(nombre, pais);
        String jsonBody = gson.toJson(marcaActualizada);
        RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);

        Request request = new Request.Builder()
                .url(API_BASE_URL + "/" + id)
                .put(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Actualizada exitosamente", Toast.LENGTH_SHORT).show();
                        mostrarMaestro();
                    }
                });
            }
        });
    }

    private void eliminarMarca(String id, boolean volverAMaestro) {
        progressBar.setVisibility(View.VISIBLE);

        Request request = new Request.Builder()
                .url(API_BASE_URL + "/" + id)
                .delete()
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Eliminada exitosamente", Toast.LENGTH_SHORT).show();
                        if (volverAMaestro) mostrarMaestro();
                        else cargarMarcas();
                    }
                });
            }
        });
    }

    private void eliminarMarcaPorIdDesdeLista() {
        String idStr = etSearchId.getText().toString().trim();
        if (idStr.isEmpty()) {
            Toast.makeText(this, "Ingrese un ID", Toast.LENGTH_SHORT).show();
            return;
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Confirmar")
                .setMessage("¿Eliminar marca con ID " + idStr + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarMarca(idStr, false);
                    etSearchId.setText(""); 
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // ===================== LÓGICA DE NEGOCIO =====================

    private void guardarMarca() {
        String nombre = etNombre.getText().toString().trim();
        String pais = etPais.getText().toString().trim();

        if (nombre.isEmpty()) {
            etNombre.setError("Obligatorio");
            etNombre.requestFocus();
            return;
        }

        if (pais.isEmpty()) {
            etPais.setError("Obligatorio");
            etPais.requestFocus();
            return;
        }

        if (currentMarcaId == null) {
            crearMarca(nombre, pais);
        } else {
            actualizarMarca(currentMarcaId, nombre, pais);
        }
    }

    private void confirmarEliminacion() {
        if (currentMarcaId == null) return;

        new AlertDialog.Builder(this)
                .setTitle("Confirmar")
                .setMessage("¿Desea eliminar esta marca?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarMarca(currentMarcaId, true);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void actualizarListaVisual() {
        displayList.clear();
        for (Marca marca : marcaList) {
            displayList.add("ID: " + marca.id + " | " + marca.nombre + " (" + marca.pais + ")");
        }
        adapter.notifyDataSetChanged();
    }
}