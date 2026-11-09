package com.farias.laboratorio3_final_app_android_peluqueria.ui.d_informes;

/**
 * Created by Genaro Farias el 20/6/2022.
 * Estudiante de la ULP
 * gfsanluis78@gmail.com
 */

public class Helpers {

    private int numero;

    public Helpers(int numero) {
        this.numero = numero;
    }

    public int elMasAltoEs(int numero, int mayor){
if (numero > mayor) mayor = numero;
        return numero;
    }
}
