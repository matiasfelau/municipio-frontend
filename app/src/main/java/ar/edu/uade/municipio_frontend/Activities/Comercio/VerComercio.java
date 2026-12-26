package ar.edu.uade.municipio_frontend.Activities.Comercio;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

import ar.edu.uade.municipio_frontend.Activities.Denuncia.VerDenuncias;
import ar.edu.uade.municipio_frontend.Activities.Profesional.VerProfesionales;
import ar.edu.uade.municipio_frontend.Activities.Usuario.Empleado.EmpleadoIngreso;
import ar.edu.uade.municipio_frontend.Activities.Usuario.Invitado.InvitadoIngreso;
import ar.edu.uade.municipio_frontend.Activities.Usuario.Vecino.VecinoIngreso;
import ar.edu.uade.municipio_frontend.Database.Helpers.EmpleadoHelper;
import ar.edu.uade.municipio_frontend.Database.Helpers.InvitadoHelper;
import ar.edu.uade.municipio_frontend.Database.Helpers.VecinoHelper;
import ar.edu.uade.municipio_frontend.Models.Autenticacion;
import ar.edu.uade.municipio_frontend.Models.Comercio;
import ar.edu.uade.municipio_frontend.Models.Empleado;
import ar.edu.uade.municipio_frontend.Models.Vecino;
import ar.edu.uade.municipio_frontend.R;
import ar.edu.uade.municipio_frontend.Services.ComercioService;
import ar.edu.uade.municipio_frontend.Utilities.Adapter.AdapterCormercios;
import ar.edu.uade.municipio_frontend.Utilities.IdDescripcion;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class VerComercio extends AppCompatActivity {
    //inicializaciones
    EmpleadoHelper empleadoHelper;
    InvitadoHelper invitadoHelper;
    VecinoHelper vecinoHelper;
    ImageButton botonAgregar;
    ImageButton boton;
    Autenticacion autenticacion;
    Integer pagina;
    ImageButton botonCambiarPaginaIzquierda;
    ImageButton botonCambiarPaginaDerecha;
    TextView paginaActual;
    ListView listComercios;
    ImageButton botonCambiarPantallaDerecha;
    ImageButton botonCambiarPantallaIzquierda;
    List<Comercio> comercios;
    ArrayAdapter<Comercio> adapterComercio;
    Integer paginaActualInt = 1;
    int cantidadPaginas;

    @SuppressLint({"MissingInflatedId", "WrongViewCast"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_ver_comercios);

        vecinoHelper = new VecinoHelper(this);
        empleadoHelper = new EmpleadoHelper(this);
        invitadoHelper = new InvitadoHelper(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //instancias
        pagina = 1;

        botonAgregar = findViewById(R.id.botonAgregar);

        boton = findViewById(R.id.botonLogout);

        botonCambiarPantallaDerecha = findViewById(R.id.botonCambiarPantallaDerecha);

        botonCambiarPantallaIzquierda = findViewById(R.id.botonCambiarPantallaIzquierda);

        paginaActual = findViewById(R.id.textPaginaActual);

        botonCambiarPaginaDerecha = findViewById(R.id.botonCambiarPaginaDerecha);

        botonCambiarPaginaIzquierda = findViewById(R.id.botonCambiarPaginaIzquierda);

        listComercios = findViewById(R.id.listComercios);

        comercios = new ArrayList<>();

        autenticacion = new Autenticacion(
                getIntent().getStringExtra("token"),
                getIntent().getStringExtra("USUARIO"));


        adapterComercio = new AdapterCormercios(this, comercios);

        listComercios.setAdapter(adapterComercio);

        getPaginas();

        getComercios();

        //Listener

        listComercios.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                Comercio comercio = adapterComercio.getItem(position);

                Intent nuevaActividad = new Intent(VerComercio.this, ComercioParticular.class);

                nuevaActividad.putExtra("id", comercio.getIdComercio());

                nuevaActividad.putExtra("documento", getIntent().getStringExtra("documento"));

                nuevaActividad.putExtra("token", getIntent().getStringExtra("token"));

                nuevaActividad.putExtra("USUARIO", getIntent().getStringExtra("USUARIO"));

                startActivity(nuevaActividad);
            }


        });

        boton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarPopupSalir();
            }
        });

        botonCambiarPaginaDerecha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (paginaActualInt < cantidadPaginas) {
                    paginaActualInt++;
                    paginaActual.setText(String.valueOf(paginaActualInt));
                    getComercios();
                    botonCambiarPaginaIzquierda.setVisibility(View.VISIBLE);
                    if (paginaActualInt == cantidadPaginas) {
                        botonCambiarPaginaDerecha.setVisibility(View.INVISIBLE);
                    }
                }
            }
        });

        botonCambiarPaginaIzquierda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (paginaActualInt > 1) {
                    paginaActualInt--;
                    paginaActual.setText(String.valueOf(paginaActualInt));
                    getComercios();
                    botonCambiarPaginaDerecha.setVisibility(View.VISIBLE);
                    if (paginaActualInt == 1) {
                        botonCambiarPaginaIzquierda.setVisibility(View.INVISIBLE);
                    }
                }
            }
        });

        botonAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent nuevaActividad = new Intent(VerComercio.this, CrearComercio.class);
                nuevaActividad.putExtra("documento", getIntent().getStringExtra("documento"));

                nuevaActividad.putExtra("token", getIntent().getStringExtra("token"));

                nuevaActividad.putExtra("USUARIO", getIntent().getStringExtra("USUARIO"));

                startActivity(nuevaActividad);
            }
        });

        botonCambiarPantallaDerecha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent nuevaActividad = new Intent(VerComercio.this, VerProfesionales.class);
                nuevaActividad.putExtra("documento", getIntent().getStringExtra("documento"));

                nuevaActividad.putExtra("token", getIntent().getStringExtra("token"));

                nuevaActividad.putExtra("from", "VerDenuncias");

                nuevaActividad.putExtra("USUARIO", getIntent().getStringExtra("USUARIO"));
                startActivity(nuevaActividad);
            }
        });

        botonCambiarPantallaIzquierda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent nuevaActividad = new Intent(VerComercio.this, VerDenuncias.class);
                nuevaActividad.putExtra("documento", getIntent().getStringExtra("documento"));

                nuevaActividad.putExtra("token", getIntent().getStringExtra("token"));

                nuevaActividad.putExtra("from", "VerDenuncias");

                nuevaActividad.putExtra("USUARIO", getIntent().getStringExtra("USUARIO"));
                startActivity(nuevaActividad);
            }
        });

    }
    //funciones

    private void getPaginas() {
        Retrofit retrofit = new Retrofit.Builder().baseUrl("http://10.0.2.2:8080/").addConverterFactory(GsonConverterFactory.create()).build();
        ComercioService comercioService = retrofit.create(ComercioService.class);

        Call<Integer> call = comercioService.getPaginas(autenticacion);

        call.enqueue(new Callback<Integer>() {

            @Override
            public void onResponse(@NonNull Call<Integer> call, @NonNull Response<Integer> response) {
                if (response.code() == 200) {

                    cantidadPaginas = response.body();

                    if (cantidadPaginas > 1) {
                        botonCambiarPaginaDerecha.setVisibility(View.VISIBLE);
                    } else {
                        botonCambiarPaginaDerecha.setVisibility(View.INVISIBLE);
                    }

                } else if (response.code() == 400) {//este? badrequest?
                    System.out.println(response.code());
                } else if (response.code() == 401) {//este? unauthorized?
                    System.out.println(response.code());
                } else if (response.code() == 403) {//este forbbiden
                    System.out.println(response.code());
                } else if (response.code() == 500) {//este internal error server
                    System.out.println(response.code());
                } else {
                    System.out.println(response.code());
                }

            }
            @Override
            public void onFailure(Call<Integer> call, Throwable t) {

            }
        });
    }

    private void getComercios() {
        Retrofit retrofit = new Retrofit.Builder().baseUrl("http://10.0.2.2:8080/").addConverterFactory(GsonConverterFactory.create()).build();

        ComercioService comercioService = retrofit.create(ComercioService.class);
        Call<List<Comercio>> call = comercioService.getComercios(paginaActualInt, autenticacion);

        call.enqueue(new Callback<List<Comercio>>(){

            @Override
            public void onResponse(@NonNull Call<List<Comercio>> call, @NonNull Response<List<Comercio>> response) {
                if (response.code()==200){
                    assert response.body() != null;
                    for (Comercio comercio: response.body()) {
                        adapterComercio.add(comercio);
                    }
                    comercios.clear();
                    comercios.addAll(response.body());
                    adapterComercio.notifyDataSetChanged();
                }else if(response.code()==400){//este? badrequest?
                    System.out.println(response.code());
                }else if(response.code()==401){//este? unauthorized?
                    System.out.println(response.code());
                }else if(response.code()==403){//este forbbiden
                    System.out.println(response.code());
                }else if(response.code()==500){//este internal error server
                    System.out.println(response.code());
                }else{
                    System.out.println(response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Comercio>> call, @NonNull Throwable t) {
                System.out.println(t);
            }
        });
    }

    private void mostrarPopupSalir() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.popup_confirmacion, null);

        builder.setView(view);
        final AlertDialog dialog = builder.create();

        Button btnConfirmarSalir = view.findViewById(R.id.btn_confirmar_salir);
        Button btnCancelarsalir = view.findViewById(R.id.btn_cancelar_salir);

        btnConfirmarSalir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cerrarSesion();
                dialog.dismiss();
            }
        });

        btnCancelarsalir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss(); // Cerrar el popup sin hacer nada si se cancela
            }
        });

        dialog.show();
    }

    private void cerrarSesion() {
        try {
            Vecino vecino = vecinoHelper.getVecinos().get(0);
            vecinoHelper.deleteVecinos();
            Intent nuevaActividad = new Intent(VerComercio.this, VecinoIngreso.class);
            nuevaActividad.putExtra("ingresado", false);
            nuevaActividad.putExtra("from", "VerComercio");
            nuevaActividad.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(nuevaActividad);
        } catch (Exception e2) {
            try {
                Empleado empleado = empleadoHelper.getEmpleados().get(0);
                empleadoHelper.deleteEmpleados();
                Intent nuevaActividad = new Intent(VerComercio.this, EmpleadoIngreso.class);
                nuevaActividad.putExtra("ingresado", false);
                nuevaActividad.putExtra("from", "VerDenuncias");
                nuevaActividad.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(nuevaActividad);
            } catch (Exception e3) {
                try {
                    invitadoHelper.getInvitados().get(0);
                    invitadoHelper.deleteInvitados();
                    Intent nuevaActividad = new Intent(VerComercio.this, InvitadoIngreso.class);
                    nuevaActividad.putExtra("ingresado", false);
                    nuevaActividad.putExtra("from", "VerDenuncias");
                    nuevaActividad.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(nuevaActividad);
                } catch (Exception e4) {
                    Intent nuevaActividad = new Intent(VerComercio.this, VecinoIngreso.class);
                    nuevaActividad.putExtra("ingresado", false);
                    nuevaActividad.putExtra("from", "VerDenuncias");
                    nuevaActividad.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(nuevaActividad);
                }
            }
        }
    }

}
