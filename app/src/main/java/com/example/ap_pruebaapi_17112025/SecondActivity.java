package com.example.ap_pruebaapi_17112025;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SecondActivity extends AppCompatActivity {
    // Campos del formulario para crear/editar productos
    private EditText etIdEmpresa, etProducto, etPrecio, etUnidadMedida, etCategoria;

    private Button btnGuardar, btnCargar;
    private ListView listView;

    // Datos
    private ArrayList<Producto> listaProductos;
    private ProductoAdapter adapter;
    private final String apiUrl = "http://demoapi.somee.com/api/productos";
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_second);

        // Habilitar scroll explícitamente
        ScrollView scrollView = findViewById(R.id.scrollView);
        if (scrollView != null) {
            scrollView.setScrollbarFadingEnabled(false);
            scrollView.setVerticalScrollBarEnabled(true);
        }

        initViews();
        setupListView();

        // Botón para GUARDAR producto (POST)
        btnGuardar.setOnClickListener(v -> guardarProducto());

        // Botón para CARGAR productos desde la API (GET)
        btnCargar.setOnClickListener(v -> cargarProductos());

        // Click en item de la lista: muestra el detalle en los campos de arriba para editar
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Producto productoSeleccionado = listaProductos.get(position);
            mostrarDetalleProducto(productoSeleccionado);
        });
    }

    private void initViews() {
        etIdEmpresa = findViewById(R.id.etIdEmpresa);
        etProducto = findViewById(R.id.etProducto);
        etPrecio = findViewById(R.id.etPrecio);
        etUnidadMedida = findViewById(R.id.etUnidadMedida);
        etCategoria = findViewById(R.id.etCategoria);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnCargar = findViewById(R.id.btnCargar);
        listView = findViewById(R.id.listView);
    }

    private void setupListView() {
        listaProductos = new ArrayList<>();
        adapter = new ProductoAdapter(this, listaProductos);
        listView.setAdapter(adapter);
    }

    private void cargarProductos() {
        executorService.execute(() -> {
            HttpURLConnection con = null;
            BufferedReader reader = null;
            try {
                URL url = new URL(apiUrl);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("GET");

                reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                StringBuilder respuesta = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    respuesta.append(linea);
                }

                // Parsear JSON
                JSONArray array = new JSONArray(respuesta.toString());
                ArrayList<Producto> nuevos = new ArrayList<>();
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    Producto p = new Producto();
                    p.setIdProducto(obj.optInt("idProducto", 0));
                    p.setIdEmpresa(obj.optInt("idEmpresa", 0));
                    p.setProducto1(obj.optString("producto1", ""));
                    p.setPrecio(obj.optDouble("precio", 0.0));
                    p.setUnidadMedida(obj.optString("unidadMedida", ""));
                    p.setCategoria(obj.optString("categoria", ""));
                    nuevos.add(p);
                }

                // Ordenar para que el producto más nuevo (mayor idProducto) aparezca primero
                Collections.sort(nuevos, new Comparator<Producto>() {
                    @Override
                    public int compare(Producto a, Producto b) {
                        return Integer.compare(b.getIdProducto(), a.getIdProducto());
                    }
                });

                runOnUiThread(() -> {
                    listaProductos.clear();
                    listaProductos.addAll(nuevos);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(SecondActivity.this, "Productos cargados desde la API", Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(SecondActivity.this, "Error al cargar productos", Toast.LENGTH_SHORT).show()
                );
            } finally {
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (Exception ignored) {
                    }
                }
                if (con != null) {
                    con.disconnect();
                }
            }
        });
    }

    /**
     * Muestra los datos del producto seleccionado en los campos del formulario.
     */
    private void mostrarDetalleProducto(Producto producto) {
        etIdEmpresa.setText(String.valueOf(producto.getIdEmpresa()));
        etProducto.setText(producto.getProducto1());
        etPrecio.setText(String.format("%.2f", producto.getPrecio()));
        etUnidadMedida.setText(producto.getUnidadMedida());
        etCategoria.setText(producto.getCategoria());
    }

    /**
     * Guarda un nuevo producto usando el método POST.
     */
    private void guardarProducto() {
        // Validar que los campos no estén vacíos
        String idEmpresa = etIdEmpresa.getText().toString().trim();
        String producto = etProducto.getText().toString().trim();
        String precio = etPrecio.getText().toString().trim();
        String unidadMedida = etUnidadMedida.getText().toString().trim();
        String categoria = etCategoria.getText().toString().trim();

        if (idEmpresa.isEmpty() || producto.isEmpty() || precio.isEmpty() || 
            unidadMedida.isEmpty() || categoria.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1) Agregar el producto inmediatamente a la lista (para que el usuario lo vea al instante)
        try {
            Producto nuevo = new Producto();
            nuevo.setIdEmpresa(Integer.parseInt(idEmpresa));
            nuevo.setProducto1(producto);
            nuevo.setPrecio(Double.parseDouble(precio));
            nuevo.setUnidadMedida(unidadMedida);
            nuevo.setCategoria(categoria);

            listaProductos.add(nuevo);
            adapter.notifyDataSetChanged();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Precio o ID Empresa inválido", Toast.LENGTH_LONG).show();
            return;
        }

        // Mensaje de éxito inmediato
        Toast.makeText(this, "Producto agregado exitosamente", Toast.LENGTH_LONG).show();
        limpiarFormulario();

        executorService.execute(() -> {
            HttpURLConnection con = null;
            try {
                URL url = new URL(apiUrl);
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json; utf-8");
                con.setRequestProperty("Accept", "application/json");
                con.setDoOutput(true);

                // Crear JSON del producto
                JSONObject jsonProducto = new JSONObject();
                jsonProducto.put("idEmpresa", Integer.parseInt(idEmpresa));
                jsonProducto.put("producto1", producto);
                jsonProducto.put("precio", Double.parseDouble(precio));
                jsonProducto.put("unidadMedida", unidadMedida);
                jsonProducto.put("categoria", categoria);

                // 2) Enviar datos al backend (POST) de forma asíncrona
                byte[] input = jsonProducto.toString().getBytes("utf-8");
                con.getOutputStream().write(input, 0, input.length);

                // Leer respuesta
                int responseCode = con.getResponseCode();
                
                // Si hay error de servidor, solo mostramos un mensaje (la lista ya se actualizó localmente)
                if (responseCode < 200 || responseCode >= 300) {
                    runOnUiThread(() -> Toast.makeText(
                            SecondActivity.this,
                            "Advertencia: el servidor devolvió código " + responseCode,
                            Toast.LENGTH_LONG
                    ).show());
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                    Toast.makeText(SecondActivity.this, 
                        "Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            } finally {
                if (con != null) {
                    con.disconnect();
                }
            }
        });
    }

    /**
     * Limpia todos los campos del formulario.
     */
    private void limpiarFormulario() {
        etIdEmpresa.setText("");
        etProducto.setText("");
        etPrecio.setText("");
        etUnidadMedida.setText("");
        etCategoria.setText("");
    }
}

