package com.example.tarea2pw_grupo2;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.primefaces.PrimeFaces;

@Named
@SessionScoped
public class CajeroBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Cliente> clientes;
    private String numeroCuenta;
    private String pin;
    private double monto;
    private Cliente clienteActual;

    @PostConstruct
    public void init() {
        clientes = new ArrayList<>();
        cargarClientesDesdeCSV();
    }

    private void cargarClientesDesdeCSV() {
        clientes.clear(); // Limpiar la lista antes de recargar
        String csvFilePath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/resources/clientes.csv");
        File csvFile = new File(csvFilePath);

        if (!csvFile.exists()) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "El archivo clientes.csv no se encontró en: " + csvFilePath));
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 4) {
                    String numCuenta = data[0];
                    String p = data[1];
                    double s = Double.parseDouble(data[2]);
                    String n = data[3];
                    clientes.add(new Cliente(numCuenta, p, s, n));
                }
            }
        } catch (IOException | NumberFormatException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron cargar los clientes: " + e.getMessage()));
            e.printStackTrace();
        }
    }

    private void guardarClientesEnCSV() {
        String csvFilePath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/resources/clientes.csv");
        File csvFile = new File(csvFilePath);

        try (PrintWriter pw = new PrintWriter(new FileWriter(csvFile))) {
            for (Cliente c : clientes) {
                pw.println(c.getNumeroCuenta() + "," + c.getPin() + "," + c.getSaldo() + "," + c.getNombre());
            }
        } catch (IOException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron guardar los clientes: " + e.getMessage()));
            e.printStackTrace();
        }
    }

    public String login() {
        cargarClientesDesdeCSV(); // Asegurarse de tener los datos más recientes
        Optional<Cliente> foundCliente = clientes.stream()
                .filter(c -> c.getNumeroCuenta().equals(numeroCuenta) && c.getPin().equals(pin))
                .findFirst();

        if (foundCliente.isPresent()) {
            clienteActual = foundCliente.get();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Bienvenido, " + clienteActual.getNombre()));

            // Actualizar el menú y los mensajes en la vista actual
            PrimeFaces.current().ajax().update("form:menubar", "messages");
            return null; // Permanecer en la misma página
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Número de cuenta o PIN inválido."));
            PrimeFaces.current().ajax().update("messages"); // Solo actualizar mensajes
            return null;
        }
    }

    public void depositar() {
        if (clienteActual == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Debe iniciar sesión primero."));
            return;
        }

        if (monto <= 0) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "El monto del depósito debe ser positivo."));
            return;
        }

        // Actualizar saldo en el objeto en memoria
        clienteActual.setSaldo(clienteActual.getSaldo() + monto);
        guardarClientesEnCSV(); // Guardar cambios en el CSV

        // Recargar clientes para asegurar que el clienteActual tenga el saldo más reciente del CSV
        cargarClientesDesdeCSV();
        clienteActual = clientes.stream()
                .filter(c -> c.getNumeroCuenta().equals(numeroCuenta))
                .findFirst()
                .orElse(null);

        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Depósito realizado. Nuevo saldo: " + clienteActual.getSaldo()));
        monto = 0; // Resetear monto
        PrimeFaces.current().ajax().update("messages", "form:saldoActual"); // Actualizar mensajes y saldo en la UI
    }

    public void retirar() {
        if (clienteActual == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Debe iniciar sesión primero."));
            return;
        }

        if (monto <= 0) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "El monto del retiro debe ser positivo."));
            return;
        }

        if (monto > clienteActual.getSaldo()) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Saldo insuficiente."));
            return;
        }

        // Actualizar saldo en el objeto en memoria
        clienteActual.setSaldo(clienteActual.getSaldo() - monto);
        guardarClientesEnCSV(); // Guardar cambios en el CSV

        // Recargar clientes para asegurar que el clienteActual tenga el saldo más reciente del CSV
        cargarClientesDesdeCSV();
        clienteActual = clientes.stream()
                .filter(c -> c.getNumeroCuenta().equals(numeroCuenta))
                .findFirst()
                .orElse(null);

        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Retiro realizado. Nuevo saldo: " + clienteActual.getSaldo()));
        monto = 0; // Resetear monto
        PrimeFaces.current().ajax().update("messages", "form:saldoActual"); // Actualizar mensajes y saldo en la UI
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "index?faces-redirect=true";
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

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public Cliente getClienteActual() {
        return clienteActual;
    }

    public void setClienteActual(Cliente clienteActual) {
        this.clienteActual = clienteActual;
    }

    public List<Cliente> getClientes() {
        return clientes;
    }
}
