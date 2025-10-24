package com.example.tarea2pw_grupo2;

import java.io.Serializable;

public class Cliente implements Serializable {
    private static final long serialVersionUID = 1L;

    private String numeroCuenta;
    private String pin;
    private double saldo;
    private String nombre;

    public Cliente() {
    }

    public Cliente(String numeroCuenta, String pin, double saldo, String nombre) {
        this.numeroCuenta = numeroCuenta;
        this.pin = pin;
        this.saldo = saldo;
        this.nombre = nombre;
    }

    // Getters y Setters
    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return "Cliente{" +
               "numeroCuenta='" + numeroCuenta + '\'' +
               ", pin='" + pin + '\'' +
               ", saldo=" + saldo +
               ", nombre='" + nombre + '\'' +
               '}';
    }
}
