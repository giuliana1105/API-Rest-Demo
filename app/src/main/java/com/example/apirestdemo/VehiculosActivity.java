package com.utn.apirestdemo;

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

import com.google.android.material.appbar.MaterialToolbar;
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
 * VehiculosActivity - Gestiona los VEHÍCULOS de una Marca específica (Segunda tabla)
 */
public class VehiculosActivity extends AppCompatActivity {

    private static final String API_BASE_URL = "https://69f8c367f7044aa0103e7300.mockapi.io/vehiculos";
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private String marcaIdFiltrado;
    private String marcaNombre;

    private LinearLayout layoutMasterVehiculos;
    private ListView listViewVehiculos;
    private Button btnAgregarVehiculo;
    private ProgressBar progressBarVehiculos;

    private ScrollView layoutDetailVehiculos;
    private TextView tvDetailTitleVehiculos;
    private TextView tvIdValueVehiculo;
    private EditText etModelo;
    private EditText etAnio;
    private EditText etColor;
    private Button btnGuardarVehiculo;
    private Button btnCancelarVehiculo;
    private Button btnEliminarVehiculo;

    private List<Vehiculo> vehiculoList = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private List<String> displayList = new ArrayList<>();

    private String currentVehiculoId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehiculos);

        // Recuperar parámetros pasados desde MainActivity
        marcaIdFiltrado = getIntent().getStringExtra("MARCA_ID");
        marcaNombre = getIntent().getStringExtra("MARCA_NOMBRE");

        if (marcaIdFiltrado == null) {
            Toast.makeText(this, "Error: No se proporcionó la marca", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupListeners();
        cargarVehiculos();
    }

    @Override
    public void onBackPressed() {
        if (layoutDetailVehiculos.getVisibility() == View.VISIBLE) {
            mostrarMaestro();
        } else {
            super.onBackPressed();
        }
    }

    private void initViews() {
        MaterialToolbar toolbar = findViewById(R.id.toolbarVehiculos);
        toolbar.setTitle("Vehículos: " + (marcaNombre != null ? marcaNombre : ""));
        toolbar.setNavigationOnClickListener(v -> finish()); // Botón atrás de la toolbar

        layoutMasterVehiculos = findViewById(R.id.layoutMasterVehiculos);
        listViewVehiculos = findViewById(R.id.listViewVehiculos);
        btnAgregarVehiculo = findViewById(R.id.btnAgregarVehiculo);
        progressBarVehiculos = findViewById(R.id.progressBarVehiculos);

        layoutDetailVehiculos = findViewById(R.id.layoutDetailVehiculos);
        tvDetailTitleVehiculos = findViewById(R.id.tvDetailTitleVehiculos);
        tvIdValueVehiculo = findViewById(R.id.tvIdValueVehiculo);
        etModelo = findViewById(R.id.etModelo);
        etAnio = findViewById(R.id.etAnio);
        etColor = findViewById(R.id.etColor);
        btnGuardarVehiculo = findViewById(R.id.btnGuardarVehiculo);
        btnCancelarVehiculo = findViewById(R.id.btnCancelarVehiculo);
        btnEliminarVehiculo = findViewById(R.id.btnEliminarVehiculo);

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
        listViewVehiculos.setAdapter(adapter);
    }

    private void setupListeners() {
        listViewVehiculos.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < vehiculoList.size()) {
                mostrarDetalle(vehiculoList.get(position));
            }
        });

        btnAgregarVehiculo.setOnClickListener(v -> mostrarDetalleNuevo());
        btnGuardarVehiculo.setOnClickListener(v -> guardarVehiculo());
        btnCancelarVehiculo.setOnClickListener(v -> mostrarMaestro());
        btnEliminarVehiculo.setOnClickListener(v -> confirmarEliminacion());
    }

    private void mostrarMaestro() {
        layoutMasterVehiculos.setVisibility(View.VISIBLE);
        layoutDetailVehiculos.setVisibility(View.GONE);
        currentVehiculoId = null;
        limpiarFormulario();
        cargarVehiculos();
    }

    private void mostrarDetalleNuevo() {
        currentVehiculoId = null;
        limpiarFormulario();
        tvDetailTitleVehiculos.setText("Nuevo Vehículo");
        tvIdValueVehiculo.setVisibility(View.GONE);
        btnEliminarVehiculo.setVisibility(View.GONE);
        btnGuardarVehiculo.setText("Crear");

        layoutMasterVehiculos.setVisibility(View.GONE);
        layoutDetailVehiculos.setVisibility(View.VISIBLE);
    }

    private void mostrarDetalle(Vehiculo vehiculo) {
        currentVehiculoId = vehiculo.id;
        tvDetailTitleVehiculos.setText("Editar Vehículo");
        tvIdValueVehiculo.setVisibility(View.VISIBLE);
        tvIdValueVehiculo.setText(vehiculo.id);
        etModelo.setText(vehiculo.modelo);
        etAnio.setText(String.valueOf(vehiculo.anio));
        etColor.setText(vehiculo.color);
        
        btnEliminarVehiculo.setVisibility(View.VISIBLE);
        btnGuardarVehiculo.setText("Actualizar");

        layoutMasterVehiculos.setVisibility(View.GONE);
        layoutDetailVehiculos.setVisibility(View.VISIBLE);
    }

    private void limpiarFormulario() {
        etModelo.setText("");
        etAnio.setText("");
        etColor.setText("");
        tvIdValueVehiculo.setText("");
        etModelo.setError(null);
        etAnio.setError(null);
        etColor.setError(null);
    }

    private void cargarVehiculos() {
        progressBarVehiculos.setVisibility(View.VISIBLE);
        
        // MockAPI permite filtrar por atributos con query params
        String url = API_BASE_URL + "?marcaId=" + marcaIdFiltrado;

        Request request = new Request.Builder().url(url).get().build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                mainHandler.post(() -> {
                    progressBarVehiculos.setVisibility(View.GONE);
                    Toast.makeText(VehiculosActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                final String responseBody = response.body() != null ? response.body().string() : "[]";

                mainHandler.post(() -> {
                    progressBarVehiculos.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        try {
                            Type listType = new TypeToken<List<Vehiculo>>() {}.getType();
                            vehiculoList = gson.fromJson(responseBody, listType);
                            if (vehiculoList == null) vehiculoList = new ArrayList<>();
                            actualizarListaVisual();
                        } catch (Exception e) {
                            Toast.makeText(VehiculosActivity.this, "Error procesando JSON", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(VehiculosActivity.this, "Error servidor", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void crearVehiculo(String modelo, int anio, String color) {
        progressBarVehiculos.setVisibility(View.VISIBLE);
        
        // IMPORTANTE: Se asigna automáticamente el ID de la marca actual
        Vehiculo nuevo = new Vehiculo(marcaIdFiltrado, modelo, anio, color);
        String jsonBody = gson.toJson(nuevo);
        RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);

        Request request = new Request.Builder().url(API_BASE_URL).post(body).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                mainHandler.post(() -> {
                    progressBarVehiculos.setVisibility(View.GONE);
                    Toast.makeText(VehiculosActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                mainHandler.post(() -> {
                    progressBarVehiculos.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        Toast.makeText(VehiculosActivity.this, "Creado exitosamente", Toast.LENGTH_SHORT).show();
                        mostrarMaestro();
                    }
                });
            }
        });
    }

    private void actualizarVehiculo(String id, String modelo, int anio, String color) {
        progressBarVehiculos.setVisibility(View.VISIBLE);

        Vehiculo actualizado = new Vehiculo(marcaIdFiltrado, modelo, anio, color);
        String jsonBody = gson.toJson(actualizado);
        RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);

        Request request = new Request.Builder().url(API_BASE_URL + "/" + id).put(body).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                mainHandler.post(() -> {
                    progressBarVehiculos.setVisibility(View.GONE);
                    Toast.makeText(VehiculosActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                mainHandler.post(() -> {
                    progressBarVehiculos.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        Toast.makeText(VehiculosActivity.this, "Actualizado exitosamente", Toast.LENGTH_SHORT).show();
                        mostrarMaestro();
                    }
                });
            }
        });
    }

    private void eliminarVehiculo(String id) {
        progressBarVehiculos.setVisibility(View.VISIBLE);

        Request request = new Request.Builder().url(API_BASE_URL + "/" + id).delete().build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                mainHandler.post(() -> {
                    progressBarVehiculos.setVisibility(View.GONE);
                    Toast.makeText(VehiculosActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                mainHandler.post(() -> {
                    progressBarVehiculos.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        Toast.makeText(VehiculosActivity.this, "Eliminado exitosamente", Toast.LENGTH_SHORT).show();
                        mostrarMaestro();
                    }
                });
            }
        });
    }

    private void guardarVehiculo() {
        String modelo = etModelo.getText().toString().trim();
        String anioStr = etAnio.getText().toString().trim();
        String color = etColor.getText().toString().trim();

        if (modelo.isEmpty()) {
            etModelo.setError("Obligatorio"); return;
        }
        if (anioStr.isEmpty()) {
            etAnio.setError("Obligatorio"); return;
        }
        int anio;
        try {
            anio = Integer.parseInt(anioStr);
        } catch (NumberFormatException e) {
            etAnio.setError("Inválido"); return;
        }
        if (color.isEmpty()) {
            etColor.setError("Obligatorio"); return;
        }

        if (currentVehiculoId == null) {
            crearVehiculo(modelo, anio, color);
        } else {
            actualizarVehiculo(currentVehiculoId, modelo, anio, color);
        }
    }

    private void confirmarEliminacion() {
        if (currentVehiculoId == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Confirmar")
                .setMessage("¿Desea eliminar este vehículo?")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarVehiculo(currentVehiculoId))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void actualizarListaVisual() {
        displayList.clear();
        for (Vehiculo v : vehiculoList) {
            displayList.add("ID: " + v.id + " | " + v.modelo + "\nAño: " + v.anio + " | Color: " + v.color);
        }
        adapter.notifyDataSetChanged();
    }
}
