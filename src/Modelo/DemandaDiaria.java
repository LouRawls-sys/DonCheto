/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.time.LocalDate;

/**
 *
 * @author luisg
 */
public class DemandaDiaria {

    private final int productoId;
    private final String nombreProducto;
    private final String categoria;
    private final LocalDate fecha;
    private final int unidadesVendidas;

    public DemandaDiaria(int productoId, String nombreProducto, String categoria, LocalDate fecha, int unidadesVendidas) {
        this.productoId = productoId;
        this.nombreProducto = nombreProducto;
        this.categoria = categoria;
        this.fecha = fecha;
        this.unidadesVendidas = unidadesVendidas;
    }

    public int getProductoId() {
        return productoId;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public String getCategoria() {
        return categoria;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public int getUnidadesVendidas() {
        return unidadesVendidas;
    }
}

