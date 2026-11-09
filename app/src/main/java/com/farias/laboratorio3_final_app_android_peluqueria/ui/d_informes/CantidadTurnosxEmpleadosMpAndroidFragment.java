package com.farias.laboratorio3_final_app_android_peluqueria.ui.d_informes;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.farias.laboratorio3_final_app_android_peluqueria.databinding.FragmentCantidadTurnosxEmpleadosMpAndroidBinding;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;

public class CantidadTurnosxEmpleadosMpAndroidFragment extends Fragment {

    private CantidadTurnosxEmpleadosMpAndroidViewModel mViewModel;
    private FragmentCantidadTurnosxEmpleadosMpAndroidBinding binding;
    private View view;
    private int datosSize;
    private int numero=0;
    private int contador;

    // del grafico
    private BarChart barChart;

    public static CantidadTurnosxEmpleadosMpAndroidFragment newInstance() {
        return new CantidadTurnosxEmpleadosMpAndroidFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        mViewModel = new ViewModelProvider(this).get(CantidadTurnosxEmpleadosMpAndroidViewModel.class);
        binding = FragmentCantidadTurnosxEmpleadosMpAndroidBinding.inflate(inflater, container, false);

        view = binding.getRoot();
        //Del grafico
        barChart = binding.barChart1;

        // Creo un set con los valores datas
        BarDataSet barDataSet1 = new BarDataSet(dataValues1(),"Data Values 1");
        BarDataSet barDataSet2 = new BarDataSet(dataValues2(),"Data Values 2");

        barDataSet1.setColor(Color.RED);

        barDataSet1.setValueTextSize(15);
        barDataSet1.setLabel("Turnos");

        barDataSet2.setColor(Color.GREEN);

        barDataSet2.setValueTextSize(15);
        barDataSet2.setLabel("Turnos2");


        Legend l = barChart.getLegend();
        l.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.LEFT);
        l.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        l.setDrawInside(false);
        l.setForm(Legend.LegendForm.SQUARE);
        l.setFormSize(9f);
        l.setTextSize(25);
        l.setXEntrySpace(4f);




        // Descripcion
        Description description = new Description();
        description.setText("Turnos que realizo cada profesional");
        description.setTextColor(Color.BLUE);
//        description.setTextSize(25);



        BarData barData = new BarData();
        // Agrego un set al barData.
        barData.addDataSet(barDataSet1);
        barData.addDataSet(barDataSet2);

        // Le seteo un bardata al chart i lo invalido.
        barChart.setData(barData);

        // Dias
        String[] dias = new String[]{"Domingo", "Lunes", "Martes", "Miercoles", "Jueves", "Viernes","Sabado"};
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(dias));
        xAxis.setCenterAxisLabels(true);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1);
        xAxis.setGranularityEnabled(true);

        barChart.setDragEnabled(true);
        barChart.setVisibleXRangeMaximum(3);

        // (barWidth + barSpace)* numeroDeBarras + groupSpace = 1 --> Correcta distribucion de valores


        float barSpace = 0.025f;
        float groupSpace = 0.55f;
        barData.setBarWidth(0.2f);

        barChart.getXAxis().setAxisMinimum(0);
        barChart.getXAxis().setAxisMaximum(0+barChart.getBarData().getGroupWidth(groupSpace,barSpace)*7);
        barChart.getAxisLeft().setAxisMinimum(0);

        barChart.groupBars(0,groupSpace,barSpace);



        barChart.setDescription(description);
        description.setEnabled(false);
        barChart.animate();


        barChart.invalidate();

        return view;
    }

    private ArrayList<BarEntry> dataValues1() {
        ArrayList<BarEntry> dataVals = new ArrayList<>();

        dataVals.add(new BarEntry(1,21));
        dataVals.add(new BarEntry(2,15));
        dataVals.add(new BarEntry(3,14));
        dataVals.add(new BarEntry(4,19));
        dataVals.add(new BarEntry(5,12));
        dataVals.add(new BarEntry(6,25));
        dataVals.add(new BarEntry(7,8));


        return dataVals;
    }

    private ArrayList<BarEntry> dataValues2() {
        ArrayList<BarEntry> dataVals = new ArrayList<>();

        dataVals.add(new BarEntry(1,5));
        dataVals.add(new BarEntry(2,16));
        dataVals.add(new BarEntry(3,4));
        dataVals.add(new BarEntry(4,22));
        dataVals.add(new BarEntry(5,17));
        dataVals.add(new BarEntry(6,13));
        dataVals.add(new BarEntry(7,18));

        return dataVals;
    }


    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        // TODO: Use the ViewModel
    }

}