package com.farias.laboratorio3_final_app_android_peluqueria.ui.d_informes;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.farias.laboratorio3_final_app_android_peluqueria.databinding.FragmentCantidadTurnosxEmpleadoBinding;
import com.farias.laboratorio3_final_app_android_peluqueria.modelo.DatosGrafico;
import com.jjoe64.graphview.GraphView;
import com.jjoe64.graphview.ValueDependentColor;
import com.jjoe64.graphview.helper.StaticLabelsFormatter;
import com.jjoe64.graphview.series.BarGraphSeries;
import com.jjoe64.graphview.series.DataPoint;

public class CantidadTurnosxEmpleadoFragment extends Fragment {

    private CantidadTurnosxEmpleadoViewModel mViewModel;
    private FragmentCantidadTurnosxEmpleadoBinding binding;
    private View view;
    private GraphView graphViewBarra;
    private BarGraphSeries<DataPoint> seriesBarra;
    private int datosSize;
    private int numero=0;

    private int contador;

    public static CantidadTurnosxEmpleadoFragment newInstance() {
        return new CantidadTurnosxEmpleadoFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        mViewModel = new ViewModelProvider(this).get(CantidadTurnosxEmpleadoViewModel.class);
        binding = FragmentCantidadTurnosxEmpleadoBinding.inflate(inflater,container,false);
        view = binding.getRoot();
        graphViewBarra = binding.graphBarra1;

        mViewModel.getDatosGraficoMutableLiveData().observe(getViewLifecycleOwner(), datosGrafico -> {

            // con los datosGrafico que me devuelve la consulta.
            contador = 0;
            datosSize = datosGrafico.size()+1;  //Defino el tamaño del array
            DataPoint[] dataSet = new DataPoint[datosSize];
            String[] nombres = new String[datosSize];
            StaticLabelsFormatter staticLabelsFormatter = new StaticLabelsFormatter(graphViewBarra);

            dataSet[contador] = new DataPoint(contador,0);
            nombres[contador] = "";
            contador++;

            for (DatosGrafico dato : datosGrafico
            ) {
                int num = dato.getCantidad();
                dataSet[contador] = new DataPoint(contador,num);
                nombres[contador] = dato.getEmpleado().getApellido();

                if (num>numero){
                    numero=num;
                }

                Log.d("mensaje", "Los datos del Grafico " + contador + " " + dato.getEmpleado().getApellido());
                contador++;
            }
            seriesBarra = new BarGraphSeries<>(dataSet);
            graphViewBarra.addSeries(seriesBarra);
            graphViewBarra.getViewport().setMinY(0);
            graphViewBarra.getViewport().setMaxX(datosSize);
            graphViewBarra.getViewport().setMaxY(numero+1);
            graphViewBarra.getLegendRenderer().setVisible(true);
            // use static labels for horizontal and vertical labels
            // staticLabelsFormatter.setHorizontalLabels(nombres);
            graphViewBarra.getGridLabelRenderer().setLabelFormatter(staticLabelsFormatter);

            graphViewBarra.setTitle("Turnos x empleado");
            graphViewBarra.setTitleTextSize(100);
            //graphViewBarra.setTitleColor()
            //graphViewBarra.animate();
            seriesBarra.setValueDependentColor(new ValueDependentColor<DataPoint>() {
                @Override
                public int get(DataPoint data) {
                    return Color.rgb((int)data.getX()*255/4,(int) data.getY()*255/6,100);
                }
            });

            seriesBarra.setSpacing(30);
            seriesBarra.setValuesOnTopColor(Color.BLUE);
            seriesBarra.setDrawValuesOnTop(true);
            seriesBarra.setAnimated(true);

        });



        mViewModel.setDatosGraficoMutableLiveData();
        return view;
    }



}